package sjf;

/** Owner: Veracruz, Patricia Marie */

public final class SjfGanttSlice {
    public static final int IDLE = 0;
    private final int pid;
    private final int start;
    private final int end;

    public SjfGanttSlice(int pid, int start, int end) {
        this.pid = pid;
        this.start = start;
        this.end = end;
    }

    public int getPid() {
        return pid;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public boolean isIdle() {
        return pid == IDLE;
    }
}
