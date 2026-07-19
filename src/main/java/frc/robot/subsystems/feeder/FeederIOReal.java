package frc.robot.subsystems.feeder;

import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.TalonFX;
import frc.robot.Constants;
import frc.robot.MotorConfig;

public class FeederIOReal implements FeederIO {
  private final TalonFX feederRightMotor;
  private final TalonFX feederLeftMotor;
  private final TalonFX conveyorMotor;
  private final VoltageOut voltage = new VoltageOut(0.0).withEnableFOC(true);

  public FeederIOReal(MotorConfig getConfig) {
    this.feederRightMotor =
        new TalonFX(Constants.MotorConstants.FEEDER_R_MOTOR_ID, Constants.MotorConstants.CANIVORE);
    this.feederLeftMotor =
        new TalonFX(Constants.MotorConstants.FEEDER_L_MOTOR_ID, Constants.MotorConstants.CANIVORE);
    this.conveyorMotor =
        new TalonFX(Constants.MotorConstants.CONVEYOR_MOTOR_ID, Constants.MotorConstants.RIO);

    this.feederRightMotor.getConfigurator().apply(getConfig.configFeeder());
    this.feederLeftMotor.getConfigurator().apply(getConfig.configFeederReverse());
    this.conveyorMotor.getConfigurator().apply(getConfig.configRevolver());
  }

  @Override
  public void updateInputs(FeederIOInputs inputs) {
    inputs.feederRightAppliedVolts = feederRightMotor.getMotorVoltage().getValueAsDouble();
    inputs.feederLeftAppliedVolts = feederLeftMotor.getMotorVoltage().getValueAsDouble();
    inputs.conveyorAppliedVolts = conveyorMotor.getMotorVoltage().getValueAsDouble();
  }

  @Override
  public void setVoltages(double feederVolt, double conveyorVolt) {
    feederRightMotor.setControl(voltage.withOutput(feederVolt));
    feederLeftMotor.setControl(voltage.withOutput(feederVolt));
    conveyorMotor.setControl(voltage.withOutput(conveyorVolt));
  }

  @Override
  public void stopAll() {
    feederRightMotor.stopMotor();
    feederLeftMotor.stopMotor();
    conveyorMotor.stopMotor();
  }
}
