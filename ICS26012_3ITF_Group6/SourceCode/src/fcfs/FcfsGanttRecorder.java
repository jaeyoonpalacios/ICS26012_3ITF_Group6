package fcfs;

import java.util.ArrayList;
import java.util.List;

/** Owner: Calanoc, Maryrose Meagan */

final class FcfsGanttRecorder {
    private final List<FcfsGanttSlice> slices = new ArrayList<>();

    void add(int pid, int start, int end) {
        if (!slices.isEmpty()) {
            FcfsGanttSlice last = slices.get(slices.size() - 1);
            if (last.getPid() == pid && last.getEnd() == start) {
                slices.set(slices.size() - 1,
                        new FcfsGanttSlice(pid, last.getStart(), end));
                return;
            }
        }
        slices.add(new FcfsGanttSlice(pid, start, end));
    }

    void addIdle(int start, int end) {
        add(FcfsGanttSlice.IDLE, start, end);
    }

    List<FcfsGanttSlice> getSlices() {
        return slices;
    }
}
