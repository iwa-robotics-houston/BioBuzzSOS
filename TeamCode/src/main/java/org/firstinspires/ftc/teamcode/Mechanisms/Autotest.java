package org.firstinspires.ftc.teamcode.Mechanisms;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;


// THIS IS THE AUTONOMOUS FOR WHEN THE ROBOT STARTS AGAINST THE WALL
// AND DRIVES FORWARD -> TURNS RIGHT -> SHOOTS INTO RED GOAL
@Autonomous(name = "FRedAuto", group = "OpMode")
public class Autotest extends LinearOpMode {

    private MecanumDrive Meca;

    private Intake In;

    private Launcher La;

    private pass Pa;

    @Override
    public void runOpMode() {

        // Initialize robot
        MecanumDrive Meca = new MecanumDrive();
        Meca.init(hardwareMap);

        Intake In = new Intake();
        In.init(hardwareMap);

        pass Pa = new pass();
        Pa.init(hardwareMap);

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();
        if (isStopRequested()) return;


        // Drive forward away from wall
        driveAll(0.6);
        sleep(2000);  // 900
        driveAll(0);


        // Turn slightly RIGHT for red goal
        turnRight(0.28);      // ← mirrored from the blue side
        sleep(380);
        driveAll(0);


        // Drive forward more to get into shooting position
        //driveAll(0.6);
        //sleep(300);
        //driveAll(0);


        // Fire two velocity-triggered shots
        fireSequence(1513, 2, 500);

        advanceThirdBall(900);

        //fireSequence(1310, 1);

        strafeRight(0.4); // 40% power RIGHT
        sleep(2000);     // strafe for 2 seconds
        driveAll(0);     // stop movement


        telemetry.addData("Status", "Finished Auto :)");
        telemetry.update();
    }


    // Shooting system
    private void fireSequence(double targetVelocity, int shots, int delayBetweenShotsMs) {

        final double tolerance = 0.99;
        final double spinupTimeout = 1.5;

        La.flywheel.setVelocityPIDFCoefficients(100, 0, 0, 17); //17



        PIDFCoefficients coefficients1 = La.flywheel.getPIDFCoefficients(DcMotorEx.RunMode.RUN_USING_ENCODER);
        telemetry.addData("P", coefficients1.p);
        telemetry.addData("I", coefficients1.i);
        telemetry.addData("D", coefficients1.d);
        telemetry.addData("F", coefficients1.f);
        telemetry.addData("MotorControlAlgorithm", coefficients1.algorithm);


        La.flywheel.setPower(-targetVelocity);


        for (int i = 0; i < shots && opModeIsActive(); i++) {

            ElapsedTime spinupTimer = new ElapsedTime();
            spinupTimer.reset();
            while (opModeIsActive() && getAvgFlywheel() < targetVelocity * tolerance && spinupTimer.seconds() < spinupTimeout) {
                telemetry.addData("Shot", i + 1);
                telemetry.addData("Flywheel Avg", getAvgFlywheel());
                telemetry.addData("Target Vel", targetVelocity);
                telemetry.update();
                sleep(20);
            }

            feedOnce();

            if (i < shots - 1) {
                startIntake();
                sleep(delayBetweenShotsMs);
            }
        }

        stopIntake();
        La.flywheel.setPower(0);
    }


    private double getAvgFlywheel() {
        return (Math.abs(La.flywheel.getPower()) +
                Math.abs(La.flywheel.getPower())) / 2.0;
    }


    private void feedOnce() {
        Pa.passThrough.setPower(1);
        //robot.rollitbackbottom.setPosition(-1);
        Pa.passThrough.setPower(-1);

        sleep(1500);

        Pa.passThrough.setPower(0);
        //robot.rollitbackbottom.setPosition(0);
        Pa.passThrough.setPower(0);
    }


    // Movement helpers
    private void driveAll(double power) {

        Meca.frontLeftMotor.setPower(power);
        Meca.frontRightMotor.setPower(power);
        Meca.backLeftMotor.setPower(power);
        Meca.backRightMotor.setPower(power);
    }

    private void advanceThirdBall(int stageTimeMs) {
        startIntake();
        //robot.rollitbackbottom.setPower(-1);
        Pa.passThrough.setPower(-1);

        sleep(stageTimeMs);

        stopIntake();
        //robot.rollitbackbottom.setPower(0);
        Pa.passThrough.setPower(0);
    }


    private void startIntake() {
        In.primaryIntakeMotor.setPower(1);
        In.leftIntakeServo.setPower(1);
        In.rightIntakeServo.setPower(1);
    }

    private void stopIntake() {
        In.primaryIntakeMotor.setPower(0);
        In.leftIntakeServo.setPower(0);
        In.rightIntakeServo.setPower(0);
    }

    // Turn right
    private void turnRight(double power) {
        Meca.frontLeftMotor.setPower(power);
        Meca.frontRightMotor.setPower(-power);
        Meca.backLeftMotor.setPower(power);
        Meca.backRightMotor.setPower(-power);
    }
    private void strafeRight(double power) {
        Meca.frontLeftMotor.setPower(power);
        Meca.frontRightMotor.setPower(-power);
        Meca.backLeftMotor.setPower(-power);
        Meca.backRightMotor.setPower(power);
    }


}