package org.firstinspires.ftc.teamcode.hardware;

import static org.firstinspires.ftc.teamcode.configuration.Settings.Rollers.ASSIST_SPEED;
import static org.firstinspires.ftc.teamcode.configuration.Settings.Rollers.ASSIST_STOP;
import static org.firstinspires.ftc.teamcode.configuration.Settings.Rollers.END_IN_TICKS_PER_SECOND;
import static org.firstinspires.ftc.teamcode.configuration.Settings.Rollers.END_OUT;
import static org.firstinspires.ftc.teamcode.configuration.Settings.Rollers.END_SPEED_TOLERANCE_TPS;
import static org.firstinspires.ftc.teamcode.configuration.Settings.Rollers.END_STOP;
import static org.firstinspires.ftc.teamcode.configuration.Settings.Rollers.END_VELOCITY_F;
import static org.firstinspires.ftc.teamcode.configuration.Settings.Rollers.END_VELOCITY_P;
import static org.firstinspires.ftc.teamcode.configuration.Settings.Rollers.INTAKE_SPEED;
import static org.firstinspires.ftc.teamcode.configuration.Settings.Rollers.INTAKE_STOP;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

/**
 * The three ball-handling motors: intake (drives the first and second stage), assist (final
 * feed stage) and end (the wheels that throw the ball, run under velocity control).
 *
 * A motor missing from the robot configuration is passed in as null, and its methods do nothing.
 */
public class Rollers {

	public final DcMotor intake;
	public final DcMotorEx end;
	public final DcMotor assist;

	public Rollers(DcMotor intake, DcMotorEx end, DcMotor assist) {
		this.intake = intake;
		this.end = end;
		this.assist = assist;

		if (intake != null) {
			intake.setDirection(DcMotorSimple.Direction.REVERSE);
			intake.setPower(INTAKE_STOP);
		}

		if (end != null) {
			end.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
			end.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
			end.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
					new PIDFCoefficients(END_VELOCITY_P, 0, 0, END_VELOCITY_F));
			end.setPower(END_STOP);
		}

		if (assist != null) {
			assist.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
			assist.setPower(ASSIST_STOP);
		}
	}

	public boolean hasIntake() {
		return intake != null;
	}

	public boolean hasEnd() {
		return end != null;
	}

	public boolean hasAssist() {
		return assist != null;
	}

	// ---------- Intake ----------

	/**
	 * @param power positive = TeleOp's intake-in direction, negative = reverse, 0 = stop. Scaled by INTAKE_SPEED.
	 */
	public void setIntakePower(double power) {
		if (intake != null) {
			intake.setPower(INTAKE_SPEED * power);
		}
	}

	public void intakeStop() {
		setIntakePower(0);
	}

	// ---------- End ----------

	public void endIn() {
		if (end != null) {
			end.setVelocity(END_IN_TICKS_PER_SECOND);
		}
	}

	public void endStop() {
		if (end != null) {
			end.setPower(END_STOP);
		}
	}

	public void endOut() {
		if (end != null) {
			end.setPower(END_OUT);
		}
	}

	public double getEndVelocity() {
		return end != null ? end.getVelocity() : 0;
	}

	public boolean isEndAtSpeed() {
		return end == null || Math.abs(END_IN_TICKS_PER_SECOND - end.getVelocity()) <= END_SPEED_TOLERANCE_TPS;
	}

	// ---------- Assist ----------

	/**
	 * @param power 1 = full in, -1 = full out, 0 = stop. Scaled by ASSIST_SPEED.
	 */
	public void setAssistPower(double power) {
		if (assist != null) {
			assist.setPower(ASSIST_SPEED * power);
		}
	}

	public void assistStop() {
		setAssistPower(0);
	}

	public double getAssistPower() {
		return assist != null ? assist.getPower() : 0;
	}
}
