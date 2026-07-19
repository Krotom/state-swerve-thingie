package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.intake.IntakeSubsystem;

public class ToggleIntakeCommand extends Command {
  private final IntakeSubsystem intakeSubsystem;
  private final Boolean open;

  public ToggleIntakeCommand(IntakeSubsystem intakeSubsystem, Boolean open) {
    this.intakeSubsystem = intakeSubsystem;
    this.open = open;
    this.addRequirements(intakeSubsystem);
  }

  @Override
  public void initialize() {
    this.intakeSubsystem.setIntakePos(this.open);
  }

  @Override
  public void execute() {}

  @Override
  public void end(boolean interrupted) {}

  @Override
  public boolean isFinished() {
    return true;
  }
}
