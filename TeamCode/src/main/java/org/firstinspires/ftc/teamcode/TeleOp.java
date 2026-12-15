package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.configuration.Settings;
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

			telemetry.addData("Pose", system.follower.pose());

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
