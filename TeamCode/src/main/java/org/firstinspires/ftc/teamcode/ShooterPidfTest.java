package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.configuration.Settings;
import org.firstinspires.ftc.teamcode.hardware.Rollers;

/**
 * Tunes velocity control for the END wheels (finalWheels), the wheels that throw the ball.
 * Velocities are in motor-encoder ticks per second; RPM shown is at the motor shaft.
 *
 * Gamepad 1:
 *   A                 shooter on / off
 *   Left/right bumper target -/+ TARGET_STEP_TPS
 *   D-pad up/down     P +/- step
 *   D-pad right/left  F +/- step
 *   B                 cycle step size
 *   X (hold)          full power with no velocity control; measures max speed
 *   Back              set F to the suggested value from the last X measurement
 *   Y                 reset the lowest-speed-since-reset reading (press it just before a ball goes through)
 *   Right trigger     (hold) run the intake and assist like AutoShoot does; only while the shooter is on
 */
@TeleOp(name = "Shooter PIDF Test", group = "Tuning")
public class ShooterPidfTest extends OpMode {
        private static final double TICKS_PER_REVOLUTION = 28.0;
        private static final double INITIAL_TARGET_TPS = Settings.Rollers.END_IN_TICKS_PER_SECOND;
        private static final double TARGET_STEP_TPS = 50;
        private static final double DIP_TRACKING_TOLERANCE_TPS = 50;
        private static final double[] STEP_SIZES = {1.0, 0.5, 0.1, 0.01, 0.001};
        private static final double MAX_MOTOR_COMMAND = 32767.0;
        private static final double INTAKE_FEED_POWER = -1.0;
        private static final double ASSIST_FEED_POWER = 1.0;
//        private static final double INTAKE_FEED_POWER = -1.0;
//        private static final double ASSIST_FEED_POWER = 1.0;
        private static final double FEED_TRIGGER_THRESHOLD = 0.5;

        private DcMotorEx motor;
        private Rollers rollers;
        private boolean feeding = false;

        private double p;
        private double f;
        private double targetTps = INITIAL_TARGET_TPS;
        private int stepIndex = 2;
        private boolean shooterOn = false;
        private boolean measuringMax = false;
        private double maxTpsSeen = 0;
        private double lowestTpsSinceReset = Double.MAX_VALUE;
        private boolean dipTrackingArmed = false;

        private boolean lastA, lastB, lastY, lastBack, lastLeftBumper, lastRightBumper, lastStickButton;
        private boolean lastUp, lastDown, lastLeft, lastRight;

        @Override
        public void init() {
                motor = hardwareMap.get(DcMotorEx.class, Settings.Hardware.END);
                rollers = new Rollers(
                                hardwareMap.tryGet(DcMotor.class, Settings.Hardware.INTAKE),
                                null,
                                hardwareMap.tryGet(DcMotor.class, Settings.Hardware.THIRD_INTAKE_FINAL_ASSIST));
                motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

                p = Settings.Rollers.END_VELOCITY_P;
                f = Settings.Rollers.END_VELOCITY_F;
        }

        @Override
        public void loop() {
                handleButtons();

                if (measuringMax) {
                        measureMaxSpeed();
                } else {
                        startMeasurementIfRequested();
                        if (!measuringMax) {
                                applyPidf();
                                applyPidf();
                                runShooter();
                        }
                }

                feedBalls();

                double velocity = motor.getVelocity();
                trackDip(velocity);
                showTelemetry(velocity);
        }

        @Override
        public void stop() {
                motor.setPower(0);
                rollers.intakeStop();
                rollers.assistStop();
        }

