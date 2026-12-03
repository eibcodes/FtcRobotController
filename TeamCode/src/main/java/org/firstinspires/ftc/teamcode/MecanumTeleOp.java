package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
// CAMERA LESSON: FTC's AprilTag tools live in the Vision package. Look for
// AprilTagProcessor and VisionPortal in the FTC sample opmodes before adding imports.

@TeleOp(name="Mecanum Teleop",group="interactive opmode")
public class MecanumTeleOp extends OpMode {
    private MecanumDrive drive;
    // CAMERA LESSON, STEP 1: Make fields here for an AprilTagProcessor and a
    // VisionPortal. The processor finds tags; the portal connects it to a camera.
    // Hint: search the FTC samples for "AprilTagProcessor.Builder".

    // CAMERA LESSON, STEP 2: In init(), find the webcam in hardwareMap using
    // the exact name from the robot configuration. Ask a coach to check that name.
    // Build the processor, then build a VisionPortal that uses that webcam and processor.
    // Hint: the FTC sample named ConceptAprilTag may show this setup.

    private DcMotor intakemotor;
    private Shooter shooter;

    private Servo gate;

    boolean intakebutton;
    boolean gateButton;
    boolean intakeOn = false;
    boolean lastIntakeButton = false;
    boolean gateOpen = false;
    double gateOpenPosition = 0.3;
    double gateClosedPosition = 0.2;

    boolean lastGateButton = false;
    @Override
    public void init() {
        drive=new MecanumDrive(hardwareMap);

        // CAMERA LESSON, STEP 3: Start the camera here, once during init().
        // If setup fails, check the webcam config name and the sample's imports.

        intakemotor = hardwareMap.get(DcMotor.class, "intakemotor");
        shooter = new Shooter(hardwareMap);
        gate = hardwareMap.get(Servo.class, "servo");
        gateOpen = false;
        lastGateButton = false;


        intakeOn = false;
        lastIntakeButton = false;
        intakemotor.setPower(0.0); // make sure power is 0
        gate.setPosition(gateClosedPosition);


        telemetry.addLine("TeleOp ready");
        telemetry.update();
    }

    @Override
    public void loop() {
        // CAMERA LESSON, STEP 4: Ask the processor for its latest detections here.
        // A list can be empty when no tag is visible. Loop through the detections.
        // For each one, telemetry can show its ID and its pose range in inches.
        // Hint: look at detection.id and detection.ftcPose.range in the FTC sample.
        // Add telemetry.update() is already below, so your camera lines will appear there.

        // Motor control
        double forward  = -gamepad1.left_stick_y;
        double strafe   = gamepad1.left_stick_x;
        double rotate   = gamepad1.right_stick_x;
        drive.driveRobot(forward, strafe, rotate);

        gateButton = gamepad1.x;
        intakebutton = gamepad1.a;

        if (gateButton && !lastGateButton) {
            gateOpen = !gateOpen; // this just flips the true/false using the !
        }
        lastGateButton = gateButton;
        gate.setPosition(gateOpen? gateOpenPosition : gateClosedPosition);

        if (intakebutton && !lastIntakeButton) {
            intakeOn = !intakeOn; // this just flips the true/false using the !
        }
        lastIntakeButton = intakebutton;
        intakemotor.setPower(intakeOn ? 1.0 : 0.0); // this is shorthand if statement

        shooter.update(gamepad1.b);

        telemetry.addData("Forward", forward);
        telemetry.addData("Strafe", strafe);
        telemetry.addData("Rotate", rotate);
        telemetry.addData("Intake", intakeOn ? "ON" : "OFF");
        telemetry.addData("Shooter 1 target / actual", "%.0f / %.0f ticks/s",
                gamepad1.b ? Shooter.MOTOR_1_TARGET_VELOCITY : 0.0, shooter.getMotor1Velocity());
        telemetry.addData("Shooter 2 target / actual", "%.0f / %.0f ticks/s",
                gamepad1.b ? Shooter.MOTOR_2_TARGET_VELOCITY : 0.0, shooter.getMotor2Velocity());
        telemetry.addData("Shooter Gate", gateOpen ? "OPEN" : "CLOSED");
        telemetry.update();
    }

    @Override
    public void stop() {
        // CAMERA LESSON, STEP 5: Close the VisionPortal here when the OpMode stops.
        // This frees the webcam for the next OpMode.
        shooter.stop();
        intakemotor.setPower(0.0);
        drive.stop();
    }
}
