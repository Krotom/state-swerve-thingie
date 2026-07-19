package frc.robot.subsystems.hood;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import org.littletonrobotics.junction.Logger;

public class HoodSubsystem extends SubsystemBase {
  private final HoodIO io;
  private final HoodIOInputsAutoLogged inputs = new HoodIOInputsAutoLogged();
  private Double desiredPosition = 0.1;
  private Boolean shootMod = false;

  public HoodSubsystem(HoodIO io) {
    this.io = io;
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs("Hood", inputs);

    SmartDashboard.putNumber("HoodDeg", getPosition());
    SmartDashboard.putNumber("DesiredPos", this.desiredPosition);

    if (this.shootMod) {
      io.setTargetPosition(this.desiredPosition);
    } else {
      io.setTargetPosition(0.0);
    }
  }

  public void setDesiredPosition(Double desiredPosition) {
    this.desiredPosition = desiredPosition;
  }

  public void adjustHood(Boolean plus) {
    this.desiredPosition += plus ? 0.05 : -0.05;
  }

  public void setShootMod(Boolean shootMod) {
    this.shootMod = shootMod;
  }

  public Boolean isReady() {
    return this.getError() < 0.1;
  }

  public Double getError() {
    return Math.abs(this.desiredPosition - getPosition());
  }

  public Double getPosition() {
    return inputs.positionRotations;
  }
}
