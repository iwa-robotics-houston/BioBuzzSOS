package org.firstinspires.ftc.teamcode.Opmodes;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Mechanisms.Intake;
import org.firstinspires.ftc.teamcode.Mechanisms.Launcher;
import org.firstinspires.ftc.teamcode.Mechanisms.MecanumDrive;
import org.firstinspires.ftc.teamcode.Mechanisms.Passthrough;

@Autonomous(name = "rightyreddy", group = "OpMode")
public class Rightyreddy extends LinearOpMode {

    MecanumDrive drive = new MecanumDrive();
    Intake in = new Intake();
    Launcher la = new Launcher();
    Passthrough pa = new Passthrough();

    @Override
    public void runOpMode() {

        drive.init(hardwareMap);
        in.init(hardwareMap);
        la.init(hardwareMap);
        pa.init(hardwareMap);

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();
        if (isStopRequested()) return;

        ElapsedTime runtime = new ElapsedTime();
        if (opModeIsActive()) {
            double strafePower = 0.55;        // positive strafe = RIGHT
            double driveTimeSeconds = 1.0;    // starting guess -- tune this

            runtime.reset();

            // Same idea as AutoFoot: keep calling drive() until the time runs out
            while (opModeIsActive() && runtime.seconds() < driveTimeSeconds) {
                drive.drive(0, strafePower, 0); // strafe right only
            }

            // Stop the drivetrain
            drive.drive(0, 0, 0);
        }

        // Fire first two balls
        fireSequence(1310, 2, 650);

        // Third ball to flywheel
        advanceThirdBall(900);

        fireSequence(1310, 1, 350);

        telemetry.addData("Status", "Finished Auto");
        telemetry.update();
    }

    // Fire shots at target velocity
    private void fireSequence(double targetVelocity, int shots, int delayBetweenShotsMs) {

        final double tolerance = 0.99;     // 99% of target
        final double spinupTimeout = 1.5;  // seconds

        // Start flywheel (negative, same as your original auto)
        la.flywheel.setVelocity(-targetVelocity);

        for (int i = 0; i < shots && opModeIsActive(); i++) {

            // Wait for flywheel to reach target speed (or timeout)
            ElapsedTime spinupTimer = new ElapsedTime();
            spinupTimer.reset();
            while (opModeIsActive() && getAvgFlywheel() < targetVelocity * tolerance && spinupTimer.seconds() < spinupTimeout) {
                telemetry.addData("Shot", i + 1);
                telemetry.addData("Flywheel Avg", getAvgFlywheel());
                telemetry.addData("Target Vel", targetVelocity);
                telemetry.update();
                sleep(20);
            }

            // Feed the ball
            feedOnce();

            // Stage next ball if applicable
            if (i < shots - 1) {
                startIntake();
                sleep(delayBetweenShotsMs); // allow ball to move into position
            }
        }

        // Stop intake and flywheel after all shots
        stopIntake();
        la.flywheel.setVelocity(0);
    }

    // Stage third ball
    private void advanceThirdBall(int stageTimeMs) {
        startIntake();
        pa.passthroughMotor.setPower(-1);

        sleep(stageTimeMs);

        stopIntake();
        pa.passthroughMotor.setPower(0);
    }

    // Average flywheel velocity
    private double getAvgFlywheel() {
        return Math.abs(la.flywheel.getVelocity());
    }

    // Feed one ball through shooter
    private void feedOnce() {
        pa.passthroughMotor.setPower(-1);

        sleep(1200);

        pa.passthroughMotor.setPower(0);
    }

    private void startIntake() {
        in.intake();
    }

    private void stopIntake() {
        in.stop();
    }
}