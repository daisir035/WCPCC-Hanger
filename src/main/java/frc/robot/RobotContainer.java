package frc.robot;

import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import frc.robot.subsystems.Hanger;
import frc.robot.subsystems.Hanger.Position;

public final class RobotContainer {
    private final Hanger hanger = new Hanger();
    private final CommandXboxController driver = new CommandXboxController(0);

    public RobotContainer() {
        bindHanger(hanger, driver.povUp(), driver.povDown());
    }

    public static void bindHanger(Hanger hanger, Trigger up, Trigger down) {
        up.onTrue(hanger.positionCommand(Position.HANGING));
        down.onTrue(hanger.positionCommand(Position.HUNG));
    }
}
