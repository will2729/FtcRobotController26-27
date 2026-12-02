
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name = "BIOBUZZ Drive Only Auto", group = "BIOBUZZ")
@SuppressWarnings("unused")
public class autotest extends LinearOpMode {

    // =====================================
    // DRIVE MOTORS
    // =====================================

    private DcMotor frontLeft;
    private DcMotor frontRight;
    private DcMotor backLeft;
    private DcMotor backRight;

    // =====================================
    // CALCULATED ROBOT MEASUREMENTS
    // =====================================

    private static final double WHEEL_DIAMETER_MM = 104.0;

    private static final double ENCODER_TICKS_PER_REV = 537.7;

    private static final double TICKS_PER_INCH =
            ENCODER_TICKS_PER_REV /
                    (Math.PI * WHEEL_DIAMETER_MM / 25.4);

    private static final double TRACK_WIDTH = 15.87;
    private static final double WHEELBASE = 15.12;

    private static final double ROTATION_RADIUS =
            Math.sqrt(
                    Math.pow(TRACK_WIDTH / 2.0, 2) +
                            Math.pow(WHEELBASE / 2.0, 2)
            );

    // Calibration
    private static final double DRIVE_CALIBRATION = 1.0;
    private static final double TURN_CALIBRATION = 1.0;

    // =====================================
    // DRIVE SETTINGS
    // =====================================

    private static final double DRIVE_POWER = 0.5;
    private static final double TURN_POWER = 0.4;

    private static final int PATH_STEPS = 12;

    private final ElapsedTime autoTimer = new ElapsedTime();

    // =====================================
    // MAIN AUTONOMOUS
    // =====================================

    @Override
    public void runOpMode() {

        initializeHardware();

        telemetry.addLine("BIOBUZZ DRIVE ONLY");
        telemetry.addData("Ticks Per Inch", TICKS_PER_INCH);
        telemetry.addData("Rotation Radius", ROTATION_RADIUS);
        telemetry.addData("90 Degree Turn Ticks", getTurnTicks(90));
        telemetry.addLine("Ready to start");
        telemetry.update();

        waitForStart();

        if (!opModeIsActive()) {
            stopDrive();
            return;
        }

        autoTimer.reset();

        // FOLLOW CURVED PATH

        followCurvedPath();

        // STOP ROBOT

        stopDrive();

        telemetry.addLine("AUTONOMOUS COMPLETE");
        telemetry.addData("Elapsed Time", autoTimer.seconds());
        telemetry.update();
    }

    // =====================================
    // INITIALIZE HARDWARE
    // =====================================

    private void initializeHardware() {

        frontLeft = hardwareMap.get(
                DcMotor.class, "frontLeft");

        frontRight = hardwareMap.get(
                DcMotor.class, "frontRight");

        backLeft = hardwareMap.get(
                DcMotor.class, "backLeft");

        backRight = hardwareMap.get(
                DcMotor.class, "backRight");

        // Motor directions

        frontLeft.setDirection(DcMotor.Direction.FORWARD);
        backLeft.setDirection(DcMotor.Direction.FORWARD);

        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        // Brake when stopped

        setBrake(frontLeft);
        setBrake(frontRight);
        setBrake(backLeft);
        setBrake(backRight);

        // Reset encoders

        resetDriveEncoders();
    }

    private void setBrake(DcMotor motor) {

        motor.setZeroPowerBehavior(
                DcMotor.ZeroPowerBehavior.BRAKE);
    }

    // =====================================
    // CURVED AUTONOMOUS PATH
    // =====================================

    private void followCurvedPath() {

        // Coordinates in inches.
        // X = right
        // Y = forward

        double x0 = 0;
        double y0 = 0;

        double x1 = 0;
        double y1 = 22;

        double x2 = 12;
        double y2 = 44;

        double x3 = 34;
        double y3 = 58;

        double previousX = x0;
        double previousY = y0;

        double previousHeading = 0;

        for (int i = 1; i <= PATH_STEPS; i++) {

            if (!opModeIsActive()) return;

            double t = (double) i / PATH_STEPS;
            double u = 1.0 - t;

            // Cubic Bezier curve

            double x =
                    u*u*u*x0 +
                            3*u*u*t*x1 +
                            3*u*t*t*x2 +
                            t*t*t*x3;

            double y =
                    u*u*u*y0 +
                            3*u*u*t*y1 +
                            3*u*t*t*y2 +
                            t*t*t*y3;

            // Calculate movement

            double dx = x - previousX;
            double dy = y - previousY;

            double distance =
                    Math.sqrt(dx*dx + dy*dy);

            double heading = Math.toDegrees(
                    Math.atan2(dx, dy));

            double turn = heading - previousHeading;

            // Normalize angle

            while (turn > 180) turn -= 360;
            while (turn < -180) turn += 360;

            telemetry.addData("Path Step", i);
            telemetry.addData("X Position", x);
            telemetry.addData("Y Position", y);
            telemetry.addData("Turn Angle", turn);
            telemetry.addData("Elapsed Time", autoTimer.seconds());
            telemetry.update();

            // Turn toward next section

            turnRobot(turn);

            if (!opModeIsActive()) return;

            // Drive forward

            driveForward(distance);

            previousX = x;
            previousY = y;
            previousHeading = heading;
        }
    }

