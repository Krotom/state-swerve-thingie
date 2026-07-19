package frc.robot.subsystems.shooter;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import java.util.Optional;
import org.littletonrobotics.junction.Logger;

public class ShooterSubsystem extends SubsystemBase {
  private final ShooterIO io;
  private final ShooterIOInputsAutoLogged inputs = new ShooterIOInputsAutoLogged();

  private Boolean shootMod = false;
  public Double rpm = 2750.0;
  private Boolean willHubBeActive = false;
  private Double time2Change = 0.0;

  public ShooterSubsystem(ShooterIO io) {
    this.io = io;
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs("Shooter", inputs);

    if (this.shootMod) {
      io.setTargetVelocityRPM(this.rpm);
    } else {
      io.stopAll();
    }

    SmartDashboard.putNumber("shooterError", getError());
    SmartDashboard.putNumber("shooterRpm", getRPM());
    SmartDashboard.putNumber("desRPM", this.rpm);
    SmartDashboard.putBoolean("HubActive", isHubActive());
    SmartDashboard.putBoolean("willHubBeActive", this.willHubBeActive);
    SmartDashboard.putNumber("Time2Change", this.time2Change);
    SmartDashboard.putNumber("Time", DriverStation.getMatchTime());
  }

  public void setRPM(Double rpm) {
    this.rpm = rpm;
  }

  public void adjustRPM(Boolean plus) {
    this.rpm += plus ? 25.0 : -25.0;
  }

  public Boolean isReady() {
    return true;
  }

  public Double getError() {
    return Math.abs(this.rpm - getRPM());
  }

  public Double getRPM() {
    return inputs.currentVelocityRPM;
  }

  public void setShootMod(Boolean open) {
    this.shootMod = open;
  }

  private boolean isHubActive() {
    Optional<DriverStation.Alliance> alliance = DriverStation.getAlliance();
    double matchTime = DriverStation.getMatchTime();
    String gameData = DriverStation.getGameSpecificMessage().toUpperCase();
    if (alliance.isEmpty()) {
      return false;
    } else if (DriverStation.isAutonomousEnabled()) {
      this.time2Change = matchTime;
      this.willHubBeActive = true;
      return true;
    } else if (!DriverStation.isTeleopEnabled()) {
      return false;
    } else if (gameData.isEmpty()) {
      return true;
    } else {
      boolean redInactiveFirst = false;
      switch (gameData.charAt(0)) {
        case 'B' -> redInactiveFirst = false;
        case 'R' -> redInactiveFirst = true;
        default -> {
          return true;
        }
      }
      boolean shift1Active;
      switch (alliance.get()) {
        case Red -> shift1Active = !redInactiveFirst;
        case Blue -> shift1Active = redInactiveFirst;
        default -> throw new IncompatibleClassChangeError();
      }
      if (matchTime > 130.0) {
        this.time2Change = matchTime - 130.0;
        this.willHubBeActive = shift1Active;
        return true;
      } else if (matchTime > 105.0) {
        this.time2Change = matchTime - 105.0;
        this.willHubBeActive = !shift1Active;
        return shift1Active;
      } else if (matchTime > 80.0) {
        this.time2Change = matchTime - 80.0;
        this.willHubBeActive = shift1Active;
        return !shift1Active;
      } else if (matchTime > 55.0) {
        this.time2Change = matchTime - 55.0;
        this.willHubBeActive = !shift1Active;
        return shift1Active;
      } else if (matchTime > 30.0) {
        this.time2Change = matchTime - 30.0;
        this.willHubBeActive = true;
        return !shift1Active;
      } else {
        this.time2Change = matchTime - 0.0;
        this.willHubBeActive = true;
        return true;
      }
    }
  }
}
