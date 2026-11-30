package sjf;

/** Owner: Veracruz, Patricia Marie */

public final class SjfProcess {
    private final int pid;
    private final int arrival;
    private final int burst;
    private int firstStart = -1;
    private int completion;

    public SjfProcess(int pid, int arrival, int burst) {
        this.pid = pid;
        this.arrival = arrival;
        this.burst = burst;
    }

    public int getPid() {
        return pid;
    }

    public int getArrival() {
        return arrival;
    }

    public int getBurst() {
        return burst;
    }

    public int getCompletion() {
        return completion;
    }

    public int getTurnaround() {
        return completion - arrival;
    }

    public int getWaiting() {
        return getTurnaround() - burst;
    }

    public int getResponse() {
        return firstStart - arrival;
    }

    SjfProcess copyInputs() {
        return new SjfProcess(pid, arrival, burst);
    }

    void markStart(int time) {
        if (firstStart < 0) {
            firstStart = time;
        }
    }

    void markCompleted(int time) {
        completion = time;
    }
}
