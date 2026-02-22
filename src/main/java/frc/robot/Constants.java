// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import edu.wpi.first.wpilibj.util.Color;

/**
 * The Constants class provides a convenient place for teams to hold robot-wide numerical or boolean
 * constants. This class should not be used for any other purpose. All constants should be declared
 * globally (i.e. public static). Do not put anything functional in this class.
 *
 * <p>
 * It is advised to statically import this class (or one of its inner classes) wherever the
 * constants are needed, to reduce verbosity.
 */
public final class Constants
{
    public static class DashboardConstants
    {
        public static final String HUB_ACTIVE_KEY = "Hub Active";
        public static final String AUTO_HIGH_SCORER_KEY = "Auto High Scorer";
        public static final String MATCH_TIME_KEY = "Match Time";
        public static final String RED = Color.kRed.toHexString();
        public static final String BLUE = Color.kBlue.toHexString();
    }

    public static class MatchSegmentTimes
    {
        // The following times are in seconds and indicate the remaining match time
        // in the TELEOP period at the start of the various sub-periods.
        public static final double TRANSITION_SHIFT_START = 140;
        public static final double BUILD_SEGMENT_TRANSITION_COMMANDS = 139;
        public static final double SHIFT_1_START = 130;
        public static final double SHIFT_2_START = 105;
        public static final double SHIFT_3_START = 80;
        public static final double SHIFT_4_START = 55;
        public static final double END_GAME_START = 30;

        // The following offset is in seconds and indicates the amount time before
        // the start of a segment to fire a Pre segment command.
        public static final double PRE_SEGMENT_OFFSET = 5;
    }

    public static class OperatorConstants
    {
        public static final int DRIVER_CONTROLLER_PORT = 0;
    }

    public static enum TeleopSegment
    {
        TRANSITION_SHIFT,
        SHIFT_1,
        SHIFT_2,
        SHIFT_3,
        SHIFT_4,
        END_GAME
    }
}
