package org.firstinspires.ftc.teamcode.OpModes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Collector;
import org.firstinspires.ftc.teamcode.BiobuzzShooter;
import org.firstinspires.ftc.teamcode.Chassis;
import org.firstinspires.ftc.teamcode.ControlHub;
import org.firstinspires.ftc.teamcode.Limelight;

@TeleOp(name = "TeleOp")
public class TeleOp_New extends OpMode {

    ControlHub controlHub;

    IMU imu;
    Limelight limelight;
    Chassis chassis;
    BiobuzzShooter shooter;
    Collector collector;
    ElapsedTime shotTimer;

    private double shooterSpeedRPM = -1750;
    private double backSpinnerSpeedRPM = 1550;

    boolean shooting = false;

    boolean inAimingLoop = false;
    double error = 0;
    double correction = 0;

    @Override
    public void init() {
        controlHub = new ControlHub(hardwareMap);

        imu = hardwareMap.get(IMU.class, "imu");
        limelight = new Limelight(hardwareMap);
        chassis = new Chassis(hardwareMap);
        chassis.setMaxSpeed(1.0);
        collector = new Collector(hardwareMap);
        shooter = new BiobuzzShooter(hardwareMap, limelight);
        shotTimer = new ElapsedTime(ElapsedTime.Resolution.MILLISECONDS);
    }

    public void init_loop() {
        limelight.updateData();
        controlHub.processBotIdentificationTelemetry(telemetry);

        telemetry.addLine("(X) -> Blue");
        telemetry.addLine(" (B) -> Red");

        if (gamepad1.xWasPressed()) {
            limelight.setPipeline(Limelight.BLUE_HIVE_PIPELINE);
        } else if (gamepad1.bWasPressed()) {
            limelight.setPipeline(Limelight.RED_HIVE_PIPELINE);
        }

        telemetry.addData("Pipeline", limelight.getCurrentPipelineID());
        if (limelight.getCurrentPipelineID() == 0) {
            telemetry.addLine("RED");
        } else if (limelight.getCurrentPipelineID() == 1) {
            telemetry.addLine("BLUE");
        } else {
            telemetry.addLine("PIPELINE UNKNOWN");
        }
    }

    public void start() {
        collector.setCollectorSpeed(Collector.CollectorMode.IDLE);
        collector.setCollector();

        shooter.resetTargetVelocity();
        shooter.overridePower();
    }

    public void loop() {
        limelight.updateData();

        handleControls();
        handleModeControls();
        handleTelemetry();

        shooter.overridePower();

        if (gamepad1.rightTriggerWasPressed() && !inAimingLoop) {
            inAimingLoop = true;
        } else if (gamepad1.rightTriggerWasReleased() && inAimingLoop) {
            inAimingLoop = false;
        }

        if (inAimingLoop) {
            double Pterm = 0.017;
            error = limelight.getXError();

            if (Math.abs(error) > 0.25) {
                correction = error * Pterm;
                chassis.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, correction);
            } else if (Math.abs(error) <= 0.25) {
                chassis.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, 0);
            }
        } else {
            chassis.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        }
    }

    public void handleControls() {
        if (gamepad1.leftBumperWasPressed()) {
            chassis.setMaxSpeed(0.5);
        } else if (gamepad1.leftBumperWasReleased()) {
            chassis.setMaxSpeed(1.0);
        }

        if (gamepad1.dpadUpWasPressed()) {
            shooterSpeedRPM -= 50;
        } else if (gamepad1.dpadDownWasPressed()) {
            shooterSpeedRPM += 50;
        } else if (gamepad1.dpadRightWasPressed()) {
            backSpinnerSpeedRPM += 100;
        } else if (gamepad1.dpadLeftWasPressed()) {
            backSpinnerSpeedRPM -= 100;
        }
    }

    public void handleModeControls() {
        if (shooting) {
            shoot();
        } else if (gamepad1.rightBumperWasPressed() && !shooting) { //should never reach here if shooting
            shooting = true;
            shotTimer.reset();
            shooter.setBackSpinTargetVelocity(0);
        } else if (gamepad1.left_trigger_pressed) {
            collector.setCollectorSpeed(Collector.CollectorMode.COLLECT);
            collector.setCollector();

            shooter.setTargetVelocity(0);
            shooter.setShooterServos(false);
        } else if (gamepad1.a) {
            collector.setCollectorSpeed(Collector.CollectorMode.REVERSED);
            collector.setCollector();
        } else {
            collector.setCollectorSpeed(Collector.CollectorMode.IDLE);
            collector.setCollector();

            shooter.setTargetVelocity(0);
            shooter.setShooterServos(false);
            shooter.setBackSpinTargetVelocity(0);
        }
    }

    public void shoot() {
        collector.setCollectorSpeed(Collector.CollectorMode.IDLE);
        collector.setCollector();
        shooter.setTargetVelocity(shooterSpeedRPM);
        shooter.setBackSpinTargetVelocity(backSpinnerSpeedRPM);

        if (shooter.atSpeed() && shotTimer.milliseconds() <= 3000) {
            shooter.setShooterServos(true);
            collector.setCollectorSpeed(Collector.CollectorMode.COLLECT);
            collector.setCollector();
        } else if (shotTimer.milliseconds() > 3000) {
            shooting = false;
        }
    }

    public void handleTelemetry() {
        telemetry.addData("Shooter Velocity", shooter.getVelocity());
        telemetry.addData("Shooter Target Velocity", shooterSpeedRPM);

        telemetry.addLine("-------");

        telemetry.addData("Backspin Target", backSpinnerSpeedRPM);
        telemetry.addData("Backspin Velocity", shooter.getBackSpinVelocity());

        telemetry.addLine("-------");

        telemetry.addData("Auto Aim (HOLD Y)", inAimingLoop);
        telemetry.addData("Limelight x-err.", limelight.getXError());

        telemetry.addLine("-------");

        telemetry.addData("Limelight Detections", limelight.getDetections());
        telemetry.addData("Limelight Single Tag Ta", (limelight.getTa() / limelight.getDetections()));
        telemetry.addData("DIST", limelight.getRange());
//
//        telemetry.addData("shooting", shooting);
        telemetry.addData("trigger", gamepad1.rightBumperWasPressed());

        telemetry.update();
    }
}