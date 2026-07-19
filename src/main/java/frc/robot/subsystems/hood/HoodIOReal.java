package frc.robot.subsystems.hood;

import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import frc.robot.Constants;
import frc.robot.MotorConfig;

public class HoodIOReal implements HoodIO {
  private final TalonFX hoodMotor;
  private final MotionMagicVoltage motionMagic = new MotionMagicVoltage(0.0).withEnableFOC(true);

  public HoodIOReal(MotorConfig getConfig) {
    this.hoodMotor =
        new TalonFX(Constants.MotorConstants.HOOD_MOTOR_ID, Constants.MotorConstants.CANIVORE);
    this.hoodMotor.getConfigurator().apply(getConfig.configHood());
    this.hoodMotor.setPosition(0.0);
  }

  @Override
  public void updateInputs(HoodIOInputs inputs) {
    inputs.positionRotations = hoodMotor.getPosition().getValueAsDouble();
    inputs.appliedVolts = hoodMotor.getMotorVoltage().getValueAsDouble();
  }

  @Override
  public void setTargetPosition(double position) {
    hoodMotor.setControl(motionMagic.withPosition(position));
  }

  @Override
  public void stop() {
    hoodMotor.stopMotor();
  }
}
