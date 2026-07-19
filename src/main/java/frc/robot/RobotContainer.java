// Copyright (c) 2021-2026 Littleton Robotics
// http://github.com/Mechanical-Advantage
//
// Use of this source code is governed by a BSD
// license that can be found in the LICENSE file
// at the root directory of this project.

package frc.robot;

import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.auto.NamedCommands;
import edu.wpi.first.wpilibj.GenericHID;
import edu.wpi.first.wpilibj.XboxController;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.ParallelCommandGroup;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.sysid.SysIdRoutine;
import frc.robot.commands.DriveCommands;
import frc.robot.commands.FeedingCommand;
import frc.robot.commands.Prepare2ShootCommand;
import frc.robot.commands.ShootCommand;
import frc.robot.commands.ToggleIntakeCommand;
import frc.robot.generated.TunerConstants;
import frc.robot.subsystems.Orchestrator;
import frc.robot.subsystems.Orchestrator.RobotState;
import frc.robot.subsystems.drive.Drive;
import frc.robot.subsystems.drive.GyroIO;
import frc.robot.subsystems.drive.GyroIOPigeon2;
import frc.robot.subsystems.drive.ModuleIO;
import frc.robot.subsystems.drive.ModuleIOSim;
import frc.robot.subsystems.drive.ModuleIOTalonFX;
import frc.robot.subsystems.feeder.FeederIO;
import frc.robot.subsystems.feeder.FeederIOReal;
import frc.robot.subsystems.feeder.FeederSubsystem;
import frc.robot.subsystems.hood.HoodIO;
import frc.robot.subsystems.hood.HoodIOReal;
import frc.robot.subsystems.hood.HoodSubsystem;
import frc.robot.subsystems.intake.IntakeIO;
import frc.robot.subsystems.intake.IntakeIOReal;
import frc.robot.subsystems.intake.IntakeSubsystem;
import frc.robot.subsystems.shooter.ShooterIO;
import frc.robot.subsystems.shooter.ShooterIOReal;
import frc.robot.subsystems.shooter.ShooterSubsystem;
import org.littletonrobotics.junction.networktables.LoggedDashboardChooser;

/**
 * This class is where the bulk of the robot should be declared. Since Command-based is a
 * "declarative" paradigm, very little robot logic should actually be handled in the {@link Robot}
 * periodic methods (other than the scheduler calls). Instead, the structure of the robot (including
 * subsystems, commands, and button mappings) should be declared here.
 */
public class RobotContainer {
  // Configuration Helper
  private final MotorConfig getConfig = new MotorConfig();

  // Subsystems
  private final Drive drive;
  private final IntakeSubsystem intakeSubsystem;
  private final FeederSubsystem feederSubsystem;
  private final ShooterSubsystem shooterSubsystem;
  private final HoodSubsystem hoodSubsystem;
  private final Orchestrator orchestrator;

  // Controllers
  private final CommandXboxController controller = new CommandXboxController(0);

  // Dashboard inputs
  private final LoggedDashboardChooser<Command> autoChooser;

  private Command getOpenShootCommand() {
    return Commands.runOnce(() -> this.intakeSubsystem.setShootMod(true), this.intakeSubsystem)
        .andThen(
            Commands.runOnce(() -> this.shooterSubsystem.setShootMod(true), this.shooterSubsystem));
  }

  private Command getCloseShootCommand() {
    return Commands.runOnce(() -> this.intakeSubsystem.setShootMod(false), this.intakeSubsystem)
        .andThen(
            Commands.runOnce(
                () -> this.shooterSubsystem.setShootMod(false), this.shooterSubsystem));
  }

