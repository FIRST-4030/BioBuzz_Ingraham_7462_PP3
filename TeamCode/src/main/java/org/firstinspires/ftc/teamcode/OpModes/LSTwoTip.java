package org.firstinspires.ftc.teamcode.OpModes;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.lazy;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.BiobuzzLimelight;
import org.firstinspires.ftc.teamcode.BiobuzzShooter;
import org.firstinspires.ftc.teamcode.Collector;
import org.firstinspires.ftc.teamcode.ControlHub;
import org.firstinspires.ftc.teamcode.Limelight;
import org.firstinspires.ftc.teamcode.Poses;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.Arrays;
import java.util.function.BooleanSupplier;

@Autonomous(name = "Left Side Park")
public class LSTwoTip extends OpMode {
    //Components and stuff
    ControlHub controlHub;
    private Follower follower;
    private Collector collector;
    private BiobuzzShooter shooter;
    private BiobuzzLimelight limelight;

    //bank of poses
    Poses poses = new Poses();

    //Path methods
    private Path startToShoot() {
        return line(poses.startPosLeft, poses.shootPosLeft).linear(poses.startPosLeft, poses.shootPosLeft);
    }

    private Path collectToShoot() {
        return line(poses.collectPosLeft, poses.shootPosLeft).linear(poses.collectPosLeft, poses.shootPosLeft);
    }

    private Path shootToPreCollect() {
        return line(poses.shootPosLeft, poses.preCollectPoseLeft).facingPoint(poses.collectPosLeft);
    }

    private Path preCollectToCollect() {
        return line(poses.preCollectPoseLeft, poses.collectPosLeft).facingPoint(poses.of(0, 13)).with(Constants.foresightConfig.maxPathSpeed.at(0.1));
    }

    private Path checkToOppositeSide(){
        return curve(poses.hiveCheckPos, poses.oppShootContPos, poses.oppositeSideShootPosLeft).facingPoint(poses.of(0,0));
    }

    private  Path oppositeSideToShoot (){
        return line(poses.oppositeSideShootPosLeft, poses.of(poses.oppositeSideShootPosLeft.x()+5, poses.oppositeSideShootPosLeft.y()+8)).facingPoint(poses.downHivePos);
    }

    private Path collectToCheck() {
        return line(poses.collectPosLeft, poses.hiveCheckPos).facingPoint(poses.upHivePos);
    }

    private Path checkToShoot() {
        return line(poses.hiveCheckPos, poses.shootPosLeft).linear(poses.hiveCheckPos, poses.shootPosLeft);
    }

    private Path robotToPark() {
        Pose currentPose = follower.pose();
        return curve(currentPose, poses.of(24, 24), poses.parkPosLeft).linear(currentPose, poses.parkPosLeft);
    }
    private Path oppositeSideShootToFlower(){
        return line(poses.oppositeSideShootPosLeft, poses.oppositeSideFlower).linear(poses.oppositeSideShootPosLeft, poses.oppositeSideFlower);
    }
    private Path oppositeSideFlowerToShoot(){
        return line(poses.oppositeSideFlower, poses.oppositeSideShootPosLeft).linear(poses.oppositeSideFlower, poses.oppositeSideShootPosLeft);
    }

