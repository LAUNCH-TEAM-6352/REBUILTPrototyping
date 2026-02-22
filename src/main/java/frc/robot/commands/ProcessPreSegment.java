// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import frc.robot.Constants.TeleopSegment;
import frc.robot.Util;

/**
 * A command that runs at some point before a teleop segment starts.
 */
public class ProcessPreSegment extends TeleopSegmentCommand
{
    /** Creates a new ProcessPrePeriod. */
    public ProcessPreSegment(TeleopSegment segment, boolean isHubActive)
    {
        super(segment, isHubActive);
    }

    // Called when the command is initially scheduled.
    @Override
    public void initialize()
    {
        System.out.println(Util.round(DriverStation.getMatchTime(), 2) + ": Pre " + segment.toString() + "; Hub " + (isHubActive ? "Active" : "Inactive"));
        System.out.println("The answer is " + SmartDashboard.getNumber("The Answer", -1));
    }
}
