package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.hood.HoodSubsystem;

public class Prepare2ShootCommand extends Command {
  private final HoodSubsystem hoodSubsystem;

  public Prepare2ShootCommand(HoodSubsystem hoodSubsystem) {
    this.hoodSubsystem = hoodSubsystem;
    // Drivetrain interaction is handled by DriveCommands or state orchestration in RobotContainer
    // now
  }

  @Override
  public void initialize() {
    this.hoodSubsystem.setShootMod(true);
  }

  @Override
  public void execute() {
    // Alignment logic now maps cleanly inside Drive/Swerve tracking components
  }

  @Override
  public void end(boolean interrupted) {
    this.hoodSubsystem.setShootMod(false);
  }

  @Override
  public boolean isFinished() {
    return false;
  }
}
