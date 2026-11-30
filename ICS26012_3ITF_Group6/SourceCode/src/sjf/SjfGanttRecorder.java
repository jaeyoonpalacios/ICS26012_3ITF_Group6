package sjf;

import java.util.ArrayList;
import java.util.List;

/** Owner: Veracruz, Patricia Marie */

final class SjfGanttRecorder {
    private final List<SjfGanttSlice> slices = new ArrayList<>();

    void add(int pid, int start, int end) {
        if (!slices.isEmpty()) {
            SjfGanttSlice last = slices.get(slices.size() - 1);
            if (last.getPid() == pid && last.getEnd() == start) {
                slices.set(slices.size() - 1,
                        new SjfGanttSlice(pid, last.getStart(), end));
                return;
            }
        }
        slices.add(new SjfGanttSlice(pid, start, end));
    }

    void addIdle(int start, int end) {
        add(SjfGanttSlice.IDLE, start, end);
    }

    List<SjfGanttSlice> getSlices() {
        return slices;
    }
}
