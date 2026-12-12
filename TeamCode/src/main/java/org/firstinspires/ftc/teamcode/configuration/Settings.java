package org.firstinspires.ftc.teamcode.configuration;

public class Settings {
	public static class Rollers {

		public static double INTAKE_SPEED = 0.75;
		public static double INTAKE_STOP = 0;
		public static double INTAKE_OUT = -1;
		public static double MIDDLE_IN = 1;
		public static double MIDDLE_STOP = 0;
		public static double MIDDLE_OUT = -1;

		public static double END_IN_TICKS_PER_SECOND = 1250;
		public static double END_VELOCITY_P = 10.6;
		public static double END_VELOCITY_F = 20.5;
		public static double END_STOP = 0;
		public static double END_OUT = -0.7;  //THIS WONT DO ANYTHING

		public static double ASSIST_SPEED = 1.0;
		public static double ASSIST_STOP = 0;
	}

	public static class Controls {
		// Which gamepad's triggers drive the assist roller (RT in, LT out).
		// Note: gamepad 2 triggers already run the intake, so keep this on 1 unless that changes.
		public static int ASSIST_GAMEPAD = 1;
		public static double ASSIST_DEADBAND = 0.05;
		public static boolean ASSIST_INVERT = true;
	}

	public static class Hardware {
		public static String TURRET = "turret";
		public static String PINPOINT = "pinpoint";
		public static String LAUNCHER_LEFT = "outtakeleft";
		public static String LAUNCHER_RIGHT = "outtakeright";
		public static String INTAKE = "intake";
		public static String MIDDLE = "middleWheels";
		public static String END = "finalWheels";
		public static String THIRD_INTAKE_FINAL_ASSIST = "thirdIntakeFinalAssist";
	}

	public static class Launcher {

		public static double CLOSE_VELOCITY = 2600;  //previous value 2600
		public static double FAR_VELOCITY = 3600;
		public static double MAX_SPEED_ERROR = 50;
		public static double TICKS_PER_REVOLUTION = 28;
	}

	public static class Turret {
		public static double SPEED = 0.2;
		public static int MIN_TICKS = -500;   // Tune these
		public static int MAX_TICKS = 500;
	}

	public static class Auto {
		public static double ROLL_TIME = 6.0; // Time in seconds to run rollers
	}
}
