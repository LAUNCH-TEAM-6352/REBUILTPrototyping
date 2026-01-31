// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import java.util.ArrayList;
import java.util.List;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import frc.robot.Constants.DashboardConstants;
import frc.robot.Constants.MatchPeriodTimes;
import frc.robot.Constants.TeleopSegment;
import frc.robot.commands.ProcessPreSegment;
import frc.robot.commands.ProcessStartSegment;
import frc.robot.commands.TeleopSegmentCommand;

/**
 * The methods in this class are called automatically corresponding to each mode, as described in
 * the TimedRobot documentation. If you change the name of this class or the package after creating
 * this project, you must also update the Main.java file in the project.
 */
public class Robot extends TimedRobot
{
    private Command m_autonomousCommand;

    // This list holds all the teleop segment commands:
    private List<TeleopSegmentCommand> teleopSegmentCommands = new ArrayList<TeleopSegmentCommand>(11);
    private int nextTeleopSegmentCommandIndex = 0;

    private final RobotContainer m_robotContainer;
    private double lastMatchTime = -1.0;

    /**
     * This function is run when the robot is first started up and should be used for any
     * initialization code.
     */
    public Robot()
    {
        // Instantiate our RobotContainer. This will perform all our button bindings, and put our
        // autonomous chooser on the dashboard.
        m_robotContainer = new RobotContainer();
    }

    /**
     * This function is called every 20 ms, no matter the mode. Use this for items like diagnostics
     * that you want ran during disabled, autonomous, teleoperated and test.
     *
     * <p>
     * This runs after the mode specific periodic functions, but before LiveWindow and
     * SmartDashboard integrated updating.
     */
    @Override
    public void robotPeriodic()
    {
        // Runs the Scheduler. This is responsible for polling buttons, adding newly-scheduled
        // commands, running already-scheduled commands, removing finished or interrupted commands,
        // and running subsystem periodic() methods. This must be called from the robot's periodic
        // block in order for anything in the Command-based framework to work.
        CommandScheduler.getInstance().run();
    }

    /** This function is called once each time the robot enters Disabled mode. */
    @Override
    public void disabledInit()
    {
    }

    @Override
    public void disabledPeriodic()
    {
    }

    /** This autonomous runs the autonomous command selected by your {@link RobotContainer} class. */
    @Override
    public void autonomousInit()
    {
        m_autonomousCommand = m_robotContainer.getAutonomousCommand();
        lastMatchTime = -1.0;

        // schedule the autonomous command (example)
        if (m_autonomousCommand != null)
        {
            CommandScheduler.getInstance().schedule(m_autonomousCommand);
        }
    }

    /** This function is called periodically during autonomous. */
    @Override
    public void autonomousPeriodic()
    {
        // Get current match time rounded up to nearest second:
        var matchTime = Math.ceil(DriverStation.getMatchTime());
        if (matchTime != lastMatchTime)
        {
            lastMatchTime = matchTime;
            SmartDashboard.putNumber(DashboardConstants.MATCH_TIME_KEY, matchTime);
        }   
    }

    @Override
    public void teleopInit()
    {
        // This makes sure that the autonomous stops running when
        // teleop starts running. If you want the autonomous to
        // continue until interrupted by another command, remove
        // this line or comment it out.
        if (m_autonomousCommand != null)
        {
            m_autonomousCommand.cancel();
        }

        lastMatchTime = -1.0;

        // Initialize segment commands with a command indicating that TELEOP TRANSITION SHIFT has started.
        // The clearing of the comands list and resetting of the index allows us to run
        // multiple tests without restarting the robot code.
        teleopSegmentCommands.clear();
        nextTeleopSegmentCommandIndex = 0;
        teleopSegmentCommands.add(new ProcessStartSegment(MatchPeriodTimes.TRANSITION_SHIFT_START, TeleopSegment.TRANSITION_SHIFT, true));
    }

    /** This function is called periodically during operator control. */
    @Override
    public void teleopPeriodic()
    {
        // Get current match time rounded up to nearest second:
        var matchTime = Math.ceil(DriverStation.getMatchTime());
        if (matchTime != lastMatchTime)
        {
            lastMatchTime = matchTime;
            SmartDashboard.putNumber(DashboardConstants.MATCH_TIME_KEY, matchTime);
        }  

        // See if need to build out the list of teleop segment commands:
        if (teleopSegmentCommands.size() == 1)
        {
            buildTeleopSegmentCommandList();
        }

        // Schedule any commands that have not run yet and whose time has come:
        while (nextTeleopSegmentCommandIndex < teleopSegmentCommands.size())
        {
            var command = teleopSegmentCommands.get(nextTeleopSegmentCommandIndex);
            if (matchTime > command.getRunTime())
            {
                // The next command is not ready to run yet; just exit the loop:
                break;
            }

            // The next command is ready to run; schedule it:
            CommandScheduler.getInstance().schedule(command);
            nextTeleopSegmentCommandIndex++;
        }
    }

