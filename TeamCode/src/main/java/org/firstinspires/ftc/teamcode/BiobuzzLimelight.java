package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.generalUtilities.Blackboard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

public class BiobuzzLimelight {
    public enum tagIDs {
        RED_SCORING,
        RED_AUDIENCE,
        BLUE_SCORING,
        BLUE_AUDIENCE,
        RED,
        BLUE,
        STARTING_UP,
        STARTING_DOWN

    }

    private final int[] Blue_Scoring_IDs = {38, 39, 40, 41};
    private final int[] Blue_Audience_IDs = {42, 43, 44, 45};
    private final int[] Red_Audience_IDs = {30, 31, 32, 33};
    private final int[] Red_Scoring_IDs = {34, 35, 36, 37};
    private final int[] RED = {30, 31, 32, 33, 34, 35, 36, 37};
    private final int[] BLUE = {38, 39, 40, 41, 42, 43, 44, 45};
    private final int[] STARTING_UP = {30, 31, 32, 33, 38, 39, 40, 41};
    private final int[] STARTING_DOWN = {34, 35, 36, 37, 42, 43, 44, 45};

    private final Limelight3A limelight3A;
    private LLResult latestResult;
    private LLStatus Status;

    public BiobuzzLimelight(HardwareMap hardwareMap) {
        limelight3A = hardwareMap.get(Limelight3A.class, "limelight");
        limelight3A.setPollRateHz(100);
        limelight3A.start();
    }

    public void update() {
        latestResult = limelight3A.getLatestResult();
        Status = limelight3A.getStatus();
    }

    public void autoSetPipeline(){
        if (Blackboard.Alliance.RED == Blackboard.getAlliance()) setPipeline(0);
        else if (Blackboard.Alliance.BLUE == Blackboard.getAlliance()) setPipeline(1);
        else setPipeline(2);
    }

    public void setPipeline(int pipeline) {
        limelight3A.pipelineSwitch(pipeline);
    }

    public boolean isRunning() {
        return limelight3A.isRunning();
    }

    public boolean isWorking() {
        return isWorking();
    }

    public boolean canSeeTagWithID(int[] tagIDs) {
        List<LLResultTypes.FiducialResult> seenTags = latestResult.getFiducialResults();
        for (LLResultTypes.FiducialResult seenTag : seenTags) {
            for (int id : tagIDs) {
                if (id == seenTag.getFiducialId()) return true;
            }
        }
        return false;
    }

    public boolean canSeeTagWithID(int tagID) {
        List<LLResultTypes.FiducialResult> seenTags = latestResult.getFiducialResults();
        for (LLResultTypes.FiducialResult seenTag : seenTags) {
            if (seenTag.getFiducialId() == tagID) return true;
        }
        return false;
    }

    public boolean canSeeTagWithID(tagIDs tagType) {
        List<LLResultTypes.FiducialResult> seenTags = latestResult.getFiducialResults();
        int[] tagIDs = getCorrespondingIDs(tagType);
        for (LLResultTypes.FiducialResult seenTag : seenTags) {
            for (int tagID : tagIDs)
                if (seenTag.getFiducialId() == tagID) return true;
        }
        return false;
    }

    public boolean canSeeAllTagsWithIDs(tagIDs tagType){
        boolean hasSeenID = false;
        List<LLResultTypes.FiducialResult> seenTags = latestResult.getFiducialResults();
        int[] tagIDs = getCorrespondingIDs(tagType);
        for (int tag: tagIDs){
            for(LLResultTypes.FiducialResult seenTag: seenTags){
                if (seenTag.getFiducialId() == tag) {
                    hasSeenID = true;
                    break;
                }
            }
            if (!hasSeenID) return false;
            hasSeenID = false;
        }
        return true;
    }

    public double getXError() {
        return latestResult.getTx();
    }

    public double getYError() {
        return latestResult.getTy();
    }

    public double getTa() {
        return latestResult.getTa();
    }

    public int[] getCorrespondingIDs(tagIDs tagID) {
        switch (tagID) {
            case BLUE_AUDIENCE:
                return Blue_Audience_IDs;
            case BLUE_SCORING:
                return Blue_Scoring_IDs;
            case RED_AUDIENCE:
                return Red_Audience_IDs;
            case RED_SCORING:
                return Red_Scoring_IDs;
            case BLUE:
                return BLUE;
            case RED:
                return RED;
            case STARTING_UP:
                return STARTING_UP;
            case STARTING_DOWN:
                return STARTING_DOWN;
        }
        return new int[] {0};
    }

    public String getSeenIDs(){
        List<Integer> ids = new ArrayList<>();
        List<LLResultTypes.FiducialResult> seenTags = latestResult.getFiducialResults();
        for (LLResultTypes.FiducialResult tag: seenTags){
            ids.add(tag.getFiducialId());
        }
        return ids.toString();
    }
}