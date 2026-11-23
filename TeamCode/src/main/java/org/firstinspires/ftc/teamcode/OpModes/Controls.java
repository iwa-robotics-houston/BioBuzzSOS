package org.firstinspires.ftc.teamcode.OpModes;

import com.qualcomm.robotcore.hardware.Gamepad;

public class Controls {
    private final Gamepad gamepad1;
    private final Gamepad gamepad2;

    private boolean launchToggled = false;
    private boolean lastLaunchPressed = false;

    public Controls(Gamepad gamepad1, Gamepad gamepad2) {
        this.gamepad1 = gamepad1;
        this.gamepad2 = gamepad2;
    }

    // Driving && Joystick Controls so we can reuse
    public double getForward() { return -gamepad1.left_stick_y; }
    public double getStrafe()  { return  gamepad1.left_stick_x; }
    public double getRotate()  { return  gamepad1.right_stick_x; }

    // Intake Controls
    public boolean getIntake()  { return gamepad2.left_trigger > 0.1; }
    public boolean getRelease() { return gamepad2.left_bumper; }

    /** Toggles the flywheel on/off — call once per loop and reuse the result. */
    public boolean getLaunch() {
        boolean pressed = gamepad2.right_trigger > 0.1;
        if (pressed && !lastLaunchPressed) {
            launchToggled = !launchToggled;
        }
        lastLaunchPressed = pressed;
        return launchToggled;
    }

    public boolean getSlowDown() { return gamepad2.right_bumper; }

    // Launcher velocity adjustment — nudges the target up/down one step per press,
    // not held. yWasPressed()/xWasPressed() are edge-detected automatically by the SDK.
    public boolean getIncreaseVelocity() { return gamepad2.yWasPressed(); }
    public boolean getDecreaseVelocity() { return gamepad2.xWasPressed(); }

    // Passthrough Controls
    public boolean getPassthroughIn()  { return gamepad2.a; }
    public boolean getPassthroughOut() { return gamepad2.b; }
}