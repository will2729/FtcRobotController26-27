package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "Mecanum No Encoders")
public class motors extends LinearOpMode {

    DcMotor frontLeft;
    //yellow
    DcMotor frontRight;
    //blue
    DcMotor backLeft;
    //red
    DcMotor backRight;
    //green
    DcMotor intake;
    DcMotor shoot;
    @Override
    public void runOpMode() {

// Motor names from the Robot Configuration
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        backRight = hardwareMap.get(DcMotor.class, "backRight");
        intake = hardwareMap.get(DcMotor.class, "intake");
        shoot = hardwareMap.get(DcMotor.class, "shoot");
// Reverse right side motors
        frontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);
        frontLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        backLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        intake.setDirection(DcMotorSimple.Direction.FORWARD);
        shoot.setDirection(DcMotorSimple.Direction.FORWARD);


// Turn encoders off

        waitForStart();

        while (opModeIsActive()) {

// Joystick inputs
            double y = -gamepad1.left_stick_y; // Forward/back
            double x = gamepad1.left_stick_x; // Strafe
            double rx = gamepad1.right_stick_x; // Turn

// Mecanum calculations
            double fLeft = y + x + rx;
            double fRight = y - x - rx;
            double bLeft = y - x + rx;
            double bRight = y + x - rx;

// Normalize powers
            double max = Math.max(Math.abs(fLeft),
                    Math.max(Math.abs(fRight),
                            Math.max(Math.abs(bLeft), Math.abs(bRight))));

            if (max > 1.0) {
                fLeft /= max;
                fRight /= max;
                bLeft /= max;
                bRight /= max;
            }
            if (gamepad1.y) {
                intake.setPower(1);
            } else {
                intake.setPower(0);
            }
            if (gamepad2.a) {
                shoot.setPower(1);
            } else {
                shoot.setPower(0);
            }

// Set motor powers
            frontLeft.setPower(-fLeft);
            frontRight.setPower(-fRight);
            backLeft.setPower(bLeft);
            backRight.setPower(bRight);
        }
    }
}
