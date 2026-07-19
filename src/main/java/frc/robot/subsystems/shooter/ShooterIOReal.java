package frc.robot.subsystems.shooter;

import com.ctre.phoenix6.controls.MotionMagicVelocityVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import frc.robot.Constants;
import frc.robot.MotorConfig;

public class ShooterIOReal implements ShooterIO {
  private final TalonFX shooterRightUpMotor;
  private final TalonFX shooterRightDownMotor;
  private final TalonFX shooterLeftUpMotor;
  private final TalonFX shooterLeftDownMotor;
  private final MotionMagicVelocityVoltage velocityMagic =
      new MotionMagicVelocityVoltage(0.0).withEnableFOC(true);

  public ShooterIOReal(MotorConfig getConfig) {
    this.shooterRightUpMotor =
        new TalonFX(
            Constants.MotorConstants.SHOOTER_RU_MOTOR_ID, Constants.MotorConstants.CANIVORE);
    this.shooterRightDownMotor =
        new TalonFX(
            Constants.MotorConstants.SHOOTER_RD_MOTOR_ID, Constants.MotorConstants.CANIVORE);
    this.shooterLeftUpMotor =
        new TalonFX(
            Constants.MotorConstants.SHOOTER_LU_MOTOR_ID, Constants.MotorConstants.CANIVORE);
    this.shooterLeftDownMotor =
        new TalonFX(
            Constants.MotorConstants.SHOOTER_LD_MOTOR_ID, Constants.MotorConstants.CANIVORE);

    this.shooterLeftUpMotor.getConfigurator().apply(getConfig.configShooter());
    this.shooterLeftDownMotor.getConfigurator().apply(getConfig.configShooter());
    this.shooterRightUpMotor.getConfigurator().apply(getConfig.configShooterRight());
    this.shooterRightDownMotor.getConfigurator().apply(getConfig.configShooterRight());
  }

  @Override
  public void updateInputs(ShooterIOInputs inputs) {
    inputs.currentVelocityRPM = shooterRightDownMotor.getVelocity().getValueAsDouble() * 60.0;
    inputs.rightUpAppliedVolts = shooterRightUpMotor.getMotorVoltage().getValueAsDouble();
    inputs.rightDownAppliedVolts = shooterRightDownMotor.getMotorVoltage().getValueAsDouble();
  }

  @Override
  public void setTargetVelocityRPM(double targetRPM) {
    double rps = targetRPM / 60.0;
    shooterRightUpMotor.setControl(velocityMagic.withVelocity(rps));
    shooterRightDownMotor.setControl(velocityMagic.withVelocity(rps));
    shooterLeftUpMotor.setControl(velocityMagic.withVelocity(rps));
    shooterLeftDownMotor.setControl(velocityMagic.withVelocity(rps));
  }

  @Override
  public void stopAll() {
    shooterRightUpMotor.stopMotor();
    shooterRightDownMotor.stopMotor();
    shooterLeftUpMotor.stopMotor();
    shooterLeftDownMotor.stopMotor();
  }
}
