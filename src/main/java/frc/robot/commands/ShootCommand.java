package frc.robot.commands;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.StructArrayPublisher;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Constants;
import frc.robot.subsystems.drive.Drive;
import frc.robot.subsystems.hood.HoodSubsystem;
import frc.robot.subsystems.shooter.ShooterSubsystem;

public class ShootCommand extends Command {
  private final ShooterSubsystem shooterSubsystem;
  private final HoodSubsystem hoodSubsystem;
  private final Drive drive;

  private Translation2d currentPose = new Translation2d(0.0, 0.0);
  private Translation2d targetPose = new Translation2d(0.0, 0.0);
  private Boolean targetIsHub = false;
  private Double[] alliancePositions =
      new Double[] {0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0};

  private final StructArrayPublisher<Pose2d> posePublisher;
  private final Pose2d[] poses;

  public ShootCommand(ShooterSubsystem shooterSubsystem, HoodSubsystem hoodSubsystem, Drive drive) {
    this.posePublisher =
        NetworkTableInstance.getDefault()
            .getStructArrayTopic("Swerve/target", Pose2d.struct)
            .publish();
    this.poses = new Pose2d[] {new Pose2d(this.targetPose, Rotation2d.kZero)};
    this.shooterSubsystem = shooterSubsystem;
    this.hoodSubsystem = hoodSubsystem;
    this.drive = drive;
    this.addRequirements(shooterSubsystem);
  }

  @Override
  public void initialize() {
    this.setAlliancePositionConstants();
  }

  @Override
  public void execute() {
    this.currentPose = this.drive.getPose().getTranslation();
    this.updateTarget();
    this.setHoodPosition();
    this.setShooterRPM();

    this.poses[0] = new Pose2d(this.targetPose, Rotation2d.kZero);
    this.posePublisher.set(this.poses);
    SmartDashboard.putNumber("distance", this.getNegatedDistance());
  }

  @Override
  public void end(boolean interrupted) {}

  @Override
  public boolean isFinished() {
    return false;
  }

  private void updateTarget() {
    if (DriverStation.isTeleop()) {
      if (this.alliancePositions[Constants.FieldConstants.AREA_STARTING_INDEX]
              < this.currentPose.getX()
          && this.currentPose.getX()
              < this.alliancePositions[Constants.FieldConstants.AREA_ENDING_INDEX]) {
        this.targetPose =
            new Translation2d(
                this.alliancePositions[Constants.FieldConstants.HUB_X_INDEX],
                this.alliancePositions[Constants.FieldConstants.HUB_Y_INDEX]);
        this.targetIsHub = true;
      } else {
        this.targetIsHub = false;
        if (this.currentPose.getY()
            < this.alliancePositions[Constants.FieldConstants.HUB_Y_INDEX]) {
          this.targetPose =
              new Translation2d(
                  this.alliancePositions[Constants.FieldConstants.FEEDING_1_X_INDEX],
                  this.alliancePositions[Constants.FieldConstants.FEEDING_1_Y_INDEX]);
        } else {
          this.targetPose =
              new Translation2d(
                  this.alliancePositions[Constants.FieldConstants.FEEDING_2_X_INDEX],
                  this.alliancePositions[Constants.FieldConstants.FEEDING_2_Y_INDEX]);
        }
      }
    } else {
      this.targetIsHub = true;
      this.targetPose =
          new Translation2d(
              this.alliancePositions[Constants.FieldConstants.HUB_X_INDEX],
              this.alliancePositions[Constants.FieldConstants.HUB_Y_INDEX]);
    }
  }

  private Translation2d getNegatedTargetVector() {
    return this.targetPose.minus(this.drive.getPose().getTranslation());
  }

  private Double getNegatedDistance() {
    return this.getNegatedTargetVector().getNorm();
  }

  private Double getInterpolatedHoodPosition() {
    return this.targetIsHub
        ? Constants.HubHoodMap().get(this.getNegatedDistance())
        : Constants.FeederHoodMap().get(this.getNegatedDistance());
  }

  private Double getInterpolatedShooterRPM() {
    return this.targetIsHub
        ? Constants.HubRPMMap().get(this.getNegatedDistance())
        : Constants.FeederRPMMap().get(this.getNegatedDistance());
  }

  private void setHoodPosition() {
    this.hoodSubsystem.setDesiredPosition(this.getInterpolatedHoodPosition());
  }

  private void setShooterRPM() {
    this.shooterSubsystem.setRPM(this.getInterpolatedShooterRPM());
  }

  private void setAlliancePositionConstants() {
    try {
      this.alliancePositions =
          DriverStation.getAlliance().get() == DriverStation.Alliance.Red
              ? Constants.FieldConstants.RED_POSITIONS
              : Constants.FieldConstants.BLUE_POSITIONS;
    } catch (Exception var2) {
      this.alliancePositions = Constants.FieldConstants.RED_POSITIONS;
    }
  }
}
