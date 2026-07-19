// Copyright (c) 2021-2026 Littleton Robotics
// http://github.com/Mechanical-Advantage
//
// Use of this source code is governed by a BSD
// license that can be found in the LICENSE file
// at the root directory of this project.

package frc.robot;

import com.ctre.phoenix6.CANBus;
import edu.wpi.first.math.interpolation.InterpolatingDoubleTreeMap;
import edu.wpi.first.wpilibj.RobotBase;

/**
 * This class defines the runtime mode used by AdvantageKit. The mode is always "real" when running
 * on a roboRIO. Change the value of "simMode" to switch between "sim" (physics sim) and "replay"
 * (log replay from a file).
 */
public final class Constants {
  public static final Mode simMode = Mode.SIM;
  public static final Mode currentMode = RobotBase.isReal() ? Mode.REAL : simMode;

  public static enum Mode {
    /** Running on a real robot. */
    REAL,

    /** Running a physics simulator. */
    SIM,

    /** Replaying from a log file. */
    REPLAY
  }

  public static class MotorConstants {
    public static final CANBus RIO = new CANBus("rio");
    public static final CANBus CANIVORE = new CANBus("Canivore");

    public static final Integer CONVEYOR_MOTOR_ID = 10;
    public static final Integer FEEDER_L_MOTOR_ID = 55;
    public static final Integer FEEDER_R_MOTOR_ID = 58;
    public static final Integer INTAKE_RIGHT_ID = 54;
    public static final Integer INTAKE_LEFT_ID = 56;
    public static final Integer INTAKE_OPENER_MOTOR_ID = 25;
    public static final Integer INTAKE_CANCODER_MOTOR_ID = 5;
    public static final Integer SHOOTER_LU_MOTOR_ID = 57;
    public static final Integer SHOOTER_LD_MOTOR_ID = 51;
    public static final Integer SHOOTER_RU_MOTOR_ID = 52;
    public static final Integer SHOOTER_RD_MOTOR_ID = 50;
    public static final Integer HOOD_MOTOR_ID = 53;
    public static final Integer CAN_RANGE_ID = 29;
  }

  public static class LimelightConstants {
    public static final String LIMELIGHT_1_NAME = "limelight-shooter";
    public static final String LIMELIGHT_2_NAME = "limelight-intake";
  }

  public static class FeederConstants {}

  public static class ShooterConstants {
    public static final Double STATOR_CURRENT_LIMIT = 80.0;

    public static final Double CRUISE_VELOCITY = 999999999.0;
    public static final Double ACCERELATION = 9999999.0;
    public static final Double JERK = 0.0;

    public static final Double kS = 0.25;
    public static final Double kV = 0.119;
    public static final Double kA = 0.01;

    public static final Double kP = 0.01;
    public static final Double kI = 0.01;
    public static final Double kD = 0.01;
  }

  public static class IntakeConstants {
    public static final Double STATOR_CURRENT_LIMIT = 50.0;

    public static final Double CRUISE_VELOCITY = 100.0;
    public static final Double ACCERELATION = 200.0;
    public static final Double JERK = 0.0;

    public static final Double kS = 0.25;
    public static final Double kV = 0.12;
    public static final Double kA = 0.01;

    public static final Double kP = 20.0;
    public static final Double kI = 0.0;
    public static final Double kD = 0.0;

    public static final Double FORWARD_LIMIT = 20.5;
    public static final Double REVERSE_LIMIT = -0.02;

    public static final Boolean FORWARD_LIMIT_ENABLED = false;
    public static final Boolean REVERSE_LIMIT_ENABLED = false;

    public static final Double[] SETPOINTS = {3.0, 15.0};
    public static final Integer CLOSE_INTAKE_INDEX = 0;
    public static final Integer OPEN_INTAKE_INDEX = 1;

    public static final Integer STARTING_INDEX = 0;
  }

  public static class RollerConstants {
    public static final Double STATOR_CURRENT_LIMIT = 80.0;
  }

  public static class HoodConstants {
    public static final Double STATOR_CURRENT_LIMIT = 20.0;

    public static final Double CRUISE_VELOCITY = 1000.0;
    public static final Double ACCERELATION = 1000.0;
    public static final Double JERK = 0.0;

    public static final Double kS = 0.25;
    public static final Double kV = 0.12;
    public static final Double kA = 0.01;

    public static final Double kP = 40.0;
    public static final Double kI = 5.0;
    public static final Double kD = 0.1;
  }

  public static class FieldConstants {
    public static final Integer HUB_X_INDEX = 0;
    public static final Integer HUB_Y_INDEX = 1;
    public static final Integer FEEDING_1_X_INDEX = 2;
    public static final Integer FEEDING_1_Y_INDEX = 3;
    public static final Integer FEEDING_2_X_INDEX = 4;
    public static final Integer FEEDING_2_Y_INDEX = 5;
    public static final Integer AREA_STARTING_INDEX = 6;
    public static final Integer AREA_ENDING_INDEX = 7;
    public static final Integer TRENCH_STARTING_INDEX = 8;
    public static final Integer TRENCH_ENDING_INDEX = 9;

