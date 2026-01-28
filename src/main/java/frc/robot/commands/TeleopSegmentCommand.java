// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Constants.TeleopSegment;

/**
 * An abstract class for commands that run during specific teleoperated segments.
 * 
 * By default, the command runs the initialize() method once when scheduled, and then ends.
 */
public abstract class TeleopSegmentCommand extends Command
{
    // The match time at which this command will be run:
    protected double runTime;

    // The segment to which this command applies:
    protected TeleopSegment segment;

    // If our hub is active during this segment:
    protected boolean isHubActive;

    /** Creates a new TeleopSegmentCommand. */
    public TeleopSegmentCommand(double runTime, TeleopSegment segment, boolean isHubActive)
    {
        this.runTime = runTime;
        this.segment = segment;
        this.isHubActive = isHubActive;
    }

    // Returns the match time at which this command runs:
    public double getRunTime()
    {
        return runTime;
    }

    /**
     * Returns true when the command should end.
     */
    @Override
    public boolean isFinished()
    {
        return true;
    }
}
