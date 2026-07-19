package frc.robot.subsystems.intake;

import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants;
import org.littletonrobotics.junction.Logger;

public class IntakeSubsystem extends SubsystemBase {
  private final IntakeIO io;
  private final IntakeIOInputsAutoLogged inputs = new IntakeIOInputsAutoLogged();

  private Integer index = Constants.IntakeConstants.STARTING_INDEX;
  private boolean shootMod = false;
  private boolean isManualReversing = false;
  private Boolean rolling = false;
  private Double openerCurrentLimit = 60.0;
  private final Timer closeTimer = new Timer();
  private int timerBonus = Integer.MAX_VALUE;
  private boolean isAutoUnjamming = false;
  private final Timer unjamTimer = new Timer();
  private final Timer stallDurationTimer = new Timer();

  private final double rollingStartPos = 5.0;
  private Boolean lastConfigSlow = false;

  public IntakeSubsystem(IntakeIO io) {
    this.io = io;
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs("Intake", inputs);

    if (closeTimer.get() + (double) timerBonus > 1.6) {
      driveSmartIntake();
      closeTimer.stop();
    }
    checkStallCondition();
    handleRollerLogic();

    SmartDashboard.putNumber("intakePos", getPosition());
    SmartDashboard.putBoolean("intakeRolling", rolling);
  }

  private void checkStallCondition() {
    if (!isManualReversing && !isAutoUnjamming) {
      if (getPosition() > rollingStartPos) {
        if (inputs.rollerRightStatorCurrent > 60.0) {
          stallDurationTimer.start();
          if (stallDurationTimer.get() > 0.8) {
            startAutoUnjam();
          }
        } else {
          stallDurationTimer.stop();
          stallDurationTimer.reset();
        }
      } else {
        stallDurationTimer.stop();
        stallDurationTimer.reset();
      }
    } else {
      stallDurationTimer.stop();
      stallDurationTimer.reset();
    }
  }

  private void startAutoUnjam() {
    isAutoUnjamming = true;
    unjamTimer.reset();
    unjamTimer.start();
    stallDurationTimer.stop();
    stallDurationTimer.reset();
  }

  private void handleRollerLogic() {
    if (isManualReversing) {
      isAutoUnjamming = false;
      io.setRollerVoltage(-3.0);
    } else if (isAutoUnjamming) {
      if (unjamTimer.get() > 0.5) {
        isAutoUnjamming = false;
        unjamTimer.stop();
      } else {
        io.setRollerVoltage(-3.0);
      }
    } else if (getPosition() > rollingStartPos) {
      rolling = true;
      if (!shootMod) {
        io.setRollerVoltage(9.0);
      } else {
        io.setRollerVoltage(3.0);
      }
    } else {
      rolling = false;
      io.stopRollers();
    }
  }

  public void setIntakePos(Boolean open) {
    if (open) {
      index = 1;
      openerCurrentLimit = 60.0;
    } else {
      index = 0;
      openerCurrentLimit = 60.0;
    }
    timerBonus = Integer.MAX_VALUE;
    closeTimer.reset();
    closeTimer.stop();
    if (lastConfigSlow) {
      io.applyOpenerConfig(false);
    }
    lastConfigSlow = false;
  }

  private void driveSmartIntake() {
    if (Math.abs(inputs.openerStatorCurrent) < openerCurrentLimit) {
      io.setOpenerPosition(Constants.IntakeConstants.SETPOINTS[index]);
    } else {
      io.setOpenerPosition(Constants.IntakeConstants.SETPOINTS[1 - index]);
    }
  }

  public void shootClose(Boolean open) {
    if (open) {
      index = 1;
    } else {
      index = 0;
    }
    timerBonus = 0;
    closeTimer.restart();
    openerCurrentLimit = 60.0;
    if (!lastConfigSlow) {
      io.applyOpenerConfig(true);
    }
    lastConfigSlow = true;
  }

  public void setShootMod(Boolean open) {
    this.shootMod = open;
  }

  public void toggleReverse() {
    this.isManualReversing = !this.isManualReversing;
  }

  public Double getPosition() {
    return inputs.openerPosition;
  }
}
