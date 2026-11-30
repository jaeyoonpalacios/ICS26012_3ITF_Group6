package clook;

import java.util.ArrayList;
import java.util.List;

/** Owner: Escaner, Alessandra Loraine */

public final class ClookResult {

    private final int initialHead;
    private final int requestCount;
    private final List<ClookStep> steps = new ArrayList<>();
    private int position;
    private int totalMovement;
    private double averageSeek;

    ClookResult(int initialHead, int requestCount) {
        this.initialHead = initialHead;
        this.requestCount = requestCount;
        position = initialHead;
    }

    void addStep(int cylinder, boolean serviced, boolean jump) {
        steps.add(new ClookStep(position, cylinder, serviced, jump));
        totalMovement += Math.abs(cylinder - position);
        position = cylinder;
    }

    ClookResult finish() {
        averageSeek = requestCount == 0 ? 0.0 : (double) totalMovement / requestCount;
        return this;
    }

    public int getInitialHead() {
        return initialHead;
    }

    public List<ClookStep> getSteps() {
        return steps;
    }

    public int getTotalMovement() {
        return totalMovement;
    }

    public double getAverageSeek() {
        return averageSeek;
    }

    public List<Integer> getPath() {
        List<Integer> path = new ArrayList<>();
        path.add(initialHead);
        for (ClookStep step : steps) {
            path.add(step.getTo());
        }
        return path;
    }
}
