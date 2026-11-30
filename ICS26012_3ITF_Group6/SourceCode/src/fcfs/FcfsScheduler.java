package fcfs;

import java.util.ArrayList;
import java.util.List;

/** Owner: Calanoc, Maryrose Meagan */

public final class FcfsScheduler {

    public String getName() {
        return "First-Come First-Served (FCFS)";
    }

    public FcfsResult schedule(List<FcfsProcess> input) {
        List<FcfsProcess> processes = new ArrayList<>();
        for (FcfsProcess process : input) {
            processes.add(process.copyInputs());
        }

        List<FcfsProcess> pending = new ArrayList<>(processes);
        FcfsGanttRecorder gantt = new FcfsGanttRecorder();
        int time = 0;
        while (!pending.isEmpty()) {
            FcfsProcess chosen = null;
            int nextArrival = Integer.MAX_VALUE;
            for (FcfsProcess process : pending) {
                nextArrival = Math.min(nextArrival, process.getArrival());
                if (process.getArrival() <= time
                        && (chosen == null || process.getArrival() < chosen.getArrival()
                        || (process.getArrival() == chosen.getArrival()
                        && process.getPid() < chosen.getPid()))) {
                    chosen = process;
                }
            }

            if (chosen == null) {
                gantt.addIdle(time, nextArrival);
                time = nextArrival;
                continue;
            }

            chosen.markStart(time);
            gantt.add(chosen.getPid(), time, time + chosen.getBurst());
            time += chosen.getBurst();
            chosen.markCompleted(time);
            pending.remove(chosen);
        }
        return new FcfsResult(processes, gantt.getSlices());
    }
}