    // =====================================
    // DRIVE FORWARD
    // =====================================

    private void driveForward(double inches) {

        int ticks = (int)(
                inches *
                        TICKS_PER_INCH *
                        DRIVE_CALIBRATION
        );

        moveMotors(
                ticks,
                ticks,
                ticks,
                ticks,
                DRIVE_POWER
        );
    }

    // =====================================
    // CALCULATED TURNING
    // =====================================

    private int getTurnTicks(double degrees) {

        double radians = Math.toRadians(degrees);

        double wheelDistance =
                ROTATION_RADIUS * radians;

        return (int)(
                wheelDistance *
                        TICKS_PER_INCH *
                        TURN_CALIBRATION
        );
    }

    private void turnRobot(double degrees) {

        int ticks = getTurnTicks(degrees);

        moveMotors(
                ticks,
                -ticks,
                ticks,
                -ticks,
                TURN_POWER
        );
    }

    // =====================================
    // ENCODER MOVEMENT
    // =====================================

    private void moveMotors(
            int fl,
            int fr,
            int bl,
            int br,
            double power
    ) {

        if (!opModeIsActive()) return;

        frontLeft.setTargetPosition(
                frontLeft.getCurrentPosition() + fl);

        frontRight.setTargetPosition(
                frontRight.getCurrentPosition() + fr);

        backLeft.setTargetPosition(
                backLeft.getCurrentPosition() + bl);

        backRight.setTargetPosition(
                backRight.getCurrentPosition() + br);

        frontLeft.setMode(
                DcMotor.RunMode.RUN_TO_POSITION);

        frontRight.setMode(
                DcMotor.RunMode.RUN_TO_POSITION);

        backLeft.setMode(
                DcMotor.RunMode.RUN_TO_POSITION);

        backRight.setMode(
                DcMotor.RunMode.RUN_TO_POSITION);

        frontLeft.setPower(Math.abs(power));
        frontRight.setPower(Math.abs(power));
        backLeft.setPower(Math.abs(power));
        backRight.setPower(Math.abs(power));

        int largestMove = Math.max(
                Math.max(Math.abs(fl), Math.abs(fr)),
                Math.max(Math.abs(bl), Math.abs(br))
        );

        double timeoutSeconds =
                1.5 + largestMove /
                        (TICKS_PER_INCH * 6.0);

        ElapsedTime timer = new ElapsedTime();

        while (
                opModeIsActive() &&
                        timer.seconds() < timeoutSeconds &&
                        (frontLeft.isBusy() ||
                                frontRight.isBusy() ||
                                backLeft.isBusy() ||
                                backRight.isBusy())
        ) {

            telemetry.addData(
                    "Movement Time", timer.seconds());

            telemetry.update();

            idle();
        }

        stopDrive();

        setDriveRunMode();
    }

    // =====================================
    // STOP DRIVE MOTORS
    // =====================================

    private void stopDrive() {

        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);
    }

    // =====================================
    // RESET ENCODERS
    // =====================================

    private void resetDriveEncoders() {

        frontLeft.setMode(
                DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        frontRight.setMode(
                DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        backLeft.setMode(
                DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        backRight.setMode(
                DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        setDriveRunMode();
    }

    private void setDriveRunMode() {

        frontLeft.setMode(
                DcMotor.RunMode.RUN_USING_ENCODER);

        frontRight.setMode(
                DcMotor.RunMode.RUN_USING_ENCODER);

        backLeft.setMode(
                DcMotor.RunMode.RUN_USING_ENCODER);

        backRight.setMode(
                DcMotor.RunMode.RUN_USING_ENCODER);
    }
}
