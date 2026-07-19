package frc.robot.commands;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.feeder.FeederSubsystem;
import frc.robot.subsystems.intake.IntakeSubsystem;
import java.util.function.Supplier;

public class FeedingCommand extends Command {
  private final FeederSubsystem feederSubsystem;
  private final IntakeSubsystem intakeSubsystem;
  private final Supplier<Boolean> isHoodReady;
  private final Supplier<Boolean> isShooterReady;
  private final Supplier<Boolean> isSwerveReady;
  private final Boolean open;
  private boolean closeIntake = false;

  public FeedingCommand(
      FeederSubsystem feederSubsystem,
      IntakeSubsystem intakeSubsystem,
      Supplier<Boolean> isHoodReady,
      Supplier<Boolean> isShooterReady,
      Supplier<Boolean> isSwerveReady,
      Boolean open) {
    this.feederSubsystem = feederSubsystem;
    this.intakeSubsystem = intakeSubsystem;
    this.isHoodReady = isHoodReady;
    this.isShooterReady = isShooterReady;
    this.isSwerveReady = isSwerveReady;
    this.open = open;
    this.closeIntake = false;
    this.addRequirements(feederSubsystem);
  }

  @Override
  public void initialize() {
    this.closeIntake = false;
  }

  @Override
  public void execute() {
    if (this.isHoodReady.get() && this.isShooterReady.get() && this.isSwerveReady.get()) {
      this.feederSubsystem.setFeeding(true);
      if (!this.closeIntake) {
        this.intakeSubsystem.shootClose(this.open);
      }
      this.closeIntake = true;
    } else {
      this.feederSubsystem.setFeeding(true);
    }
    SmartDashboard.putBoolean("isHoodReady", this.isHoodReady.get());
    SmartDashboard.putBoolean("isShooterReady", this.isShooterReady.get());
    SmartDashboard.putBoolean("isSwerveReady", this.isSwerveReady.get());
  }

  @Override
  public void end(boolean interrupted) {
    this.feederSubsystem.setFeeding(false);
  }

  @Override
  public boolean isFinished() {
    return false;
  }
}
