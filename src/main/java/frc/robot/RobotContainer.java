// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import java.util.Optional;

import edu.wpi.first.networktables.NetworkTableEntry;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import frc.robot.Constants.OperatorConstants;
import frc.robot.subsystems.Motor1;

/**
 * This class is where the bulk of the robot should be declared. Since Command-based is a
 * "declarative" paradigm, very little robot logic should actually be handled in the {@link Robot}
 * periodic methods (other than the scheduler calls). Instead, the structure of the robot (including
 * subsystems, commands, and trigger mappings) should be declared here.
 */
public class RobotContainer
{
    private final Optional<Motor1> motor1;

    private final CommandXboxController gamepad = DriverStation.isJoystickConnected(OperatorConstants.GAMEPAD_PORT)
            ? new CommandXboxController(OperatorConstants.GAMEPAD_PORT)
            : null;

    private final NetworkTableEntry llThrottleEntry = NetworkTableInstance.getDefault().getTable("limelight-sky").getEntry("throttle_set");

    /** The container for the robot. Contains subsystems, OI devices, and commands. */
    public RobotContainer()
    {
        String gameData = DriverStation.getGameSpecificMessage().toLowerCase();

        motor1 = gameData.contains("-m1-")
            ? Optional.of(new Motor1())
            : Optional.empty();

        // Configure the trigger bindings
        configureBindings();

        configureDashboard();
    }

    /**
     * Use this method to define your trigger->command mappings. Triggers can be created via the
     * {@link Trigger#Trigger(java.util.function.BooleanSupplier)} constructor with an arbitrary
     * predicate, or via the named factories in {@link
     * edu.wpi.first.wpilibj2.command.button.CommandGenericHID}'s subclasses for {@link
     * CommandXboxController Xbox}/{@link edu.wpi.first.wpilibj2.command.button.CommandPS4Controller
     * PS4} controllers or {@link edu.wpi.first.wpilibj2.command.button.CommandJoystick Flight
     * joysticks}.
     */
    private void configureBindings()
    {
        motor1.ifPresent(this::configueBindinfgs);
    }

    private void configueBindinfgs(Motor1 talon)
    {
        if (gamepad != null)
        {
            gamepad.b().onTrue(talon.goOutCommand());
            gamepad.x().onTrue(talon.goHomeCommand());
            gamepad.leftBumper().onTrue(talon.resetCommand());
        }
    }

    private void configureDashboard()
    {
        SmartDashboard.putNumber("The Answer", 42);
        SmartDashboard.putNumber("M1 Out Pos", 500);

        SmartDashboard.putData("LL Throttle On", new InstantCommand(() -> llThrottleEntry.setNumber(200)));
        SmartDashboard.putData("LL Throttle Off", new InstantCommand(() -> llThrottleEntry.setNumber(0)));
    }

    /**
     * Use this to pass the autonomous command to the main {@link Robot} class.
     *
     * @return the command to run in autonomous
     */
    public Command getAutonomousCommand()
    {
        // An example command will be run in autonomous
        return null;
    }
}
