package org.firstinspires.ftc.teamcode;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.configuration.Settings;
import org.firstinspires.ftc.teamcode.hardware.System;

@Autonomous(name = "Auto Shoot", group = "Auto")
public class AutoShoot extends LinearOpMode {
    // ===== TUNING =====

Crunched for 54s · done 9:16 PM

❯ ok for blue side, start is 2.1286, -0.3023, 6.2746 and end pose is 87.123, 43.1517, 6.2197

These numbers look much more sensible. I'll check the route geometry before I write them in.

  Ran 1 shell command

⏺ Update(AutoShoot.java)
Added 2 lines, removed 2 lines
    private static final double START_FORWARD_INCHES = 1.2;  // og: 4 , move forward t
his far before shooting
    private static final double START_TIMEOUT_SECONDS = 1.0; // og : 3

    private static final Pose START_POSE = new Pose(-13.752, -17.435, 5.218);
    private static final Pose PARK_POSE = new Pose(-83.651, 50.907, 2.815);
    private static final Pose START_POSE = new Pose(2.1286, -0.3023, 6.2746);
    private static final Pose PARK_POSE = new Pose(87.123, 43.1517, 6.2197);
    private static final double PARK_TIMEOUT_SECONDS = 8.0;

    private System system;

  Wrote 1 memory

❯ also, add telemetry

I'll add the telemetry now. It shows the planned route before you press start, a live pose so you can check the placement, and the distance left while driving.

⏺ Update(AutoShoot.java)
Added 15 lines, removed 3 lines

        system.follower.setPose(startPose);

        telemetry.addData("Status", "Ready");
        telemetry.addData("Installed", system.installedSummary());
        telemetry.update();
        double parkDistance = Math.hypot(parkPose.x() - shootPose.x(), parkPose.y() -
shootPose.y());
        double parkDirection = Math.atan2(parkPose.y() - shootPose.y(), parkPose.x() -
 shootPose.x());
        double parkAngleFromStartHeading = degreesBetween(parkDirection, startPose.hea
ding());

        while (!isStarted() && !isStopRequested()) {
            system.update();
            telemetry.addData("Status", "Ready");
            telemetry.addData("Installed", system.installedSummary());
            telemetry.addData("Start pose", formatPose(startPose));
            telemetry.addData("Current pose", formatPose(system.follower.pose()));
            telemetry.addData("Park pose", formatPose(parkPose));
            telemetry.addData("Park distance (in)", "%.1f", parkDistance);
            telemetry.addData("Park direction vs robot front (deg, 0 = ahead, + = left
)", "%.1f", parkAngleFromStartHeading);
            telemetry.update();
        }

        waitForStart();
        telemetry.addData("Launcher Actual", system.launcher.getRPM());
        telemetry.addData("At speed", system.launcher.isAtSpeed());
        telemetry.addData("Assist Power", system.rollers.getAssistPower());
        telemetry.addData("End Wheels Power", system.rollers.getEndPower());
        telemetry.addData("Pose", formatPose(system.follower.pose()));
        telemetry.update();
    }

    private static String formatPose(Pose pose) {
        return String.format("x %.2f  y %.2f  heading %.3f rad (%.1f deg)",
                pose.x(), pose.y(), pose.heading(), Math.toDegrees(pose.heading()));
    }

    private static double degreesBetween(double directionRadians, double headingRadian
s) {
        double difference = directionRadians - headingRadians;
        return Math.toDegrees(Math.atan2(Math.sin(difference), Math.cos(difference)));
    }

    private double Launcher_target() {
        return org.firstinspires.ftc.teamcode.hardware.Launcher.ticksPerSecToRPM(syste
m.launcher.targetTPS);
    }

⏺ Update(AutoShoot.java)
Added 4 lines, removed 2 lines
        while (opModeIsActive() && system.follower.isBusy() && timer.seconds() < time
outSeconds) {
outSeconds) {
            system.update();   // updates follower and launcher readings
            telemetry.addData("Status", label);
            telemetry.addData("Pose", system.follower.pose());
            telemetry.addData("Launcher Actual", system.launcher.getRPM());
            telemetry.addData("Pose", formatPose(system.follower.pose()));
            telemetry.addData("Target pose", formatPose(to));
            telemetry.addData("Distance to target (in)", "%.1f", system.follower.dist
anceToEndpoint());
            telemetry.addData("Time in move (s)", "%.1f / %.1f", timer.seconds(), tim
eoutSeconds);
            telemetry.update();
        }
    }

