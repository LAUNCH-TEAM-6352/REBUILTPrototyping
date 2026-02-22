// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import frc.robot.Constants.DashboardConstants;
import frc.robot.Constants.TeleopSegment;
import frc.robot.Util;

/**
 * A command that runs almost immediately after a teleop segment starts.
 */
public class ProcessStartSegment extends TeleopSegmentCommand
{
    public ProcessStartSegment(TeleopSegment segment, boolean isHubActive)
    {
        super(segment, isHubActive);
    }

    // Called when the command is initially scheduled.
    @Override
    public void initialize()
    {
        SmartDashboard.putBoolean(DashboardConstants.HUB_ACTIVE_KEY, isHubActive);
        System.out.println(Util.round(DriverStation.getMatchTime(), 2) + ": Start " + segment.toString() + "; Hub " + (isHubActive ? "Active" : "Inactive"));
        System.out.println("The answer is " + SmartDashboard.getNumber("The Answer", -1));
    }
}
