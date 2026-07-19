package frc.robot.subsystems.intake;

import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.TalonFX;
import frc.robot.Constants;
import frc.robot.MotorConfig;

public class IntakeIOReal implements IntakeIO {
  private final TalonFX intakeMotor;
  private final TalonFX intakeMotorLeft;
  private final TalonFX intakeOpenerMotor;

  private final MotionMagicVoltage openerMagic = new MotionMagicVoltage(0.0).withEnableFOC(true);
  private final VoltageOut rollerVoltage = new VoltageOut(0.0).withEnableFOC(true);
  private final MotorConfig config;

  public IntakeIOReal(MotorConfig getConfig) {
    this.config = getConfig;
    this.intakeMotor =
        new TalonFX(Constants.MotorConstants.INTAKE_RIGHT_ID, Constants.MotorConstants.CANIVORE);
    this.intakeMotorLeft =
        new TalonFX(Constants.MotorConstants.INTAKE_LEFT_ID, Constants.MotorConstants.CANIVORE);
    this.intakeOpenerMotor =
        new TalonFX(Constants.MotorConstants.INTAKE_OPENER_MOTOR_ID, Constants.MotorConstants.RIO);

    this.intakeOpenerMotor.getConfigurator().apply(config.configIntakeOpener());
    this.intakeMotor.getConfigurator().apply(config.configIntake());
    this.intakeMotorLeft.getConfigurator().apply(config.configIntakeLeft());
    this.intakeOpenerMotor.setPosition(0.0);
  }

  @Override
  public void updateInputs(IntakeIOInputs inputs) {
    inputs.openerPosition = intakeOpenerMotor.getPosition().getValueAsDouble();
    inputs.openerStatorCurrent = intakeOpenerMotor.getStatorCurrent().refresh().getValueAsDouble();
    inputs.rollerRightStatorCurrent = intakeMotor.getStatorCurrent().getValueAsDouble();
    inputs.rollerLeftStatorCurrent = intakeMotorLeft.getStatorCurrent().getValueAsDouble();
  }

  @Override
  public void setOpenerPosition(double position) {
    intakeOpenerMotor.setControl(openerMagic.withPosition(position));
  }

  @Override
  public void setRollerVoltage(double voltage) {
    intakeMotor.setControl(rollerVoltage.withOutput(voltage));
    intakeMotorLeft.setControl(rollerVoltage.withOutput(voltage));
  }

  @Override
  public void stopRollers() {
    intakeMotor.stopMotor();
    intakeMotorLeft.stopMotor();
  }

  @Override
  public void applyOpenerConfig(boolean slow) {
    if (slow) {
      intakeOpenerMotor.getConfigurator().apply(config.configSlowIntake());
    } else {
      intakeOpenerMotor.getConfigurator().apply(config.configIntakeOpener());
    }
  }
}