    /**
     * Set stuff up
     **/
    @Override
    public void init() {
        //initialize components
        controlHub = new ControlHub(hardwareMap);
        collector = new Collector(hardwareMap);
        Limelight ll = new Limelight(hardwareMap);
        limelight = new BiobuzzLimelight(hardwareMap);
        shooter = new BiobuzzShooter(hardwareMap, ll);

        //April tag pipeline
        limelight.setPipeline(2);

        //Reset movements
        Scheduler.reset();
        follower = controlHub.createRobotSpecificFollower();

        //sets pose to "start"
        follower.setPose(poses.startPosLeft);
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
     * Runs every something frame?
     **/
    @Override
    public void loop() {
        shooter.overridePower();
        collector.setCollector();
        limelight.update();
        Scheduler.execute();
        follower.update();
        telemetry.addData("can see starting up", limelight.canSeeTagWithID(BiobuzzLimelight.tagIDs.STARTING_UP));
        telemetry.addData("can see RedAud", limelight.canSeeTagWithID(BiobuzzLimelight.tagIDs.RED_AUDIENCE));
        telemetry.addData("can see RED", limelight.canSeeTagWithID(BiobuzzLimelight.tagIDs.RED));
        telemetry.addData("can see BLLUE", limelight.canSeeTagWithID(BiobuzzLimelight.tagIDs.BLUE));
        telemetry.addData("tags", Arrays.toString(limelight.getCorrespondingIDs(BiobuzzLimelight.tagIDs.RED_SCORING)));
        telemetry.addData("tags", Arrays.toString(limelight.getCorrespondingIDs(BiobuzzLimelight.tagIDs.RED_AUDIENCE)));
        telemetry.addData("tags", Arrays.toString(limelight.getCorrespondingIDs(BiobuzzLimelight.tagIDs.BLUE_SCORING)));
        telemetry.addData("tags", Arrays.toString(limelight.getCorrespondingIDs(BiobuzzLimelight.tagIDs.BLUE_AUDIENCE)));
        telemetry.addData("seen tags", limelight.getSeenIDs().toString());

    }

    public BooleanSupplier isAtVelocity = () -> shooter.atSpeed();

    /**
     * logic for shooting
     *
     * @return a sequential well well well
     */
    private Command shoot(BiobuzzLimelight.tagIDs tagsToLookFor, int backSpinTargetVelo, int targetVelo){
        return sequential(
            instant(()->{
                shooter.setShooterServos(false);
                shooter.resetTargetVelocity();
                collector.setCollectorSpeed(Collector.CollectorMode.COLLECT);
                shooter.setBackSpinTargetVelocity(backSpinTargetVelo);
                shooter.setTargetVelocity(targetVelo);
            }),
            waitUntil(() -> limelight.canSeeTagWithID(tagsToLookFor)),
            lazy(() -> waitUntil(isAtVelocity)),
            waitMs(1000),

            instant(() -> shooter.setShooterServos(true)),
            waitMs(3500)
        );
    }

    /**
     * The sequential which contains wanted movements
     *
     * @return sequential with wanted movements
     */
    private Command autoLogic() {
        return sequential(
                instant(() -> {
                    collector.setCollectorSpeed(Collector.CollectorMode.COLLECT);
                    shooter.setShooterServos(false);
                }),
                follow(follower, startToShoot()),
                instant(()-> schedule(shoot(BiobuzzLimelight.tagIDs.STARTING_UP, 1800, -1650))),
                waitMs(2500),
                instant(() -> collector.setCollectorSpeed(Collector.CollectorMode.REVERSED)),
                follow(follower, shootToPreCollect()),
                instant(()->shooter.setShooterServos(false)),
                instant(() -> collector.setCollectorSpeed(Collector.CollectorMode.COLLECT)),
                follow(follower, preCollectToCollect()),
                waitMs(100),
                instant(()-> collector.setCollectorSpeed(Collector.CollectorMode.IDLE)),
                follow(follower , collectToCheck()),
                lazy(()-> {
                    if (limelight.canSeeTagWithID(BiobuzzLimelight.tagIDs.STARTING_UP)) {
                        return  sequential(
                                follow(follower, checkToShoot()),
                                instant(() -> collector.setCollectorSpeed(Collector.CollectorMode.COLLECT)),
                                instant(()->schedule(shoot(BiobuzzLimelight.tagIDs.STARTING_UP, 1800, -1650))),
                                waitMs(2500)
                        );
                    } else {
                        return sequential(
                                follow(follower, checkToOppositeSide()),
                                follow(follower, oppositeSideToShoot()),
                                instant(() -> collector.setCollectorSpeed(Collector.CollectorMode.COLLECT)),
                                instant(()->schedule(shoot(BiobuzzLimelight.tagIDs.STARTING_DOWN, 1801, -1700))),
                                waitMs(3000),
                                follow(follower, oppositeSideShootToFlower()),
                                //collect
                                follow(follower, oppositeSideFlowerToShoot()),
                                instant(() -> schedule(shoot(BiobuzzLimelight.tagIDs.STARTING_DOWN, 1801, -1700)))

                        );
                    }
                })
        );
    }


    /**
     * Contains the logic for parking automatically
     * Important Lambdas:   deadline runs two or more processes in parallel and stops all processes once one finishes
     * lazy doesn't finalize when the code runs instead it finalizes it values when it's ran
     *
     * @return returns a sequential containing logic for the routine
     **/
    private Command autoRoutine() {
        return sequential(
                instant(() -> {
                    collector.setCollectorSpeed(Collector.CollectorMode.COLLECT);
                    shooter.setShooterServos(false);
                }),
                follow(follower, startToShoot()),
                deadline(
                        waitMs(20000),
                        autoLogic()
                ),
                lazy(() -> follow(follower, robotToPark()))
        );
    }
}