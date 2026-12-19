package org.firstinspires.ftc.teamcode;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.configuration.Settings;
import org.firstinspires.ftc.teamcode.hardware.System;

@com.qualcomm.robotcore.eventloop.opmode.TeleOp(name = "TeleOp Shoot Assist", group = "OpMode")
public class TeleOpShootAssist extends LinearOpMode {
	private static final double STICK_CANCEL_DEADBAND = 0.1;
	private static final double ALREADY_AT_SHOOT_POSE_INCHES = 0.5;
	private static final double MAX_DISTANCE_TO_SHOOT_POSE_INCHES = 24.0;

	private static final Pose FIRST_SHOOT_POSE = AutoShoot.SHOOT_POSE;
	private static final Pose SECOND_SHOOT_POSE = new Pose(123.922, 22.150, 3.772);  // used once the hive has tipped

	private final ElapsedTime runtime = new ElapsedTime();
	private System system;
	private Pose shootTarget = null;
	private boolean drivingToShootPose = false;
	private boolean holdingShootPose = false;
	private boolean lastB = false;
	private boolean lastY = false;
	private boolean hiveTipped = false;
	private String message = "";

	private void cancelShootPose() {
		drivingToShootPose = false;
		holdingShootPose = false;
	}

	private void goToShootPose() {
		cancelShootPose();

		Pose target = hiveTipped ? SECOND_SHOOT_POSE : FIRST_SHOOT_POSE;
		Pose current = system.follower.pose();
		double distance = Math.hypot(target.x() - current.x(), target.y() - current.y());
		if (distance > MAX_DISTANCE_TO_SHOOT_POSE_INCHES) {
			message = String.format("Too far from the shoot pose (%.0f in), drive closer", distance);
			return;
		}

		shootTarget = target;
		message = "";

		if (distance < ALREADY_AT_SHOOT_POSE_INCHES) {
			system.follower.hold(target);
			holdingShootPose = true;
			return;
		}

		system.follower.follow(line(current, target).linear(current, target));
		drivingToShootPose = true;
	}

	@Override
	public void runOpMode() {
		system = new System(hardwareMap);
		system.follower.setPose(AutoShoot.PARK_POSE);
		system.follower.update();

		while (!isStarted() && !isStopRequested()) {
			system.update();
			telemetry.addData("Status", "Initialized");
			telemetry.addData("Installed", system.installedSummary());
			telemetry.addData("Pose", system.follower.pose());
			telemetry.update();
		}

		waitForStart();
		runtime.reset();

		// Run until the end of the match (driver presses STOP)
		while (opModeIsActive()) {
			system.update();

			boolean sticksMoved = Math.abs(gamepad1.left_stick_y) > STICK_CANCEL_DEADBAND
					|| Math.abs(gamepad1.left_stick_x) > STICK_CANCEL_DEADBAND
					|| Math.abs(gamepad1.right_stick_x) > STICK_CANCEL_DEADBAND;

			if (gamepad1.b && !lastB) {
				goToShootPose();
			}
			lastB = gamepad1.b;

			if (gamepad1.y && !lastY) {
				hiveTipped = !hiveTipped;
				message = "";
			}
			lastY = gamepad1.y;

			if (sticksMoved) {
				cancelShootPose();
			}

			if (drivingToShootPose && !system.follower.isBusy()) {
				system.follower.hold(shootTarget);
				drivingToShootPose = false;
				holdingShootPose = true;
			}

			if (!drivingToShootPose && !holdingShootPose) {
				system.follower.manual(
						-gamepad1.left_stick_y,
						gamepad1.left_stick_x,
						-gamepad1.right_stick_x
				);
			}

			// Intake control — use right trigger for intake in, left trigger for reverse
			system.rollers.setIntakePower(gamepad2.right_trigger - gamepad2.left_trigger);

			// Turret: gamepad 2 right stick left/right
			double turretInput = Math.abs(gamepad2.right_stick_x) < 0.05 ? 0 : gamepad2.right_stick_x;
			system.turret.setPower(turretInput);

			if (gamepad1.dpad_up) {
				system.rollers.endIn();
			} else if (gamepad1.dpad_down) {
				system.rollers.endOut();
			} else if (gamepad1.dpad_left || gamepad1.dpad_right) {
				system.rollers.endStop();
			}

			double assistInput = 0;

			if (gamepad2.right_bumper) {
				assistInput = 1;
			} else if (gamepad2.left_bumper) {
				assistInput = -1;
			}

			system.rollers.setAssistPower(
					Settings.Controls.ASSIST_INVERT ? -assistInput : assistInput
			);

			telemetry.addData("Shoot spot (Y toggles)", hiveTipped ? "SECOND (after hive tip)" : "FIRST");
			telemetry.addData("Pose", system.follower.pose());
			telemetry.addData("Shoot pose (B)", drivingToShootPose ? "DRIVING" : holdingShootPose ? "HOLDING" : "manual");
			if (!message.isEmpty()) {
				telemetry.addData("Note", message);
			}

			if (system.rollers.hasIntake()) {
				telemetry.addData("Intake Power", system.rollers.intake.getPower());
			} else {
				telemetry.addData("Intake Power", "NOT FOUND");
			}
			if (system.rollers.hasEnd()) {
				telemetry.addData("End speed (ticks/s)", "%.0f  (target %.0f)",
						system.rollers.getEndVelocity(), Settings.Rollers.END_IN_TICKS_PER_SECOND);
			}
			if (system.rollers.hasAssist()) {
				telemetry.addData("Assist Power", system.rollers.getAssistPower());
			} else {
				telemetry.addData("Assist", "NOT FOUND");
			}
			if (system.turret.isInstalled()) {
				telemetry.addData("Turret Position", system.turret.getPosition());
			} else {
				telemetry.addData("Turret", "NOT FOUND");
			}
			telemetry.addData("Status", "Run Time: " + runtime);
			telemetry.update();
		}
	}
}
