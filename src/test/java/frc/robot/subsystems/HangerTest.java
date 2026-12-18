package frc.robot.subsystems;

import static org.junit.jupiter.api.Assertions.*;

import edu.wpi.first.hal.HAL;
import edu.wpi.first.wpilibj.simulation.DriverStationSim;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import frc.robot.RobotContainer;
import frc.robot.subsystems.Hanger.Position;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.*;

class HangerTest {
    private final CommandScheduler scheduler = CommandScheduler.getInstance();
    private Hanger hanger;

    @BeforeAll
    static void initHal() {
        assertTrue(HAL.initialize(500, 0));
    }

    @BeforeEach
    void setup() {
        DriverStationSim.setDsAttached(true);
        DriverStationSim.setEnabled(true);
        DriverStationSim.notifyNewData();
        hanger = new Hanger();
    }

    private void runSimulation() {
        for (int i = 0; i < 100; i++) {
            DriverStationSim.notifyNewData();
            com.ctre.phoenix6.unmanaged.Unmanaged.feedEnable(100);
            scheduler.run();
            edu.wpi.first.wpilibj.Timer.delay(0.02);
        }
    }

    @Test
    void configurationAndPresets() {
        var cfg = hanger.readConfig();
        assertEquals(com.ctre.phoenix6.signals.NeutralModeValue.Brake, cfg.MotorOutput.NeutralMode);
        assertEquals(com.ctre.phoenix6.signals.InvertedValue.CounterClockwise_Positive, cfg.MotorOutput.Inverted);
        assertTrue(cfg.CurrentLimits.StatorCurrentLimitEnable);
        assertEquals(60, cfg.CurrentLimits.StatorCurrentLimit, 0.01);
        assertEquals(1.8, cfg.Slot0.kP, 0.001);
        assertEquals(0, cfg.Slot0.kI, 0.001);
        assertEquals(0.03, cfg.Slot0.kD, 0.001);
        assertArrayEquals(new double[]{0,4,12,0.4}, java.util.Arrays.stream(Position.values())
            .mapToDouble(p -> p.motorAngle().in(edu.wpi.first.units.Units.Rotations)).toArray(), 1e-6);
    }

    @AfterEach
    void cleanup() {
        scheduler.cancelAll();
        scheduler.unregisterSubsystem(hanger);
        hanger.close();
        scheduler.getDefaultButtonLoop().clear();
        DriverStationSim.setEnabled(false);
        DriverStationSim.notifyNewData();
    }

    @Test
    void settingTargetDoesNotTeleportFeedback() {
        hanger.set(Position.HANGING);
        assertEquals(6.0, hanger.getTargetInches(), 1e-9);
        assertEquals(2.0, hanger.getCurrentInches(), 1e-9);
    }

    @Test
    void completionDependsOnFeedbackInBothDirections() {
        assertTrue(hanger.isExtensionWithinTolerance(), "初始反馈等于目标");
        for (Position p : new Position[] {Position.HANGING, Position.HUNG}) {
            hanger.set(p);
            assertFalse(hanger.isExtensionWithinTolerance(), "刚写目标，尚未到位：" + p);
            runSimulation();
            assertTrue(hanger.isExtensionWithinTolerance(), "调度后到位：" + p);
        }
    }

    @Test
    void creatingCommandHasNoSideEffectAndCommandWaits() {
        var move = hanger.positionCommand(Position.HANGING);
        assertEquals(2.0, hanger.getTargetInches(), 1e-9);
        assertTrue(move.hasRequirement(hanger));
        scheduler.schedule(move);
        scheduler.run();
        assertEquals(6.0, hanger.getTargetInches(), 1e-9);
        assertTrue(move.isScheduled(), "命令应该继续等反馈");
        runSimulation();
        assertFalse(move.isScheduled(), "到位后命令结束");
    }

    @Test
    void sameBindingsAsRobotReleaseContinuesAndOppositeButtonTakesOver() {
        var up = new AtomicBoolean(false);
        var down = new AtomicBoolean(false);
        RobotContainer.bindHanger(hanger, new Trigger(up::get), new Trigger(down::get));
        scheduler.run();
        up.set(true);
        scheduler.run();
        var first = hanger.getCurrentCommand();
        assertNotNull(first);
        assertEquals(6.0, hanger.getTargetInches(), 1e-9);
        up.set(false);
        scheduler.run();
        assertSame(first, hanger.getCurrentCommand());
        down.set(true);
        scheduler.run();
        assertFalse(first.isScheduled());
        assertNotNull(hanger.getCurrentCommand());
        assertEquals(0.2, hanger.getTargetInches(), 1e-9);
        runSimulation();
        assertTrue(hanger.isExtensionWithinTolerance());
        assertNull(hanger.getCurrentCommand());
    }
}