  /** The container for the robot. Contains subsystems, OI devices, and commands. */
  public RobotContainer() {
    // Structural pattern matching for all hardware subsystems based on running mode
    switch (Constants.currentMode) {
      case REAL:
        drive =
            new Drive(
                new GyroIOPigeon2(),
                new ModuleIOTalonFX(TunerConstants.FrontLeft),
                new ModuleIOTalonFX(TunerConstants.FrontRight),
                new ModuleIOTalonFX(TunerConstants.BackLeft),
                new ModuleIOTalonFX(TunerConstants.BackRight));

        intakeSubsystem = new IntakeSubsystem(new IntakeIOReal(getConfig));
        feederSubsystem = new FeederSubsystem(new FeederIOReal(getConfig));
        shooterSubsystem = new ShooterSubsystem(new ShooterIOReal(getConfig));
        hoodSubsystem = new HoodSubsystem(new HoodIOReal(getConfig));
        break;

      case SIM:
        drive =
            new Drive(
                new GyroIO() {},
                new ModuleIOSim(TunerConstants.FrontLeft),
                new ModuleIOSim(TunerConstants.FrontRight),
                new ModuleIOSim(TunerConstants.BackLeft),
                new ModuleIOSim(TunerConstants.BackRight));

        intakeSubsystem = new IntakeSubsystem(new IntakeIO() {});
        feederSubsystem = new FeederSubsystem(new FeederIO() {});
        shooterSubsystem = new ShooterSubsystem(new ShooterIO() {});
        hoodSubsystem = new HoodSubsystem(new HoodIO() {});
        break;

      default:
        drive =
            new Drive(
                new GyroIO() {},
                new ModuleIO() {},
                new ModuleIO() {},
                new ModuleIO() {},
                new ModuleIO() {});

        intakeSubsystem = new IntakeSubsystem(new IntakeIO() {});
        feederSubsystem = new FeederSubsystem(new FeederIO() {});
        shooterSubsystem = new ShooterSubsystem(new ShooterIO() {});
        hoodSubsystem = new HoodSubsystem(new HoodIO() {});
        break;
    }

    // Initialize state machine orchestrator
    this.orchestrator =
        new Orchestrator(intakeSubsystem, feederSubsystem, shooterSubsystem, hoodSubsystem);

    // PathPlanner Named Commands mapping
    NamedCommands.registerCommand(
        "intakeOpen", new ToggleIntakeCommand(this.intakeSubsystem, true));
    NamedCommands.registerCommand(
        "intakeClose", new ToggleIntakeCommand(this.intakeSubsystem, false));
    NamedCommands.registerCommand(
        "shoot",
        (new ParallelCommandGroup(
                new Command[] {
                  new FeedingCommand(
                      this.feederSubsystem,
                      this.intakeSubsystem,
                      () -> this.hoodSubsystem.isReady(),
                      () -> this.shooterSubsystem.isReady(),
                      () -> true,
                      false),
                  new Prepare2ShootCommand(this.hoodSubsystem)
                }))
            .withTimeout(2.5));

    autoChooser = new LoggedDashboardChooser<>("Auto Choices", AutoBuilder.buildAutoChooser());

    autoChooser.addOption(
        "Drive Wheel Radius Characterization", DriveCommands.wheelRadiusCharacterization(drive));
    autoChooser.addOption(
        "Drive Simple FF Characterization", DriveCommands.feedforwardCharacterization(drive));
    autoChooser.addOption(
        "Drive SysId (Quasistatic Forward)",
        drive.sysIdQuasistatic(SysIdRoutine.Direction.kForward));
    autoChooser.addOption(
        "Drive SysId (Quasistatic Reverse)",
        drive.sysIdQuasistatic(SysIdRoutine.Direction.kReverse));
    autoChooser.addOption(
        "Drive SysId (Dynamic Forward)", drive.sysIdDynamic(SysIdRoutine.Direction.kForward));
    autoChooser.addOption(
        "Drive SysId (Dynamic Reverse)", drive.sysIdDynamic(SysIdRoutine.Direction.kReverse));

    configureButtonBindings();
  }

  /**
   * Use this method to define your button->command mappings. Buttons can be created by
   * instantiating a {@link GenericHID} or one of its subclasses ({@link
   * edu.wpi.first.wpilibj.Joystick} or {@link XboxController}), and then passing it to a {@link
   * edu.wpi.first.wpilibj2.command.button.JoystickButton}.
   */
  private void configureButtonBindings() {
    // Default drive mapping
    drive.setDefaultCommand(
        DriveCommands.joystickDrive(
            drive,
            () -> -controller.getLeftY(),
            () -> -controller.getLeftX(),
            () -> -controller.getRightX()));

    // Target tracking background routine for calculation maps
    shooterSubsystem.setDefaultCommand(new ShootCommand(shooterSubsystem, hoodSubsystem, drive));

    // Setup direct state changes using Orchestrator machine while keeping physical modifiers
    // Right Trigger Binding
    controller
        .rightTrigger()
        .whileTrue(
            Commands.startEnd(
                    () -> orchestrator.setState(RobotState.SCORING),
                    () -> orchestrator.setState(RobotState.READY),
                    orchestrator)
                .alongWith(new Prepare2ShootCommand(hoodSubsystem))
                .alongWith(getOpenShootCommand()))
        .onFalse(getCloseShootCommand());

    // Left Trigger Binding
    controller
        .leftTrigger()
        .whileTrue(
            Commands.startEnd(
                    () -> orchestrator.setState(RobotState.SCORING),
                    () -> orchestrator.setState(RobotState.READY),
                    orchestrator)
                .alongWith(new Prepare2ShootCommand(hoodSubsystem))
                .alongWith(getOpenShootCommand()))
        .onFalse(getCloseShootCommand());

    // Deployment manipulation states
    controller
        .x()
        .onTrue(
            Commands.startEnd(
                () -> orchestrator.setState(RobotState.INTAKING),
                () -> orchestrator.setState(RobotState.READY),
                orchestrator));

    controller
        .b()
        .onTrue(Commands.runOnce(() -> orchestrator.setState(RobotState.READY), orchestrator));
  }

  /**
   * Use this to pass the autonomous command to the main {@link Robot} class.
   *
   * @return the command to run in autonomous
   */
  public Command getAutonomousCommand() {
    return autoChooser.get();
  }

  public void openShoot() {
    this.intakeSubsystem.setShootMod(true);
    this.shooterSubsystem.setShootMod(true);
  }

  public void closeFeed() {
    this.feederSubsystem.setFeeding(false);
    this.intakeSubsystem.setShootMod(false);
    this.shooterSubsystem.setShootMod(false);
  }
}
