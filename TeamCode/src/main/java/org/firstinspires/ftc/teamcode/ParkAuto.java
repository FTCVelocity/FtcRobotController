
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name = "Auto - 1127", group = "Auto")

public class ParkAuto extends LinearOpMode {

	// GoBILDA 435 RPM Yellow Jacket, 13.7:1
	private static final double TICKS_PER_MOTOR_REV = 28.0;
	private static final double GEAR_RATIO = 13.7;
	private static final double WHEEL_DIAMETER = 4;
	private static final double DISTANCE_INCHES = 12.0;

	private static final double DRIVE_POWER = 1;
	private static final double TIMEOUT_SECONDS = 3.0;
	private DcMotor frontLeft;

	private DcMotor backLeft;
	private DcMotor frontRight;
	private DcMotor backRight;

	private int getTargetTicks() {
		double ticksPerWheelRev =
				TICKS_PER_MOTOR_REV * GEAR_RATIO;

		double wheelCircumference =
				Math.PI * WHEEL_DIAMETER;

		return (int) Math.round(
				DISTANCE_INCHES
						* ticksPerWheelRev
						/ wheelCircumference
		);
	}

	private void stopMotors() {
		frontLeft.setPower(0);
		backLeft.setPower(0);
		frontRight.setPower(0);
		backRight.setPower(0);
	}

	@Override
	public void runOpMode() {

		// Get drive motors
		frontLeft = hardwareMap.get(DcMotor.class, "frontleft");
		backLeft = hardwareMap.get(DcMotor.class, "backleft");
		frontRight = hardwareMap.get(DcMotor.class, "frontright");
		backRight = hardwareMap.get(DcMotor.class, "backright");

		// Match the motor directions in your Constants.java
		frontLeft.setDirection(DcMotor.Direction.FORWARD);
		backLeft.setDirection(DcMotor.Direction.FORWARD);
		frontRight.setDirection(DcMotor.Direction.REVERSE);
		backRight.setDirection(DcMotor.Direction.REVERSE);

		// Brake when power is zero
		frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
		backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
		frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
		backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

		// Reset encoders
		frontLeft.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
		backLeft.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
		frontRight.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
		backRight.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

		frontLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
		backLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
		frontRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
		backRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

		int targetTicks = getTargetTicks();

		telemetry.addLine("Park Auto Ready");
		telemetry.addData("Target Ticks", targetTicks);
		telemetry.addData("Distance", DISTANCE_INCHES);

		telemetry.update();

		waitForStart();

		if (isStopRequested()) {
			stopMotors();
			return;
		}

		// Set target positions
		frontLeft.setTargetPosition(targetTicks);
		backLeft.setTargetPosition(targetTicks);
		frontRight.setTargetPosition(targetTicks);
		backRight.setTargetPosition(targetTicks);

		// Move to target
		frontLeft.setMode(DcMotor.RunMode.RUN_TO_POSITION);
		backLeft.setMode(DcMotor.RunMode.RUN_TO_POSITION);
		frontRight.setMode(DcMotor.RunMode.RUN_TO_POSITION);
		backRight.setMode(DcMotor.RunMode.RUN_TO_POSITION);

		frontLeft.setPower(DRIVE_POWER);
		backLeft.setPower(DRIVE_POWER);
		frontRight.setPower(DRIVE_POWER);
		backRight.setPower(DRIVE_POWER);

		ElapsedTime timer = new ElapsedTime();

		// Continue until all motors reach their targets
		// or the timeout is reached.
		while (opModeIsActive()
				&& timer.seconds() < TIMEOUT_SECONDS
				&& (frontLeft.isBusy()
				|| backLeft.isBusy()
				|| frontRight.isBusy()
				|| backRight.isBusy())) {

			telemetry.addData("Front Left", frontLeft.getCurrentPosition());
			telemetry.addData("Back Left", backLeft.getCurrentPosition());
			telemetry.addData("Front Right", frontRight.getCurrentPosition());
			telemetry.addData("Back Right", backRight.getCurrentPosition());
			telemetry.addData("Target", targetTicks);

			telemetry.update();

			idle();
		}

		// Stop all motors
		stopMotors();

		frontLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
		backLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
		frontRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
		backRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

		// Stay parked for the remainder of Autonomous
		while (opModeIsActive()) {

			telemetry.addLine("PARKED");
			telemetry.update();
			idle();
		}
	}
}
