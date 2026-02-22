// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import java.util.ArrayList;
import java.util.List;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;
import edu.wpi.first.wpilibj2.command.WaitUntilCommand;
import frc.robot.Constants.DashboardConstants;
import frc.robot.Constants.MatchSegmentTimes;
import frc.robot.Constants.TeleopSegment;
import frc.robot.commands.BuildSegmentTransitionCommands;
import frc.robot.commands.FixedWaitUntilCommand;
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

    private final RobotContainer m_robotContainer;

    private double lastMatchTime = -1;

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
        }   SmartDashboard.putNumber("Timer Time", Timer.getMatchTime());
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

        var commandGroup = new SequentialCommandGroup();
        commandGroup.addCommands(
            new ProcessStartSegment(TeleopSegment.TRANSITION_SHIFT, true),
            new FixedWaitUntilCommand(MatchSegmentTimes.BUILD_SEGMENT_TRANSITION_COMMANDS),
            new BuildSegmentTransitionCommands()
        );
        CommandScheduler.getInstance().schedule(commandGroup);

        SmartDashboard.putNumber("The Answer", 42);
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
        }   SmartDashboard.putNumber("Timer Time", Timer.getMatchTime());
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
}
