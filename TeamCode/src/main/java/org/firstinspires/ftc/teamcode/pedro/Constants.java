package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("frontright");
        c.frontRightName.set("frontleft");
        c.backLeftName.set("backright");
        c.backRightName.set("backleft");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.manualBrakeMode.set(true);
    });

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(0.09547097476448602);
        c.yPodOffset.set(-3.0299906092365894);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.3040270135117194);
                Controller secondaryTranslationalForward = Controller.proportional(0.11232985774116201);
                Controller primaryTranslationalLateral = Controller.proportional(0.42677945550041);
                Controller secondaryTranslationalLateral = Controller.proportional(0.15768360505032453);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.013799243522658192));
                c.brake.set(Controller.proportionalFeedforward(0.011729356994259463));

                c.headingFeedback.set(Controller.proportional(3.8908026750471527));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.05223823089588346, 0.0035733890845310212));

                c.linearBrakeCoefficients.set(Matrix.diag(0.12291643947792098, 0.12916328556993198));
                c.quadraticBrakeCoefficients.set(Matrix.diag(6.657879143674226E-4, 6.231540921555097E-4));

                c.maxAchievableForwardVelocity.set(71.63169680933358);
                c.maxAchievableStrafeVelocity.set(58.2734997706342);
                c.naturalForwardDeceleration.set(33.53357395699224);
                c.naturalStrafeDeceleration.set(63.600487683669336);
            }
    );

    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}