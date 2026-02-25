// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.PositionDutyCycle;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.NeutralModeValue;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class Motor1 extends SubsystemBase
{
    private final TalonFX motor = new TalonFX(1);

    private final PositionDutyCycle positionControl = new PositionDutyCycle(0.0);
    
    /** Creates a new Motor1. */
    public Motor1()
    {
            var motorConfigs = new TalonFXConfiguration();
            motorConfigs.Slot0.kP = 0.14;
            motorConfigs.Slot0.kI = 0.00;
            motorConfigs.Slot0.kD = 0.00;
            motorConfigs.MotorOutput.PeakForwardDutyCycle = 0.1;
            motorConfigs.MotorOutput.PeakReverseDutyCycle = -0.3;
            motorConfigs.MotorOutput.NeutralMode = NeutralModeValue.Brake;
            motor.getConfigurator().apply(motorConfigs);

            motor.setPosition(0);
    }

    private void gotoPosition(double position)
    {
        motor.setControl(positionControl.withPosition(position));
    }

    public Command goOutCommand()
    {
        return this.runOnce(() -> gotoPosition(SmartDashboard.getNumber("M1 Out Pos", 500)));
    }

    public Command goHomeCommand()
    {
        return this.runOnce(() -> gotoPosition(0));
    }

    public void reset()
    {
        motor.setPosition(0);
    }

    public Command resetCommand()
    {
        return this.runOnce(this::reset);
    }

    @Override
    public void periodic()
    {
        SmartDashboard.putNumber("M1 Duty", motor.getDutyCycle().getValueAsDouble());
        SmartDashboard.putNumber("M1 Pos", motor.getPosition().getValueAsDouble());
    }
}
