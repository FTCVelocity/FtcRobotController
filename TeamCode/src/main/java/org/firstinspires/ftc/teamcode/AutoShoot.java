package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.configuration.Settings;
import org.firstinspires.ftc.teamcode.hardware.Launcher;
import org.firstinspires.ftc.teamcode.hardware.System;

@Autonomous(name = "Auto Shoot", group = "Auto")
public class AutoShoot extends LinearOpMode {
    // ===== TUNING =====
    // true  = same direction as TeleOp A / X / Y (positive RPM)
    // false = same direction as TeleOp B (negative RPM)
    private static final boolean LAUNCHER_POSITIVE = false;

    private static final double LAUNCH_RPM_MAGNITUDE = -Settings.Launcher.CLOSE_VELOCITY;
    private static final double LAUNCH_RPM = LAUNCHER_POSITIVE ? LAUNCH_RPM_MAGNITUDE : -LAUNCH_RPM_MAGNITUDE;

    private static final double MIN_FLYWHEEL_ONLY = 3.0;  // flywheel runs alone at least this long
    private static final double MAX_WAIT = 6.0;           // feed by this time even if not at speed
    private static final double TOTAL_SECONDS = 30.0;

    // Intake and assist run the same direction. Flip the sign to reverse.
    private static final double INTAKE_POWER = -1.0;      // scaled by INTAKE_SPEED
    private static final double ASSIST_POWER = -1.0;      // scaled by ASSIST_SPEED

    private System system;

    @Override
    public void runOpMode() {
        system = new System(hardwareMap);

        // Nothing but the flywheel may move at the start
        system.rollers.intakeStop();
        system.rollers.middleStop();
        system.rollers.endStop();
        system.rollers.assistStop();

        telemetry.addData("Version", "v7 launcher direction switch");
        telemetry.addData("Installed", system.installedSummary());
        telemetry.addData("Launcher target RPM", LAUNCH_RPM);
        telemetry.update();

        waitForStart();

        ElapsedTime timer = new ElapsedTime();

        // Flywheel starts immediately
        system.launcher.setRPM(LAUNCH_RPM);
        system.launcher.spinUp();

        boolean feeding = false;

        while (opModeIsActive() && timer.seconds() < TOTAL_SECONDS) {
            system.updateHubs();
            system.launcher.update();

            double t = timer.seconds();
            if (!feeding && t >= MIN_FLYWHEEL_ONLY
                    && (system.launcher.isAtSpeed() || t >= MAX_WAIT)) {
                feeding = true;
            }

            if (feeding) {
                system.rollers.setIntakePower(INTAKE_POWER);
                system.rollers.setAssistPower(ASSIST_POWER);
                system.rollers.middleOut();
                system.rollers.endOut();
            }

            telemetry.addData("Time", "%.1f / %.0f s", t, TOTAL_SECONDS);
            telemetry.addData("Feeding", feeding);
            telemetry.addData("Launcher Target", Launcher.ticksPerSecToRPM(system.launcher.targetTPS));
            telemetry.addData("Launcher Actual", system.launcher.getRPM());
            telemetry.addData("Intake Power", system.rollers.hasIntake() ? system.rollers.intake.getPower() : "NOT FOUND");
            telemetry.addData("Assist Power", system.rollers.hasAssist() ? system.rollers.getAssistPower() : "NOT FOUND");
            telemetry.update();
        }

        system.rollers.intakeStop();
        system.rollers.middleStop();
        system.rollers.endStop();
        system.rollers.assistStop();
        system.launcher.spinDown();
    }
}