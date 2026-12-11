package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.configuration.Settings;
import org.firstinspires.ftc.teamcode.hardware.Launcher;
import org.firstinspires.ftc.teamcode.hardware.System;

@com.qualcomm.robotcore.eventloop.opmode.TeleOp(name = "TeleOp", group = "OpMode")
public class TeleOp extends LinearOpMode {
	private final ElapsedTime runtime = new ElapsedTime();
	private System system;

	@Override
	public void runOpMode() {
		system = new System(hardwareMap);

		telemetry.addData("Status", "Initialized");
		telemetry.addData("Installed", system.installedSummary());
		telemetry.update();

		waitForStart();
		runtime.reset();

		// Run until the end of the match (driver presses STOP)
		while (opModeIsActive()) {
			system.update();

			system.follower.manual(
					-gamepad1.left_stick_y,
					gamepad1.left_stick_x,
					-gamepad1.right_stick_x
			);

			// Intake control — use right trigger for intake in, left trigger for reverse
			system.rollers.setIntakePower(gamepad2.right_trigger - gamepad2.left_trigger);

			// Turret: gamepad 2 right stick left/right
			double turretInput = Math.abs(gamepad2.right_stick_x) < 0.05 ? 0 : gamepad2.right_stick_x;
			system.turret.setPower(turretInput);


			if (gamepad2.a) {
				system.launcher.setRPM(Settings.Launcher.CLOSE_VELOCITY);
			} else if (gamepad2.b) {
				system.launcher.setRPM(-Settings.Launcher.CLOSE_VELOCITY);
			}

			if (gamepad2.x || gamepad2.y) {
				system.launcher.setRPM(Settings.Launcher.FAR_VELOCITY);
			}

			if (gamepad2.a || gamepad2.b || gamepad2.x || gamepad2.y) {
				system.launcher.spinUp();
			} else {
				system.launcher.spinDown();
			}

			
			if (gamepad2.dpad_up) {
				system.rollers.middleIn();    // Forward
			} else if (gamepad2.dpad_down) {
				system.rollers.middleOut();   // Reverse
			} else if (gamepad2.dpad_left || gamepad2.dpad_right) {
				system.rollers.middleStop();  // Stop
			}

			if (gamepad1.dpad_up) {
				system.rollers.endIn();
			} else if (gamepad1.dpad_down) {
				system.rollers.endOut();
			} else if (gamepad1.dpad_left || gamepad1.dpad_right) {
				system.rollers.endStop();
			}

			Gamepad assistPad = gamepad2;
			double assistInput = 0;

			if (gamepad2.right_bumper) {
				assistInput = 1;
			} else if (gamepad2.left_bumper) {
				assistInput = -1;
			}

			system.rollers.setAssistPower(
					Settings.Controls.ASSIST_INVERT ? -assistInput : assistInput
			);

			// Telemetry diagnostics
			telemetry.addData("Pose", system.follower.pose());

			telemetry.addData("G1 A / G2 A", gamepad1.a + " / " + gamepad2.a);
			telemetry.addData("G1 user / G2 user", gamepad1.getGamepadId() + " / " + gamepad2.getGamepadId());

			if (system.rollers.hasIntake()) {
				telemetry.addData("Intake Power", system.rollers.intake.getPower());
			} else {
				telemetry.addData("Intake Power", "NOT FOUND");
			}

			if (system.rollers.hasMiddle()) {
				telemetry.addData("Middle Wheels Power", system.rollers.getMiddlePower());
			}
			if (system.rollers.hasEnd()) {
				telemetry.addData("End Wheels Power", system.rollers.getEndPower());
			}
			if (system.rollers.hasAssist()) {
				telemetry.addData("Assist Power", system.rollers.getAssistPower());
			} else {
				telemetry.addData("Assist", "NOT FOUND");
			}
			if (system.launcher.isInstalled()) {
				telemetry.addData("Outtake Target", Launcher.ticksPerSecToRPM(system.launcher.targetTPS));
				telemetry.addData("Outtake Actual", system.launcher.getRPM());
			}
			if (system.turret.isInstalled()) {
				telemetry.addData("Turret Position", system.turret.getPosition());
			} else {
				telemetry.addData("Turret", "NOT FOUND");
			}
			telemetry.addData("Installed", system.installedSummary());
			telemetry.addData("Status", "Run Time: " + runtime);
			telemetry.update();
		}
	}
}
