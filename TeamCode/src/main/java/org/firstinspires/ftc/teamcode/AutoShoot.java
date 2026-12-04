package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.configuration.Settings;
import org.firstinspires.ftc.teamcode.hardware.System;

@Autonomous(name = "Auto Shoot", group = "Auto")
public class AutoShoot extends LinearOpMode {
    // ===== TUNING =====
    private static final double LAUNCH_RPM = Settings.Launcher.CLOSE_VELOCITY;
    private static final double SPINUP_TIMEOUT = 4.0;   // max seconds to wait for flywheel speed
    private static final double FEED_SECONDS = Settings.Auto.ROLL_TIME;  // how long rollers push balls
    private static final double END_LEAD_SECONDS = 1.5;  // END runs alone this long before the other rollers start

    private System system;

    // Keeps hub data and launcher speed readings fresh while waiting
    private void waitSeconds(double seconds) {
        ElapsedTime t = new ElapsedTime();
        while (opModeIsActive() && t.seconds() < seconds) {
            refresh();
        }
    }

    private void refresh() {
        system.updateHubs();       // required: bulk caching is MANUAL
        system.launcher.update();  // updates RPM readings
        telemetry.addData("Launcher Target", Launcher_target());
        telemetry.addData("Launcher Actual", system.launcher.getRPM());
        telemetry.addData("At speed", system.launcher.isAtSpeed());
        telemetry.addData("Assist Power", system.rollers.getAssistPower());
        telemetry.update();
    }

    private double Launcher_target() {
        return org.firstinspires.ftc.teamcode.hardware.Launcher.ticksPerSecToRPM(system.launcher.targetTPS);
    }

    @Override
    public void runOpMode() {
        system = new System(hardwareMap);

        telemetry.addData("Status", "Ready");
        telemetry.addData("Installed", system.installedSummary());
        telemetry.update();

        waitForStart();

        // 1. Spin up the launcher
        system.launcher.setRPM(LAUNCH_RPM);
        system.launcher.spinUp();

        ElapsedTime timer = new ElapsedTime();
        while (opModeIsActive() && !system.launcher.isAtSpeed() && timer.seconds() < SPINUP_TIMEOUT) {
            refresh();
        }
        if (!system.launcher.isAtSpeed()) {
            telemetry.addData("WARNING", "Spin-up timed out, feeding below target speed");
            telemetry.update();
        }

        // 2. Feed the balls in
        system.rollers.endIn();
        waitSeconds(END_LEAD_SECONDS);
        system.rollers.middleIn();
        system.rollers.intakeIn();
        system.rollers.assistIn();
        waitSeconds(FEED_SECONDS);

        // 3. Stop everything
        system.rollers.middleStop();
        system.rollers.endStop();
        system.rollers.intakeStop();
        system.rollers.assistStop();
        system.launcher.spinDown();
    }
}
