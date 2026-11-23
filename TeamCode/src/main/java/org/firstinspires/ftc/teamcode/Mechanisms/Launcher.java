package org.firstinspires.ftc.teamcode.Mechanisms;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.FLOAT;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

// Launcher mechanism: one motor driving the flywheel (closed-loop velocity control via
// DcMotorEx). Target velocity is live-adjustable via Y (faster) / X (slower).

public class Launcher {

    private static final String MOTOR_NAME = "launcher";

    // Starting target — nudged up/down at runtime by VELOCITY_STEP per button press.
    // NOTE: plug in whatever P/I/D/F/target you're currently actually using — these
    // are placeholders from our last conversation, not a confirmed final tune.
    public static final double DEFAULT_TARGET_VELOCITY = 1380;
    public static final double VELOCITY_STEP = 28; // one motor revolution per press

    // How far below the current target still counts as "ready to fire."
    public static final double READY_TOLERANCE = 20;

    public static final double MAX_VELOCITY = 1500; // hard safety ceiling — confirm this is still right
    public static final double REVERSE_VELOCITY = -400;

    public static final double P = 1.3;
    public static final double I = 0;
    public static final double D = 0;
    public static final double F = 9.8;

    private DcMotorEx flywheel;
    private double targetVelocity = DEFAULT_TARGET_VELOCITY;

    /** Call once from the OpMode's init(). */
    public void init(HardwareMap hwMap) {
        flywheel = hwMap.get(DcMotorEx.class, MOTOR_NAME);

        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        PIDFCoefficients pidf = new PIDFCoefficients(P, I, D, F);
        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidf);

        flywheel.setZeroPowerBehavior(FLOAT);
    }

    public boolean update(boolean shoot) {
        if (shoot) {
            spinUp();
        } else {
            stop();
        }
        return shoot && isReady();
    }

    public void spinUp() {
        setVelocity(targetVelocity);
    }

    /** Briefly spins the flywheel backward to slow it down faster than coasting would. */
    public void reverse() {
        flywheel.setVelocity(REVERSE_VELOCITY);
    }

    public void stop() {
        flywheel.setVelocity(0);
    }

    public void setVelocity(double velocity) {
        flywheel.setVelocity(Math.min(velocity, MAX_VELOCITY));
    }

    /** Bumps the target velocity up by one step, capped at MAX_VELOCITY. */
    public void increaseTargetVelocity() {
        targetVelocity = Math.min(targetVelocity + VELOCITY_STEP, MAX_VELOCITY);
    }

    /** Bumps the target velocity down by one step, floored at 0. */
    public void decreaseTargetVelocity() {
        targetVelocity = Math.max(targetVelocity - VELOCITY_STEP, 0);
    }

    public double getTargetVelocity() {
        return targetVelocity;
    }

    /** True when the flywheel is within tolerance of the CURRENT target. */
    public boolean isReady() {
        return getVelocity() > targetVelocity - READY_TOLERANCE;
    }

    public double getVelocity() {
        return flywheel.getVelocity();
    }

    public double getRpm() {
        return getVelocity() / 28.0 * 60.0;
    }

    public DcMotor.RunMode getMode() {
        return flywheel.getMode();
    }

    public PIDFCoefficients getActivePidf() {
        return flywheel.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
    }
}