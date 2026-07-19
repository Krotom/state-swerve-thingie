package frc.robot.subsystems.feeder;

import org.littletonrobotics.junction.AutoLog;

public interface FeederIO {
  @AutoLog
  public static class FeederIOInputs {
    public double feederRightAppliedVolts = 0.0;
    public double feederLeftAppliedVolts = 0.0;
    public double conveyorAppliedVolts = 0.0;
  }

  default void updateInputs(FeederIOInputs inputs) {}

  default void setVoltages(double feederVolt, double conveyorVolt) {}

  default void stopAll() {}
}
