package org.firstinspires.ftc.teamcode.pedro;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "teleop")
public class teleop extends LinearOpMode {

    // Declare drivetrain motors
    private DcMotor frontLeft;
    private DcMotor frontRight;
    private DcMotor backLeft;
    private DcMotor backRight;

    // Declare shooter and intake motors
    private DcMotor shooter;
    private DcMotor intake;

    // Set your fixed motor powers here (0.0 to 1.0)
    private static final double DRIVE_POWER = 0.8;
    private static final double TURN_POWER = 0.6;
    private static final double STRAFE_POWER = 0.7;
    private static final double SHOOTER_POWER = 1.0;
    private static final double INTAKE_POWER = 0.75;

    // Deadzone so minor stick drift doesn't move the robot
    private static final double THRESHOLD = 0.15;

    @Override
    public void runOpMode() {
        // Initialize drivetrain motors
        frontLeft  = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backLeft   = hardwareMap.get(DcMotor.class, "backLeft");
        backRight  = hardwareMap.get(DcMotor.class, "backRight");

        // Initialize shooter and intake motors (Match these names in Robot Configuration)
        shooter = hardwareMap.get(DcMotor.class, "shooter");
        intake  = hardwareMap.get(DcMotor.class, "intake");

        // Drivetrain directions
        frontLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        backLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        frontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);

        // Shooter & intake directions (Change to REVERSE if they spin the wrong way)
        shooter.setDirection(DcMotorSimple.Direction.FORWARD);
        intake.setDirection(DcMotorSimple.Direction.FORWARD);

        // Set drivetrain motors to brake when power is 0
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Shooter uses FLOAT (coast) so a fast flywheel doesn't abruptly slam to a stop
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // --- GAMEPAD 1: DRIVETRAIN ---
            double forwardInput = gamepad1.left_stick_y;
            double strafeInput  = gamepad1.right_stick_x;
            double leftTurn     = gamepad1.left_trigger;
            double rightTurn    = gamepad1.right_trigger;

            // 1. Check Triggers for Turning first
            if (leftTurn > THRESHOLD) {
                setMotorPowers(-TURN_POWER, TURN_POWER, -TURN_POWER, TURN_POWER);
            } else if (rightTurn > THRESHOLD) {
                setMotorPowers(TURN_POWER, -TURN_POWER, TURN_POWER, -TURN_POWER);
            }
            // 2. Check Left Stick for Forward / Backward
            else if (forwardInput > THRESHOLD) {
                setMotorPowers(DRIVE_POWER, DRIVE_POWER, DRIVE_POWER, DRIVE_POWER);
            } else if (forwardInput < -THRESHOLD) {
                setMotorPowers(-DRIVE_POWER, -DRIVE_POWER, -DRIVE_POWER, -DRIVE_POWER);
            }
            // 3. Check Right Stick for Mecanum Strafing
            else if (strafeInput > THRESHOLD) {
                setMotorPowers(STRAFE_POWER, -STRAFE_POWER, -STRAFE_POWER, STRAFE_POWER);
            } else if (strafeInput < -THRESHOLD) {
                setMotorPowers(-STRAFE_POWER, STRAFE_POWER, STRAFE_POWER, -STRAFE_POWER);
            }
            // 4. Stop drivetrain if nothing is pressed
            else {
                setMotorPowers(0, 0, 0, 0);
            }

            // --- GAMEPAD 2: SHOOTER & INTAKE ---
            // Hold D-pad Down to run BOTH shooter and intake together
            if (gamepad2.dpad_down) {
                shooter.setPower(SHOOTER_POWER);
                intake.setPower(INTAKE_POWER);
            } else {
                // Individual Shooter Control (Hold Right Bumper)
                if (gamepad2.right_bumper) {
                    shooter.setPower(SHOOTER_POWER);
                } else {
                    shooter.setPower(0);
                }

                // Individual Intake Control (Hold A to intake, Hold B to outtake)
                if (gamepad2.a) {
                    intake.setPower(INTAKE_POWER);
                } else if (gamepad2.b) {
                    intake.setPower(-INTAKE_POWER);
                } else {
                    intake.setPower(0);
                }
            }

            telemetry.addData("Left Trigger", leftTurn);
            telemetry.addData("Right Trigger", rightTurn);
            telemetry.addData("Shooter Power", shooter.getPower());
            telemetry.addData("Intake Power", intake.getPower());
            telemetry.update();
        }
    }

    // Helper method to cleanly apply power to all 4 motors
    private void setMotorPowers(double fl, double fr, double bl, double br) {
        frontLeft.setPower(fl);
        frontRight.setPower(fr);
        backLeft.setPower(bl);
        backRight.setPower(br);
    }
}