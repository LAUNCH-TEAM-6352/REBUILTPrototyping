// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;
import edu.wpi.first.wpilibj2.command.WaitUntilCommand;
import frc.robot.Constants.DashboardConstants;
import frc.robot.Constants.MatchSegmentTimes;
import frc.robot.Constants.TeleopSegment;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class BuildSegmentTransitionCommands extends Command
{
    /** Creates a new BuildSegmentTransitionCommands. */
    public BuildSegmentTransitionCommands()
    {
        // Use addRequirements() here to declare subsystem dependencies.
    }

    // Called when the command is initially scheduled.
    @Override
    public void initialize()
    {
        System.out.println("Building Segment Transition Commands...");
        
        // Get the high scoring auto alliance:
        var gameData = DriverStation.getGameSpecificMessage().toUpperCase();
        var highScoringAutoAlliance = gameData.length() > 0 && gameData.charAt(0) == 'R'
                ? Alliance.Red
                : Alliance.Blue;

        System.out.println("High Scoring Auto Alliance: " + highScoringAutoAlliance);
        SmartDashboard.putString(DashboardConstants.AUTO_HIGH_SCORER_KEY, highScoringAutoAlliance == Alliance.Red ? DashboardConstants.RED : DashboardConstants.BLUE);

        // Get the alliance the robot is on:
        var driverStationAlliance = DriverStation.getAlliance().get();
        System.out.println("Driver Station Alliance: " + driverStationAlliance);

        // Now we can determine if our alliance will be active in the SHIFT 1 segment:
        boolean isHubActive = driverStationAlliance != highScoringAutoAlliance;

        // Build out the rest of the teleop segment commands:
        var commandGroup = new SequentialCommandGroup();
        commandGroup.addCommands(
            new WaitUntilCommand(MatchSegmentTimes.SHIFT_1_START + MatchSegmentTimes.PRE_SEGMENT_OFFSET),
            new ProcessPreSegment(TeleopSegment.SHIFT_1, isHubActive)
        );
        commandGroup.addCommands(
            new WaitUntilCommand(MatchSegmentTimes.SHIFT_1_START),
            new ProcessStartSegment(TeleopSegment.SHIFT_1, isHubActive)
        );

        isHubActive = !isHubActive;
        commandGroup.addCommands(
            new WaitUntilCommand(MatchSegmentTimes.SHIFT_2_START + MatchSegmentTimes.PRE_SEGMENT_OFFSET),
            new ProcessPreSegment(TeleopSegment.SHIFT_2, isHubActive)
        );
        commandGroup.addCommands(
            new WaitUntilCommand(MatchSegmentTimes.SHIFT_2_START),
            new ProcessStartSegment(TeleopSegment.SHIFT_2, isHubActive)
        );

        isHubActive = !isHubActive;
        commandGroup.addCommands(
            new WaitUntilCommand(MatchSegmentTimes.SHIFT_3_START + MatchSegmentTimes.PRE_SEGMENT_OFFSET),
            new ProcessPreSegment(TeleopSegment.SHIFT_3, isHubActive)
        );
        commandGroup.addCommands(
            new WaitUntilCommand(MatchSegmentTimes.SHIFT_3_START),
            new ProcessStartSegment(TeleopSegment.SHIFT_3, isHubActive)
        );

        isHubActive = !isHubActive;
        commandGroup.addCommands(
            new WaitUntilCommand(MatchSegmentTimes.SHIFT_4_START + MatchSegmentTimes.PRE_SEGMENT_OFFSET),
            new ProcessPreSegment(TeleopSegment.SHIFT_4, isHubActive)
        );
        commandGroup.addCommands(
            new WaitUntilCommand(MatchSegmentTimes.SHIFT_4_START),
            new ProcessStartSegment(TeleopSegment.SHIFT_4, isHubActive)
        );

        isHubActive = true;
        commandGroup.addCommands(
            new WaitUntilCommand(MatchSegmentTimes.END_GAME_START + MatchSegmentTimes.PRE_SEGMENT_OFFSET),
            new ProcessPreSegment(TeleopSegment.END_GAME, isHubActive)
        );
        commandGroup.addCommands(
            new WaitUntilCommand(MatchSegmentTimes.END_GAME_START),
            new ProcessStartSegment(TeleopSegment.END_GAME, isHubActive)
        );

        // Schedule the command group:
        CommandScheduler.getInstance().schedule(commandGroup);
    }

    // Returns true when the command should end.
    @Override
    public boolean isFinished()
    {
        return true;
    }
}
