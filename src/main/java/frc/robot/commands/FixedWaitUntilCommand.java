// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands;

import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.WaitUntilCommand;

/**
 * A command that waits until a certain time in the match, as determined by the Timer.getMatchTime() method.
 * 
 * This is useful for scheduling commands to run at specific times during the match, without needing to
 * rely on the exact timing of when commands are scheduled.
 * 
 * This subclass of the WPILib WaitUntilCommand is a simple wrapper that fixes a bug in the WPILib version.
 */
public class FixedWaitUntilCommand extends WaitUntilCommand
{
    /** Creates a new FixedWaitUntilCommand. */
    public FixedWaitUntilCommand(double time)
    {
        super(() -> time - Timer.getMatchTime() >= 0 );
    }
}
