package clook;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Owner: Escaner, Alessandra Loraine */

public final class ClookScheduler {

    public String getName() {
        return "C-LOOK";
    }

    public ClookResult schedule(List<Integer> requests, int initialHead, int diskSize,
                                boolean movingUp) {
        List<Integer> firstSweep = select(requests, initialHead, movingUp, true);
        List<Integer> otherSide = select(requests, initialHead, movingUp, false);
        ClookResult result = new ClookResult(initialHead, requests.size());
        for (int request : firstSweep) {
            result.addStep(request, true, false);
        }
        if (!otherSide.isEmpty()) {
            result.addStep(otherSide.get(0), false, true);
            for (int i = 1; i < otherSide.size(); i++) {
                result.addStep(otherSide.get(i), true, false);
            }
        }
        return result.finish();
    }

    private List<Integer> select(List<Integer> requests, int head, boolean movingUp,
                                 boolean firstSweep) {
        List<Integer> selected = new ArrayList<>();
        for (int request : requests) {
            boolean include;
            if (movingUp) {
                include = firstSweep ? request >= head : request < head;
            } else {
                include = firstSweep ? request <= head : request > head;
            }
            if (include) {
                selected.add(request);
            }
        }
        selected.sort(movingUp ? null : Collections.reverseOrder());
        return selected;
    }
}