    @Override
    public void testInit()
    {
        // Cancels all running commands at the start of test mode.
        CommandScheduler.getInstance().cancelAll();
    }

    /** This function is called periodically during test mode. */
    @Override
    public void testPeriodic()
    {
    }

    /** This function is called once when the robot is first started up. */
    @Override
    public void simulationInit()
    {
    }

    /** This function is called periodically whilst in simulation. */
    @Override
    public void simulationPeriodic()
    {
    }

    // Tries to build out the list of teleop segment commands.
    private void buildTeleopSegmentCommandList()
    {
        // Try to get the high scoring alliance in AUTO:
        var gameData = DriverStation.getGameSpecificMessage().toUpperCase();
        if (gameData.length() == 0 || (gameData.charAt(0) != 'R' && gameData.charAt(0) != 'B'))
        {
            // No valid game data yet; just return:
            return;
        }

        // Get the high scoring auto alliance:
        var highScoringAutoAlliance = 
            gameData.charAt(0) ==  'R'
                ? Alliance.Red
                : Alliance.Blue;

        System.out.println("High Scoring Auto Alliance: " + highScoringAutoAlliance);
        SmartDashboard.putString(DashboardConstants.AUTO_HIGH_SCORER_KEY, highScoringAutoAlliance == Alliance.Red ? DashboardConstants.RED : DashboardConstants.BLUE);

        // Try to get the alliance the robot is on:
        var driverStationAlliance = DriverStation.getAlliance();
        if (driverStationAlliance.isEmpty())
        {
            // No valid alliance yet; just return:
            return;
        }

        System.out.println("Driver Station Alliance: " + driverStationAlliance.get());

        // Now we can determine if our alliance will be active in the SHIFT 1 segment:
        boolean isHubActive = driverStationAlliance.get() != highScoringAutoAlliance;

        // Finally, build out the rest of the teleop segment commands:
        teleopSegmentCommands.add(new ProcessPreSegment(MatchPeriodTimes.SHIFT_1_START + MatchPeriodTimes.PRE_SEGMENT_OFFSET, TeleopSegment.SHIFT_1, isHubActive));
        teleopSegmentCommands.add(new ProcessStartSegment(MatchPeriodTimes.SHIFT_1_START, TeleopSegment.SHIFT_1, isHubActive));
        isHubActive = !isHubActive;
        teleopSegmentCommands.add(new ProcessPreSegment(MatchPeriodTimes.SHIFT_2_START + MatchPeriodTimes.PRE_SEGMENT_OFFSET, TeleopSegment.SHIFT_2, isHubActive));
        teleopSegmentCommands.add(new ProcessStartSegment(MatchPeriodTimes.SHIFT_2_START, TeleopSegment.SHIFT_2, isHubActive));
        isHubActive = !isHubActive;
        teleopSegmentCommands.add(new ProcessPreSegment(MatchPeriodTimes.SHIFT_3_START + MatchPeriodTimes.PRE_SEGMENT_OFFSET, TeleopSegment.SHIFT_3, isHubActive));
        teleopSegmentCommands.add(new ProcessStartSegment(MatchPeriodTimes.SHIFT_3_START, TeleopSegment.SHIFT_3, isHubActive));
        isHubActive = !isHubActive;
        teleopSegmentCommands.add(new ProcessPreSegment(MatchPeriodTimes.SHIFT_4_START + MatchPeriodTimes.PRE_SEGMENT_OFFSET, TeleopSegment.SHIFT_4, isHubActive));
        teleopSegmentCommands.add(new ProcessStartSegment(MatchPeriodTimes.SHIFT_4_START, TeleopSegment.SHIFT_4, isHubActive));
        isHubActive = true;
        teleopSegmentCommands.add(new ProcessPreSegment(MatchPeriodTimes.END_GAME_START + MatchPeriodTimes.PRE_SEGMENT_OFFSET, TeleopSegment.END_GAME, isHubActive));
        teleopSegmentCommands.add(new ProcessStartSegment(MatchPeriodTimes.END_GAME_START, TeleopSegment.END_GAME, isHubActive));
    }
}
