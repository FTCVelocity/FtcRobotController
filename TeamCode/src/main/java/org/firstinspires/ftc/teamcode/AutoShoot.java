package org.firstinspires.ftc.teamcode;

import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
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
    private static final double INTAKE_FEED_POWER = -1.0;
    private static final double ASSIST_FEED_POWER = 1.0;
    private static final double END_LEAD_SECONDS = 4.0;  // runs alone this long before the other rollers start

    private static final double START_FORWARD_INCHES = 1.2;  // og: 4 , move forward this far before shooting
    private static final double START_TIMEOUT_SECONDS = 1.0; // og : 3

    private static final double PARK_FORWARD_INCHES = 12.0; //og: 12.0
    private static final double PARK_LEFT_INCHES = 5.0; //og:5.0
    private static final double PARK_TIMEOUT_SECONDS = 5.0;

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

        Pose startPose = new Pose(0, 0, 0);
        // Same direction as the park move: forward is negative X on your robot
        Pose shootPose = new Pose(-START_FORWARD_INCHES, 0, startPose.getHeading());
        Pose parkPose = new Pose(-PARK_FORWARD_INCHES, PARK_LEFT_INCHES, startPose.getHeading());

        system.follower.setStartingPose(startPose);

        telemetry.addData("Status", "Ready");
        telemetry.addData("Installed", system.installedSummary());
        telemetry.update();

        waitForStart();

        // 1. Start the flywheel, then drive forward while it spins up
        system.launcher.setRPM(LAUNCH_RPM);
        system.launcher.spinUp();

        driveTo(startPose, shootPose, START_TIMEOUT_SECONDS, "Moving to shoot spot");

        // Wait for the flywheel if it still isn't at speed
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
        system.rollers.setIntakePower(INTAKE_FEED_POWER);
        system.rollers.setAssistPower(ASSIST_FEED_POWER);

        waitSeconds(FEED_SECONDS);

        // 3. Stop everything
        system.rollers.middleStop();
        system.rollers.endStop();
        system.rollers.intakeStop();
        system.rollers.assistStop();
        system.launcher.spinDown();

        // 4. Park (starts from the shoot spot, same final park position as before)
        driveTo(shootPose, parkPose, PARK_TIMEOUT_SECONDS, "Parking");
    }

    private void driveTo(Pose from, Pose to, double timeoutSeconds, String label) {
        PathChain path = system.follower.pathBuilder()
                .addPath(new BezierLine(from, to))
                .setConstantHeadingInterpolation(from.getHeading())
                .build();
        system.follower.followPath(path, true);

        ElapsedTime timer = new ElapsedTime();
        while (opModeIsActive() && system.follower.isBusy() && timer.seconds() < timeoutSeconds) {
            system.update();   // updates follower and launcher readings
            telemetry.addData("Status", label);
            telemetry.addData("Pose", system.follower.getPose());
            telemetry.addData("Launcher Actual", system.launcher.getRPM());
            telemetry.update();
        }
    }
}