        private void handleButtons() {
                if (gamepad1.a && !lastA) {
                        shooterOn = !shooterOn;
                        resetDipTracking();
                }
                if (gamepad1.b && !lastB) stepIndex = (stepIndex + 1) % STEP_SIZES.length;
                boolean resetPressed = (gamepad1.y && !lastY) || (gamepad1.left_stick_button && !lastStickButton);
                if (resetPressed) resetDipTracking();
                if (gamepad1.back && !lastBack && maxTpsSeen > 0) f = MAX_MOTOR_COMMAND / maxTpsSeen;
                if (gamepad1.left_bumper && !lastLeftBumper) {
                        targetTps = Math.max(0, targetTps - TARGET_STEP_TPS);
                        resetDipTracking();
                }
                if (gamepad1.right_bumper && !lastRightBumper) {
                        targetTps += TARGET_STEP_TPS;
                        resetDipTracking();
                }

                double step = STEP_SIZES[stepIndex];
                if (gamepad1.dpad_up && !lastUp) p += step;
                if (gamepad1.dpad_down && !lastDown) p = Math.max(0, p - step);
                if (gamepad1.dpad_right && !lastRight) f += step;
                if (gamepad1.dpad_left && !lastLeft) f = Math.max(0, f - step);

                lastA = gamepad1.a;
                lastB = gamepad1.b;
                lastY = gamepad1.y;
                lastStickButton = gamepad1.left_stick_button;
                lastBack = gamepad1.back;
                lastLeftBumper = gamepad1.left_bumper;
                lastRightBumper = gamepad1.right_bumper;
                lastUp = gamepad1.dpad_up;
                lastDown = gamepad1.dpad_down;
                lastLeft = gamepad1.dpad_left;
                lastRight = gamepad1.dpad_right;
        }

        private void feedBalls() {
                feeding = gamepad1.right_trigger > FEED_TRIGGER_THRESHOLD && shooterOn && !measuringMax;
                if (feeding) {
                        rollers.setIntakePower(INTAKE_FEED_POWER);
                        rollers.setAssistPower(ASSIST_FEED_POWER);
                } else {
                        rollers.intakeStop();
                        rollers.assistStop();
                }
        }

        private void resetDipTracking() {
                lowestTpsSinceReset = Double.MAX_VALUE;
                dipTrackingArmed = false;
        }

        /** Records the lowest speed only after the wheel has first reached the target, so spin-up isn't counted as a dip. */
        private void trackDip(double velocity) {
                if (!shooterOn || measuringMax) {
                        dipTrackingArmed = false;
                        return;
                }
                if (Math.abs(targetTps - velocity) <= DIP_TRACKING_TOLERANCE_TPS) {
                        dipTrackingArmed = true;
                }
                if (dipTrackingArmed) {
                        lowestTpsSinceReset = Math.min(lowestTpsSinceReset, velocity);
                }
        }

        private void startMeasurementIfRequested() {
                if (!gamepad1.x) return;
                measuringMax = true;
                maxTpsSeen = 0;
                shooterOn = false;
                motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                motor.setPower(1);
        }

        private void measureMaxSpeed() {
                if (!gamepad1.x) {
                        measuringMax = false;
                        motor.setPower(0);
                        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                        return;
                }
                maxTpsSeen = Math.max(maxTpsSeen, motor.getVelocity());
        }

        private void applyPidf() {
                motor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(p, 0, 0, f));
        }

        private void runShooter() {
                motor.setVelocity(shooterOn ? targetTps : 0);
        }

        private static double toRpm(double ticksPerSec) {
                return ticksPerSec / TICKS_PER_REVOLUTION * 60.0;
        }

        private void showTelemetry(double velocity) {
                telemetry.addData("Shooter", measuringMax ? "MEASURING MAX (full power)" : shooterOn ? "ON" : "OFF");
                telemetry.addData("Target", "%.0f ticks/s  (%.0f RPM)", targetTps, toRpm(targetTps));
                telemetry.addData("Actual", "%.0f ticks/s  (%.0f RPM)", velocity, toRpm(velocity));
                telemetry.addData("Error", "%.0f ticks/s", targetTps - velocity);
                telemetry.addData("Lowest since reset",
                                lowestTpsSinceReset == Double.MAX_VALUE ? "- (waiting for target speed)" : String.format("%.0f ticks/s", lowestTpsSinceReset));
                telemetry.addData("Reset buttons (Y / left stick press)", gamepad1.y + " / " + gamepad1.left_stick_button);
                telemetry.addData("Feed (hold right trigger, shooter must be ON)", feeding ? "FEEDING" : "off");
                telemetry.addLine("--------------------------------");
                telemetry.addData("P", "%.4f  (D-pad up/down)", p);
                telemetry.addData("F", "%.4f  (D-pad right/left)", f);
                telemetry.addData("Step", "%.4f  (B)", STEP_SIZES[stepIndex]);
                telemetry.addLine("--------------------------------");
                telemetry.addData("Max seen (hold X)", "%.0f ticks/s  (%.0f RPM)", maxTpsSeen, toRpm(maxTpsSeen));
                if (maxTpsSeen > 0) {
                        telemetry.addData("Suggested F (Back to apply)", "%.4f", MAX_MOTOR_COMMAND / maxTpsSeen);
                }
                telemetry.update();
        }
}
