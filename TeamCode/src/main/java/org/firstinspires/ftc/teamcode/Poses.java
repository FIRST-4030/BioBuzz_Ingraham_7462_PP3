package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;

public class Poses {
    private final double FORWARD = 90;
    private final double ROBOT_SIZE = 16;
    //constructor and other important stuff
    private final PoseFactory poseFactory = PoseFactory.degrees();
    public Poses(){}

    //universal
    public final Pose middle = poseFactory.of(72, 72, FORWARD);
    public final Pose downHivePos = poseFactory.of(62, 85, FORWARD);
    public final Pose upHivePos = poseFactory.of(68, 50, FORWARD);

    //left side park
    public final Pose startPosLeft = poseFactory.of(62, 12, FORWARD);
    public final Pose shootPosLeft = poseFactory.of(58, 23, FORWARD);
    public final Pose oppositeSideShootPosLeft = poseFactory.of(30, 120, 55);

    public final Pose collectControlPosLeft = poseFactory.of(35, 10 , FORWARD);
    public final Pose collectPosLeft = poseFactory.of(12, 12, FORWARD);

    public final Pose oppShootContPos = poseFactory.of(20, 90 , FORWARD + 180);
    public final Pose parkPosLeft = poseFactory.of(13, 94, FORWARD);

    public final Pose preCollectPoseLeft = poseFactory.of(30, 12, FORWARD);
    public final Pose hiveCheckPos = poseFactory.of(28, 23, FORWARD);
    public final Pose oppositeSideFlower = poseFactory.of(43, 137 - ROBOT_SIZE, FORWARD);


    //worst case
    public final Pose parkNoHeading = poseFactory.of(9, 94, FORWARD);
    public final Pose zero = poseFactory.of(0,0, FORWARD);

    //right side park
    public final Pose startPosRight = poseFactory.of(78, 9, FORWARD);
    public final Pose shootPosRight = poseFactory.of(83, 27, FORWARD);
    public final Pose preParkPosRight = poseFactory.of(144 - ROBOT_SIZE, ROBOT_SIZE + 4, FORWARD);
    public final Pose parkPosRight = poseFactory.of(120, 30, 135);





    //Useful methods

    public Pose of (double x, double y, double heading) {
        return poseFactory.of(x, y, heading);
    }

    public Pose of (double x, double y) {
        return poseFactory.of(x, y, FORWARD);
    }

}
