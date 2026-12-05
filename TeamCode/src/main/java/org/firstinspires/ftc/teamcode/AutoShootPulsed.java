package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.configuration.Settings;
import org.firstinspires.ftc.teamcode.hardware.Launcher;
import org.firstinspires.ftc.teamcode.hardware.System;

@Autonomous(name = "Auto Shoot Pulsed", group = "Auto")
public class AutoShootPulsed extends LinearOpMode {
	// ===== TUNING =====
	private static final double LAUNCH_RPM = Settings.Launcher.CLOSE_VELOCITY;
	private static final int PRELOADED_BALLS = 4;
	private static final double SPINUP_TIMEOUT_SECONDS = 4.0;
	private static final double FIRST_END_LEAD_SECONDS = 1.5;
	private static final double LATER_END_LEAD_SECONDS = 0.3;
	private static final double FEED_PULSE_SECONDS = 0.5;
	private static final double MIN_RECOVERY_SECONDS = 0.4;
	private static final double RECOVERY_TIMEOUT_SECONDS = 1.5;

	private System system;
	private int ballsFired;

	@Override
	public void runOpMode() {
		system = new System(hardwareMap);

		telemetry.addData("Status", "Ready");
		telemetry.addData("Installed", system.installedSummary());
		telemetry.update();

		waitForStart();

		system.launcher.setRPM(LAUNCH_RPM);
		system.launcher.spinUp();
		waitUntilAtSpeed(SPINUP_TIMEOUT_SECONDS);

		for (ballsFired = 0; ballsFired < PRELOADED_BALLS && opModeIsActive(); ballsFired++) {
			fireOneBall();
			if (ballsFired < PRELOADED_BALLS - 1) {
				waitForFlywheelRecovery();
			}
		}

		stopAllRollers();
		system.launcher.spinDown();
	}

	private void fireOneBall() {
		system.rollers.endIn();
		waitSeconds(ballsFired == 0 ? FIRST_END_LEAD_SECONDS : LATER_END_LEAD_SECONDS);

		system.rollers.middleIn();
		system.rollers.intakeIn();
		system.rollers.assistIn();
		waitSeconds(FEED_PULSE_SECONDS);

		stopAllRollers();
	}

	private void waitForFlywheelRecovery() {
		waitSeconds(MIN_RECOVERY_SECONDS);
		waitUntilAtSpeed(RECOVERY_TIMEOUT_SECONDS - MIN_RECOVERY_SECONDS);
	}

	private void waitUntilAtSpeed(double timeoutSeconds) {
		ElapsedTime timer = new ElapsedTime();
		while (opModeIsActive() && !system.launcher.isAtSpeed() && timer.seconds() < timeoutSeconds) {
			refresh();
		}
	}

	private void waitSeconds(double seconds) {
		ElapsedTime timer = new ElapsedTime();
		while (opModeIsActive() && timer.seconds() < seconds) {
			refresh();
		}
	}

	private void refresh() {
		system.updateHubs();
		system.launcher.update();
		telemetry.addData("Balls fired", ballsFired);
		telemetry.addData("Launcher Target", Launcher.ticksPerSecToRPM(system.launcher.targetTPS));
		telemetry.addData("Launcher Actual", system.launcher.getRPM());
		telemetry.addData("At speed", system.launcher.isAtSpeed());
		telemetry.update();
	}

	private void stopAllRollers() {
		system.rollers.intakeStop();
		system.rollers.middleStop();
		system.rollers.endStop();
		system.rollers.assistStop();
	}
}
