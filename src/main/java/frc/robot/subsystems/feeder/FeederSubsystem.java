package frc.robot.subsystems.feeder;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import org.littletonrobotics.junction.Logger;

public class FeederSubsystem extends SubsystemBase {
  private final FeederIO io;
  private final FeederIOInputsAutoLogged inputs = new FeederIOInputsAutoLogged();
  private Boolean feeding = false;

  public FeederSubsystem(FeederIO io) {
    this.io = io;
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs("Feeder", inputs);

    if (this.feeding) {
      this.feed();
    } else {
      this.stop();
    }
  }

  public void feed() {
    io.setVoltages(3.0, 3.5);
  }

  public void setFeeding(Boolean feeding) {
    this.feeding = feeding;
  }

  public void stop() {
    io.stopAll();
  }
}