❯ give me the entire file pls

  Read 1 file

Here is the whole AutoShoot.java as it is on disk now. I haven't compiled it.

package org.firstinspires.ftc.teamcode;

import static com.pedropathing.api.Paths.line;

ort com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.configuration.Settings;
import org.firstinspires.ftc.teamcode.hardware.System;

@Autonomous(name = "Auto Shoot", group = "Auto")
public class AutoShoot extends LinearOpMode {
    // ===== TUNING =====
    private static final double LAUNCH_RPM = Settings.Launcher.CLOSE_VELOCITY;
    private static final double SPINUP_TIMEOUT = 4.0;   // max seconds to wait for flywheel speed
 private static final double END_LEAD_SECONDS = 4.0;  // runs alone this long before the other rollers start

    private static final double START_FORWARD_INCHES = 1.2;  // og: 4 , move forward this far before shooting
    private static final double START_TIMEOUT_SECONDS = 1.0; // og : 3

    private static final Pose START_POSE = new Pose(2.1286, -0.3023, 6.2746);
    private static final Pose PARK_POSE = new Pose(87.123, 43.1517, 6.2197);
    private static final double PARK_TIMEOUT_SECONDS = 8.0;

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
        telemetry.addData("Launcher Target", Launcher_target());
        telemetry.addData("Launcher Actual", system.launcher.getRPM());
        telemetry.addData("At speed", system.launcher.isAtSpeed());
        telemetry.addData("Assist Power", system.rollers.getAssistPower());
        telemetry.addData("End Wheels Power", system.rollers.getEndPower());
     return String.format("x %.2f  y %.2f  heading %.3f rad (%.1f deg)",
                pose.x(), pose.y(), pose.heading(), Math.toDegrees(pose.heading()));
    }

    private static double degreesBetween(double directionRadians, double headingRadians) {
        double difference = directionRadians - headingRadians;
        return Math.toDegrees(Math.atan2(Math.sin(difference), Math.cos(difference)));
    }

    private double Launcher_target() {
        return org.firstinspires.ftc.teamcode.hardware.Launcher.ticksPerSecToRPM(system.launcher.targetTPS);
    }

    @Override
    public void runOpMode() {
        system = new System(hardwareMap);

        Pose startPose = START_POSE;
        Pose shootPose = new Pose(
                startPose.x() + START_FORWARD_INCHES * Math.cos(startPose.heading()),
                startPose.y() + START_FORWARD_INCHES * Math.sin(startPose.heading()),
                startPose.heading());
        Pose parkPose = PARK_POSE;

        system.follower.setPose(startPose);

        double parkDistance = Math.hypot(parkPose.x() - shootPose.x(), parkPose.y() - shootPose.y());
        double parkDirection = Math.atan2(parkPose.y() - shootPose.y(), parkPose.x() - shootPose.x());
        double parkAngleFromStartHeading = degreesBetween(parkDirection, startPose.heading());

        while (!isStarted() && !isStopRequested()) {
            system.update();
            telemetry.addData("Status", "Ready");
            telemetry.addData("Installed", system.installedSummary());
            telemetry.addData("Start pose", formatPose(startPose));
            telemetry.addData("Current pose", formatPose(system.follower.pose()));
            telemetry.addData("Park pose", formatPose(parkPose));
            telemetry.addData("Park distance (in)", "%.1f", parkDistance);
            telemetry.addData("Park direction vs robot front (deg, 0 = ahead, + = left)", "%.1f", parkAngleFromStartHeading);
            telemetry.update();
        }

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

        // 4. Park
        driveTo(shootPose, parkPose, PARK_TIMEOUT_SECONDS, "Parking");
    }

    private void driveTo(Pose from, Pose to, double timeoutSeconds, String label) {
        Path path = line(from, to).linear(from, to);
        system.follower.follow(path);

        ElapsedTime timer = new ElapsedTime();
        while (opModeIsActive() && system.follower.isBusy() && timer.seconds() < timeoutSeconds) {
            system.update();   // updates follower and launcher readings
            telemetry.addData("Status", label);
            telemetry.addData("Pose", formatPose(system.follower.pose()));
            telemetry.addData("Target pose", formatPose(to));
            telemetry.addData("Distance to target (in)", "%.1f", system.follower.distanceToEndpoint());
            telemetry.addData("Time in move (s)", "%.1f / %.1f", timer.seconds(), timeoutSeconds);
            telemetry.update();
        }
    }
}
