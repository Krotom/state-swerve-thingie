package frc.robot.subsystems.shooter;

import org.littletonrobotics.junction.AutoLog;

public interface ShooterIO {
  @AutoLog
  public static class ShooterIOInputs {
    public double currentVelocityRPM = 0.0;
    public double rightUpAppliedVolts = 0.0;
    public double rightDownAppliedVolts = 0.0;
  }

  default void updateInputs(ShooterIOInputs inputs) {}

  default void setTargetVelocityRPM(double targetRPM) {}

  default void stopAll() {}
}
