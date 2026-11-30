package sjf;

import java.util.ArrayList;
import java.util.List;

/** Owner: Veracruz, Patricia Marie */
public final class SjfScheduler {

    public String getName() {
        return "Shortest Job First (SJF)";
    }

    public SjfResult schedule(List<SjfProcess> input) {
        List<SjfProcess> processes = new ArrayList<>();
        for (SjfProcess process : input) {
            processes.add(process.copyInputs());
        }

        List<SjfProcess> pending = new ArrayList<>(processes);
        SjfGanttRecorder gantt = new SjfGanttRecorder();
        int time = 0;
        while (!pending.isEmpty()) {
            SjfProcess chosen = null;
            int nextArrival = Integer.MAX_VALUE;
            for (SjfProcess process : pending) {
                nextArrival = Math.min(nextArrival, process.getArrival());
                if (process.getArrival() <= time
                        && (chosen == null || ranksBefore(process, chosen))) {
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
        return new SjfResult(processes, gantt.getSlices());
    }

    private boolean ranksBefore(SjfProcess first, SjfProcess second) {
        if (first.getBurst() != second.getBurst()) {
            return first.getBurst() < second.getBurst();
        }
        if (first.getArrival() != second.getArrival()) {
            return first.getArrival() < second.getArrival();
        }
        return first.getPid() < second.getPid();
    }
}
