package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Rotations;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.PositionVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.wpilibj.smartdashboard.*;
import edu.wpi.first.wpilibj.util.Color;
import edu.wpi.first.wpilibj.util.Color8Bit;
import edu.wpi.first.wpilibj2.command.*;

public final class Hanger extends SubsystemBase implements AutoCloseable {
    static final double INCHES_PER_TURN = 0.5;
    private static final double TOLERANCE_INCHES = 0.10;
    private final TalonFX motor = new TalonFX(1);
    private final PositionVoltage request = new PositionVoltage(0).withSlot(0).withEnableFOC(false);
    private final HangerSim model = new HangerSim(motor);
    private double targetInches = 2;

    private final Mechanism2d view = new Mechanism2d(5, 8);
    private final MechanismLigament2d goal = view.getRoot("Goal", 1.5, 0.5)
        .append(new MechanismLigament2d("Target", 2, 90, 6, new Color8Bit(Color.kOrange)));
    private final MechanismLigament2d actual = view.getRoot("Actual", 3.5, 0.5)
        .append(new MechanismLigament2d("Feedback", 2, 90, 12, new Color8Bit(Color.kCyan)));

    public Hanger() {
        configureMotor();
        SmartDashboard.putData("Hanger/View", view);
    }

    private void configureMotor() {
        // 步骤 1 创建 TalonFXConfiguration
        TalonFXConfiguration config = new TalonFXConfiguration();
        // 步骤 2 设置刹车和正方向
        config.MotorOutput.NeutralMode = NeutralModeValue.Brake;
        config.MotorOutput.Inverted = InvertedValue.CounterClockwise_Positive;
        // 步骤 3 启用定子电流限制
        config.CurrentLimits.StatorCurrentLimit = 60;
        config.CurrentLimits.StatorCurrentLimitEnable = true;
        // 步骤 4 配置 Slot 0
        config.Slot0.kP = 1.8;
        config.Slot0.kI = 0;
        config.Slot0.kD = 0.03;
        // 步骤 5 应用配置并检查返回状态
        var status = motor.getConfigurator().apply(config);
        if (!status.isOK()) throw new IllegalStateException(status.toString());
    }

    public enum Position {
        // 步骤 6 填写四个预设的英寸值
        HOMED(0), EXTEND_HOPPER(2), HANGING(6), HUNG(0.2);

        private final double inches;
        Position(double inches) { this.inches = inches; }

        public Angle motorAngle() {
            // 步骤 7 将英寸换算为电机圈数
            return Rotations.of(inches / INCHES_PER_TURN);
        }
    }

    public void set(Position position) {
        // 步骤 8 记录目标并发送 PositionVoltage 请求
        targetInches = position.inches;
        motor.setControl(request.withPosition(position.motorAngle()));
    }

    public boolean isExtensionWithinTolerance() {
        // 步骤 9 判断双向位置误差
        return Math.abs(targetInches - getCurrentInches()) <= TOLERANCE_INCHES;
    }

    public Command positionCommand(Position position) {
        // 步骤 10 调度时设置一次目标，然后等待到位
        return runOnce(() -> set(position)).andThen(Commands.waitUntil(this::isExtensionWithinTolerance));
    }

    public double getCurrentInches() { return model.inches(); }
    public double getTargetInches() { return targetInches; }

    TalonFXConfiguration readConfig() {
        var cfg = new TalonFXConfiguration();
        if (!motor.getConfigurator().refresh(cfg).isOK()) throw new IllegalStateException("Config read failed");
        return cfg;
    }

    @Override
    public void periodic() {
        goal.setLength(targetInches);
        actual.setLength(getCurrentInches());
        SmartDashboard.putNumber("Hanger/Error (in)", targetInches - getCurrentInches());
        SmartDashboard.putNumber("Hanger/Motor (V)", motor.getSimState().getMotorVoltage());
        SmartDashboard.putNumber("Hanger/Target (in)", targetInches);
        SmartDashboard.putNumber("Hanger/Feedback (in)", getCurrentInches());
        SmartDashboard.putBoolean("Hanger/At target", isExtensionWithinTolerance());
    }

    @Override public void simulationPeriodic() { model.step(); }
    @Override public void close() { view.close(); motor.close(); }
}
