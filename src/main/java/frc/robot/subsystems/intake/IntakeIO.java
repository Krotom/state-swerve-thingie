package frc.robot.subsystems.intake;

import org.littletonrobotics.junction.AutoLog;

public interface IntakeIO {
  @AutoLog
  public static class IntakeIOInputs {
    public double openerPosition = 0.0;
    public double openerStatorCurrent = 0.0;
    public double rollerRightStatorCurrent = 0.0;
    public double rollerLeftStatorCurrent = 0.0;
  }

  default void updateInputs(IntakeIOInputs inputs) {}

  default void setOpenerPosition(double position) {}

  default void setRollerVoltage(double voltage) {}

  default void stopRollers() {}

  default void applyOpenerConfig(boolean slow) {}
}
