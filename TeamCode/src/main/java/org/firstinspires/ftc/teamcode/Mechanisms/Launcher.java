package org.firstinspires.ftc.teamcode.Mechanisms;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.FLOAT;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

// Launcher mechanism: TWO motors driving one shared flywheel for extra power (closed-loop
// velocity control via DcMotorEx on both). Target velocity is live-adjustable via Y (faster) /
// X (slower).

public class Launcher {

    private static final String MOTOR_NAME = "launcher";
    private static final String MOTOR_NAME_2 = "launcher2"; // NOTE: match this to your actual config name

    // Starting target — nudged up/down at runtime by VELOCITY_STEP per button press.
    // NOTE: plug in whatever P/I/D/F/target you're currently actually using — these
    // are placeholders from our last conversation, not a confirmed final tune.
    public static final double DEFAULT_TARGET_VELOCITY = 1380;
    public static final double VELOCITY_STEP = 28; // one motor revolution per press

    // How far below the current target still counts as "ready to fire."
    public static final double READY_TOLERANCE = 20;

    public static final double MAX_VELOCITY = 1500; // hard safety ceiling — confirm this is still right

    // How much the COMMANDED velocity is allowed to change per update() call, instead of
    // jumping straight to the target. Spinning two motors up from a dead stop all at once
    // demands a lot of current right at the start — ramping it reduces that peak demand,
    // which helps if you're getting throttled by hub current limiting or battery sag.
    // Tune this: lower = gentler ramp (less current spike, slower spin-up), higher = snappier.
    public static final double RAMP_STEP_PER_UPDATE = 60;

    public static final double P = 1.3;
    public static final double I = 0;
    public static final double D = 0;
    public static final double F = 9.8;

    private DcMotorEx flywheel;
    private DcMotorEx flywheel2;
    private double targetVelocity = DEFAULT_TARGET_VELOCITY;
    private double commandedVelocity = 0; // what we're actually telling the motors right now

    /** Call once from the OpMode's init(). */
    public void init(HardwareMap hwMap) {
        flywheel = hwMap.get(DcMotorEx.class, MOTOR_NAME);
        flywheel2 = hwMap.get(DcMotorEx.class, MOTOR_NAME_2);

        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheel2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Both motors are mounted the same way, parallel to each other, so no direction
        // reversal is needed — they already spin the same way in sync.

        PIDFCoefficients pidf = new PIDFCoefficients(P, I, D, F);
        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidf);
        flywheel2.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidf);

        flywheel.setZeroPowerBehavior(FLOAT);
        flywheel2.setZeroPowerBehavior(FLOAT);
    }

    /**
     * Call this once per loop iteration while you want the flywheel spinning (e.g. every pass
     * through the TeleOp loop while the trigger is held/toggled on). It steps the commanded
     * velocity toward the target instead of jumping straight there.
     */
    public boolean update(boolean shoot) {
        if (shoot) {
            spinUp();
        } else {
            stop();
        }
        return shoot && isReady();
    }

    /** Steps the commanded velocity one ramp increment closer to the target and applies it. */
    public void spinUp() {
        if (commandedVelocity < targetVelocity) {
            commandedVelocity = Math.min(commandedVelocity + RAMP_STEP_PER_UPDATE, targetVelocity);
        } else if (commandedVelocity > targetVelocity) {
            commandedVelocity = Math.max(commandedVelocity - RAMP_STEP_PER_UPDATE, targetVelocity);
        }
        setVelocity(commandedVelocity);
    }

    public void stop() {
        commandedVelocity = 0;
        flywheel.setVelocity(0);
        flywheel2.setVelocity(0);
    }

    public void setVelocity(double velocity) {
        double capped = Math.min(velocity, MAX_VELOCITY);
        flywheel.setVelocity(capped);
        flywheel2.setVelocity(capped);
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

    /** Primary motor's encoder reading. */
    public double getVelocity() {
        return flywheel.getVelocity();
    }

    /**
     * Second motor's encoder reading. Compare this against getVelocity() in telemetry — if
     * these two numbers disagree a lot while running, the motors are fighting each other
     * (classic symptom of mismatched gear ratios/encoder resolution between the two motors).
     */
    public double getVelocity2() {
        return flywheel2.getVelocity();
    }

    public double getRpm() {
        return getVelocity() / 28.0 * 60.0;
    }

    /**
     * Actual current draw of each motor, in amps. Add these to telemetry during spin-up —
     * if either one is pegged near the hub's configured current limit (commonly ~9-12A
     * continuous depending on hub/port), that's your hard ceiling right there, and no amount
     * of PIDF tuning will get past it — you'd need to address the power/wiring side instead.
     */
    public double getCurrentDraw() {
        return flywheel.getCurrent(CurrentUnit.AMPS);
    }

    public double getCurrentDraw2() {
        return flywheel2.getCurrent(CurrentUnit.AMPS);
    }

    public DcMotor.RunMode getMode() {
        return flywheel.getMode();
    }

    public PIDFCoefficients getActivePidf() {
        return flywheel.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
    }
}