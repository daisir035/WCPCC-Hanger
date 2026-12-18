package frc.robot.subsystems;

import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.sim.TalonFXSimState;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.wpilibj.simulation.ElevatorSim;

// Teacher-provided horizontal mechanism. No gravity or sensor offset.
final class HangerSim {
    private static final double METERS_PER_TURN = Hanger.INCHES_PER_TURN * 0.0254;
    private final ElevatorSim plant = new ElevatorSim(DCMotor.getKrakenX60(1),
        10, 8, 10 * METERS_PER_TURN / (2 * Math.PI), 0, 0.18, false, 0.0508);
    private final TalonFXSimState state;

    HangerSim(TalonFX motor) {
        state = motor.getSimState();
        state.setMotorType(TalonFXSimState.MotorType.KrakenX60);
        updateSensor();
    }

    double inches() { return plant.getPositionMeters() / 0.0254; }

    void step() {
        plant.setInputVoltage(state.getMotorVoltage());
        plant.update(0.02);
        updateSensor();
    }

    private void updateSensor() {
        state.setSupplyVoltage(12);
        state.setRawRotorPosition(plant.getPositionMeters() / METERS_PER_TURN);
        state.setRotorVelocity(plant.getVelocityMetersPerSecond() / METERS_PER_TURN);
    }
}