    public static final Double RED_HUB_X = 12.0;
    public static final Double RED_HUB_Y = 4.0;
    public static final Double RED_FEEDING_AREA_1_X = 14.0;
    public static final Double RED_FEEDING_AREA_1_Y = 2.0;
    public static final Double RED_FEEDING_AREA_2_X = 14.0;
    public static final Double RED_FEEDING_AREA_2_Y = 6.0;
    public static final Double RED_AREA_STARTING_X = 11.0;
    public static final Double RED_AREA_ENDING_X = 18.0;
    public static final Double RED_TRENCH_STARTING_X = 11.0;
    public static final Double RED_TRENCH_ENDING_X = 13.0;

    public static final Double BLUE_HUB_X = 4.6;
    public static final Double BLUE_HUB_Y = 4.0;
    public static final Double BLUE_FEEDING_AREA_1_X = 2.0;
    public static final Double BLUE_FEEDING_AREA_1_Y = 2.0;
    public static final Double BLUE_FEEDING_AREA_2_X = 2.0;
    public static final Double BLUE_FEEDING_AREA_2_Y = 6.0;
    public static final Double BLUE_AREA_STARTING_X = -2.0;
    public static final Double BLUE_AREA_ENDING_X = 5.5;
    public static final Double BLUE_TRENCH_STARTING_X = 3.5;
    public static final Double BLUE_TRENCH_ENDING_X = 5.5;

    public static final Double[] NO_FEED_ZONE_X = {5.5, 11.0};
    public static final Double[] NO_FEED_ZONE_Y = {3.0, 5.0};

    public static Double[] RED_POSITIONS = {
      RED_HUB_X, RED_HUB_Y,
      RED_FEEDING_AREA_1_X, RED_FEEDING_AREA_1_Y,
      RED_FEEDING_AREA_2_X, RED_FEEDING_AREA_2_Y,
      RED_AREA_STARTING_X, RED_AREA_ENDING_X,
      RED_TRENCH_STARTING_X, RED_TRENCH_ENDING_X
    };

    public static Double[] BLUE_POSITIONS = {
      BLUE_HUB_X, BLUE_HUB_Y,
      BLUE_FEEDING_AREA_1_X, BLUE_FEEDING_AREA_1_Y,
      BLUE_FEEDING_AREA_2_X, BLUE_FEEDING_AREA_2_Y,
      BLUE_AREA_STARTING_X, BLUE_AREA_ENDING_X,
      BLUE_TRENCH_STARTING_X, BLUE_TRENCH_ENDING_X
    };
  }

  public static InterpolatingDoubleTreeMap HubHoodMap() {
    InterpolatingDoubleTreeMap treeMap = new InterpolatingDoubleTreeMap();
    treeMap.put(1.3, 0.5); // Metre cinsinden uzaklık, hood açısı
    treeMap.put(3.75, 3.0); // Metre cinsinden uzaklık, hood açısı*/

    /*treeMap.put(3.9, 2.6);//Metre cinsinden uzaklık, hood açısı
    treeMap.put(1.0, 0.350);//Metre cinsinden uzaklık, hood açısı*/

    // treeMap.put(3.9, 2.6);//Metre cinsinden uzaklık, hood açısı

    return treeMap;
  }

  public static InterpolatingDoubleTreeMap HubRPMMap() {
    InterpolatingDoubleTreeMap treeMap = new InterpolatingDoubleTreeMap();
    treeMap.put(1.3, 2575.0); // Metre cinsinden uzaklık, hood açısı
    treeMap.put(3.2, 2775.0); // Metre cinsinden uzaklık, hood açısı
    treeMap.put(3.95, 2925.0); // Metre cinsinden uzaklık, hood açısı
    treeMap.put(4.95, 3125.0); // Metre cinsinden uzaklık, hood açısı*/

    // treeMap.put(2.0, 2900.0);
    // treeMap.put(4.6, 3200.0);//Metre cinsinden uzaklık, hood açısı
    return treeMap;
  }

  public static InterpolatingDoubleTreeMap HubTimeMap() {
    InterpolatingDoubleTreeMap treeMap = new InterpolatingDoubleTreeMap();
    treeMap.put(1.3, 1.0); // Metre cinsinden uzaklık, hood açısı
    treeMap.put(3.75, 1.0); // Metre cinsinden uzaklık, hood açısı
    return treeMap;
  }

  public static InterpolatingDoubleTreeMap FeederHoodMap() {
    InterpolatingDoubleTreeMap treeMap = new InterpolatingDoubleTreeMap();
    treeMap.put(1.3, 4.0); // Metre cinsinden uzaklık, hood açısı
    treeMap.put(3.75, 4.0); // Metre cinsinden uzaklık, hood açısı
    return treeMap;
  }

  public static InterpolatingDoubleTreeMap FeederRPMMap() {
    InterpolatingDoubleTreeMap treeMap = new InterpolatingDoubleTreeMap();
    treeMap.put(3.75, 2750.0); // Metre cinsinden uzaklık, hood açısı
    treeMap.put(8.0, 4000.0);
    treeMap.put(16.0, 6000.0);
    return treeMap;
  }

  public static InterpolatingDoubleTreeMap FeederTimeMap() {
    InterpolatingDoubleTreeMap treeMap = new InterpolatingDoubleTreeMap();
    treeMap.put(1.3, 1.0); // Metre cinsinden uzaklık, hood açısı
    treeMap.put(3.75, 1.0); // Metre cinsinden uzaklık, hood açısı
    return treeMap;
  }
}
