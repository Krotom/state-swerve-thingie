// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.subsystems.feeder.FeederSubsystem;
import frc.robot.subsystems.hood.HoodSubsystem;
import frc.robot.subsystems.intake.IntakeSubsystem;
import frc.robot.subsystems.shooter.ShooterSubsystem;
import org.littletonrobotics.junction.Logger;

public class Orchestrator extends SubsystemBase {
  public enum RobotState {
    READY,
    SCORING,
    INTAKING
  }

  private RobotState currentState = RobotState.READY;

  // Dependencies on mechanism subsystems
  private final IntakeSubsystem intake;
  private final FeederSubsystem feeder;
  private final ShooterSubsystem shooter;
  private final HoodSubsystem hood;

  public void setState(RobotState state) {
    this.currentState = state;
  }

  /** Creates a new Orchestrator. */
  public Orchestrator(
      IntakeSubsystem intake,
      FeederSubsystem feeder,
      ShooterSubsystem shooter,
      HoodSubsystem hood) {
    this.intake = intake;
    this.feeder = feeder;
    this.shooter = shooter;
    this.hood = hood;
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
    // Log the high-level state for AdvantageScope
    Logger.recordOutput("Orchestrator/State", currentState.toString());

    // Orchestration Logic
    switch (currentState) {
      case READY:
        intake.setShootMod(false);
        feeder.setFeeding(false);
        shooter.setShootMod(false);
        hood.setShootMod(false);
        break;

      case INTAKING:
        intake.setIntakePos(true);
        intake.setShootMod(false);

        feeder.setFeeding(false);
        shooter.setShootMod(false);
        hood.setShootMod(false);
        break;

      case SCORING:
        intake.setShootMod(true);
        shooter.setShootMod(true);
        hood.setShootMod(true);

        if (hood.isReady() && shooter.isReady()) {
          feeder.setFeeding(true);
          intake.shootClose(false);
        } else {
          feeder.setFeeding(false);
        }
        break;
    }
  }
}
