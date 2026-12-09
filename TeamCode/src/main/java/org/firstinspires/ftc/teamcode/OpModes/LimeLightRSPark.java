package org.firstinspires.ftc.teamcode.OpModes;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.lazy;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.generalUtilities.Blackboard;
import org.firstinspires.ftc.teamcode.BiobuzzLimelight;
import org.firstinspires.ftc.teamcode.BiobuzzShooter;
import org.firstinspires.ftc.teamcode.Collector;
import org.firstinspires.ftc.teamcode.ControlHub;
import org.firstinspires.ftc.teamcode.Limelight;
import org.firstinspires.ftc.teamcode.Poses;

import java.util.function.BooleanSupplier;

@Autonomous(name = "Right Side Park")
public class LimeLightRSPark extends OpMode {
    //Components and stuff
    ControlHub controlHub;
    private Follower follower;
    private Collector collector;
    private BiobuzzLimelight limelight;
    private BiobuzzShooter shooter;
    private Limelight ll;

    //bank of poses
    Poses poses = new Poses();

    //Path methods
    private Path startToShoot() {
        return line(poses.startPosRight, poses.shootPosRight).linear(poses.startPosRight, poses.shootPosRight);
    }

    private Path shootToPrePark() {
        return line(poses.shootPosRight, poses.preParkPosRight).linear(poses.shootPosRight, poses.preParkPosRight);
    }

    private Path preParkToPark() {
        return line(poses.preParkPosRight, poses.parkPosRight).linear(poses.preParkPosRight, poses.parkPosRight);
    }

    private Path robotToPark() {
        Pose currentPose = follower.pose();
        return line(currentPose, poses.preParkPosRight).linear(currentPose, poses.preParkPosRight);
    }

    /**
     * Set stuff up
     **/
    @Override
    public void init() {
        //initialize components
        controlHub = new ControlHub(hardwareMap);
        collector = new Collector(hardwareMap);
        limelight = new BiobuzzLimelight(hardwareMap);
        ll = new Limelight(hardwareMap);

        shooter = new BiobuzzShooter(hardwareMap, ll);

        //April tag pipeline
        limelight.setPipeline(2);

        //Reset movements
        Scheduler.reset();
        follower = controlHub.createRobotSpecificFollower();

        //sets pose to "start"
        follower.setPose(poses.startPosRight);
        follower.update();
    }

    /**
     * Runs the routine
     **/
    @Override
    public void start() {
        schedule(autoRoutine());
    }

    /**
     * Runs every something I honestly don't know
     **/
    @Override
    public void loop() {
        shooter.overridePower();
        collector.setCollector();
        limelight.update();
        Scheduler.execute();
        follower.update();
    }

    /**
     * Contains the logic for the routine and where it wants to go
     * Important Lambdas:   instant runs a code bite
     * follow schedules a path to follow
     * wait until waits until a bool is met
     **/
    public BooleanSupplier isAtVelocity = () -> shooter.atSpeed();

    private Command autoLogic() {
        return sequential(
                instant(() -> {
                    collector.setCollectorSpeed(Collector.CollectorMode.COLLECT);
                    shooter.setShooterServos(false);
                    shooter.resetTargetVelocity();
                    //shooter.setBackSpinPower(0.8);
                    shooter.setBackSpinTargetVelocity(1700);
                    shooter.setTargetVelocity(-1695);
                }),
                follow(follower, startToShoot()),
                waitUntil(() ->
                        limelight.canSeeTagWithID(BiobuzzLimelight.tagIDs.BLUE_AUDIENCE) ||
                                limelight.canSeeTagWithID(BiobuzzLimelight.tagIDs.RED_SCORING)
                ),
                lazy(() -> waitUntil(isAtVelocity)),
                waitMs(2000),
                instant(() -> shooter.setShooterServos(true)),
                waitMs(4000),
                instant(() -> shooter.setShooterServos(false))

        );
    }


    /**
     * this method contains the logic for parking automatically
     * Important Lambdas:   deadline runs two or more processes in parallel and stops all processes once one finishes
     * lazy doesn't finalize when the code runs instead it finalizes it values when it's ran
     *
     * @return returns a sequential containing logic for the routine
     **/
    private Command autoRoutine() {
        return sequential(
                race(
                        waitMs(27000),
                        autoLogic()
                ),
                lazy(() -> follow(follower, robotToPark())),
                instant(() -> follow(follower, preParkToPark()))
        );
    }
}