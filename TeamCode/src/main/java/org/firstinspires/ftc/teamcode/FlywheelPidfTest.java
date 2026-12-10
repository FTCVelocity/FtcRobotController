package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.configuration.Settings;
import org.firstinspires.ftc.teamcode.hardware.Launcher;

/**
 * Tunes the flywheel velocity PIDF using this season's motor names, directions and RPM targets.
 *
 * Gamepad 1:
 *   A                flywheel on / off
 *   Y                switch target between CLOSE and FAR velocity
 *   D-pad up/down    P +/- step
 *   D-pad right/left F +/- step
 *   B                cycle step size
 *   X (hold)         full power with no velocity control, to measure max speed and suggest F
 *   Right bumper     reset the lowest-RPM-since-reset reading (use it before firing a ball)
 */
@TeleOp(name = "Flywheel PIDF Test", group = "Tuning")
public class FlywheelPidfTest extends OpMode {
	private static final double[] STEP_SIZES = {1.0, 0.5, 0.1, 0.01, 0.001};
	private static final double MAX_MOTOR_COMMAND = 32767.0;

	private DcMotorEx rightMotor;
	private DcMotorEx leftMotor;

	private double p;
	private double f;
	private int stepIndex = 2;
	private boolean flywheelOn = false;
	private boolean targetIsClose = true;
	private double maxTicksPerSecSeen = 0;
	private double lowestRpmSinceReset = Double.MAX_VALUE;
	private boolean measuringMax = false;

	private boolean lastA, lastB, lastY, lastBumper;
	private boolean lastUp, lastDown, lastLeft, lastRight;

	@Override
	public void init() {
		rightMotor = hardwareMap.get(DcMotorEx.class, Settings.Hardware.LAUNCHER_RIGHT);
		leftMotor = hardwareMap.get(DcMotorEx.class, Settings.Hardware.LAUNCHER_LEFT);

		leftMotor.setDirection(DcMotor.Direction.FORWARD);
		rightMotor.setDirection(DcMotor.Direction.REVERSE);
		rightMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
		leftMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

		PIDFCoefficients current = rightMotor.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
		p = current.p;
		f = current.f;
	}

	@Override
	public void loop() {
		handleButtons();

		if (measuringMax) {
			measureMaxSpeed();
		} else {
			applyPidf();
			runFlywheel();
		}

		double rightRpm = Launcher.ticksPerSecToRPM(rightMotor.getVelocity());
		double leftRpm = Launcher.ticksPerSecToRPM(leftMotor.getVelocity());
		if (flywheelOn && !measuringMax) {
			lowestRpmSinceReset = Math.min(lowestRpmSinceReset, Math.min(rightRpm, leftRpm));
		}

		showTelemetry(rightRpm, leftRpm);
	}

	@Override
	public void stop() {
		rightMotor.setPower(0);
		leftMotor.setPower(0);
	}

	private void handleButtons() {
		if (gamepad1.a && !lastA) flywheelOn = !flywheelOn;
		if (gamepad1.y && !lastY) targetIsClose = !targetIsClose;
		if (gamepad1.b && !lastB) stepIndex = (stepIndex + 1) % STEP_SIZES.length;
		if (gamepad1.right_bumper && !lastBumper) lowestRpmSinceReset = Double.MAX_VALUE;

		double step = STEP_SIZES[stepIndex];
		if (gamepad1.dpad_up && !lastUp) p += step;
		if (gamepad1.dpad_down && !lastDown) p = Math.max(0, p - step);
		if (gamepad1.dpad_right && !lastRight) f += step;
		if (gamepad1.dpad_left && !lastLeft) f = Math.max(0, f - step);

		lastA = gamepad1.a;
		lastB = gamepad1.b;
		lastY = gamepad1.y;
		lastBumper = gamepad1.right_bumper;
		lastUp = gamepad1.dpad_up;
		lastDown = gamepad1.dpad_down;
		lastLeft = gamepad1.dpad_left;
		lastRight = gamepad1.dpad_right;
	}

	private void measureMaxSpeed() {
		if (!gamepad1.x) {
			measuringMax = false;
			setBothModes(DcMotor.RunMode.RUN_USING_ENCODER);
			rightMotor.setPower(0);
			leftMotor.setPower(0);
			return;
		}
		double fastest = Math.max(rightMotor.getVelocity(), leftMotor.getVelocity());
		maxTicksPerSecSeen = Math.max(maxTicksPerSecSeen, fastest);
	}

	private void applyPidf() {
		if (gamepad1.x) {
			measuringMax = true;
			maxTicksPerSecSeen = 0;
			flywheelOn = false;
			setBothModes(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
			rightMotor.setPower(1);
			leftMotor.setPower(1);
			return;
		}
		PIDFCoefficients coefficients = new PIDFCoefficients(p, 0, 0, f);
		rightMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, coefficients);
		leftMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, coefficients);
	}

	private void runFlywheel() {
		if (measuringMax) return;
		if (!flywheelOn) {
			rightMotor.setVelocity(0);
			leftMotor.setVelocity(0);
			return;
		}
		double targetTicksPerSec = Launcher.rpmToTicksPerSec(targetRpm());
		rightMotor.setVelocity(targetTicksPerSec);
		leftMotor.setVelocity(targetTicksPerSec);
	}

	private double targetRpm() {
		return targetIsClose ? Settings.Launcher.CLOSE_VELOCITY : Settings.Launcher.FAR_VELOCITY;
	}

	private void setBothModes(DcMotor.RunMode mode) {
		rightMotor.setMode(mode);
		leftMotor.setMode(mode);
	}

	private void showTelemetry(double rightRpm, double leftRpm) {
		double targetRpm = targetRpm();
		telemetry.addData("Flywheel", measuringMax ? "MEASURING MAX (full power)" : flywheelOn ? "ON" : "OFF");
		telemetry.addData("Target", "%s  %.0f RPM", targetIsClose ? "CLOSE" : "FAR", targetRpm);
		telemetry.addData("Right RPM", "%.0f  (error %.0f)", rightRpm, targetRpm - rightRpm);
		telemetry.addData("Left RPM", "%.0f  (error %.0f)", leftRpm, targetRpm - leftRpm);
		telemetry.addData("Lowest RPM since reset",
				lowestRpmSinceReset == Double.MAX_VALUE ? "-" : String.format("%.0f", lowestRpmSinceReset));
		telemetry.addLine("--------------------------------");
		telemetry.addData("P", "%.4f  (D-pad up/down)", p);
		telemetry.addData("F", "%.4f  (D-pad right/left)", f);
		telemetry.addData("Step", "%.4f  (B)", STEP_SIZES[stepIndex]);
		telemetry.addLine("--------------------------------");
		telemetry.addData("Max ticks/sec seen (hold X)", "%.0f", maxTicksPerSecSeen);
		if (maxTicksPerSecSeen > 0) {
			telemetry.addData("Suggested starting F", "%.4f", MAX_MOTOR_COMMAND / maxTicksPerSecSeen);
		}
		telemetry.update();
	}
}
