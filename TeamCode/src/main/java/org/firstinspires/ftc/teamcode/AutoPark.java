package org.firstinspires.ftc.teamcode;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "Auto Park", group = "Auto")
public class ParkAuto extends LinearOpMode {
    // ===== TUNING =====
    private static final double DISTANCE_INCHES = 18.0;
    private static final double TIMEOUT_SECONDS = 5.0;

    @Override
    public void runOpMode() {
        Follower follower = Constants.create(hardwareMap);

        Pose startPose = new Pose(0, 0, 0);
        Pose parkPose = new Pose(DISTANCE_INCHES, 0, startPose.heading());
        follower.setPose(startPose);

        telemetry.addData("Status", "Park Auto Ready");
        telemetry.addData("Distance (in)", DISTANCE_INCHES);
        telemetry.update();

        waitForStart();
        if (isStopRequested()) {
            return;
        }

        Path path = line(startPose, parkPose).constant(startPose);
        follower.follow(path);

        ElapsedTime timer = new ElapsedTime();
        while (opModeIsActive() && follower.isBusy() && timer.seconds() < TIMEOUT_SECONDS) {
            follower.update();
            telemetry.addData("Status", "Parking");
            telemetry.addData("Pose", follower.pose());
            telemetry.addData("Distance to target (in)", "%.1f", follower.distanceToEndpoint());
            telemetry.update();
        }

        while (opModeIsActive()) {
            follower.update();
            telemetry.addData("Status", "PARKED");
            telemetry.addData("Pose", follower.pose());
            telemetry.update();
        }
    }
}
