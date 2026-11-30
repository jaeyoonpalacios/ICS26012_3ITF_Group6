package fcfs;

import java.util.List;

/** Owner: Calanoc, Maryrose Meagan */

public final class FcfsResult {

    private final List<FcfsProcess> processes;
    private final List<FcfsGanttSlice> gantt;
    private final int totalTime;
    private final double averageWaiting;
    private final double averageTurnaround;
    private final double averageResponse;
    private final double utilization;
    private final double throughput;

    FcfsResult(List<FcfsProcess> processes, List<FcfsGanttSlice> gantt) {
        this.processes = processes;
        this.gantt = gantt;
        totalTime = gantt.isEmpty() ? 0 : gantt.get(gantt.size() - 1).getEnd();

        int waiting = 0;
        int turnaround = 0;
        int response = 0;
        int busy = 0;
        for (FcfsProcess process : processes) {
            waiting += process.getWaiting();
            turnaround += process.getTurnaround();
            response += process.getResponse();
            busy += process.getBurst();
        }
        int count = processes.size();
        averageWaiting = count == 0 ? 0.0 : (double) waiting / count;
        averageTurnaround = count == 0 ? 0.0 : (double) turnaround / count;
        averageResponse = count == 0 ? 0.0 : (double) response / count;
        utilization = totalTime == 0 ? 0.0 : (double) busy / totalTime * 100.0;
        throughput = totalTime == 0 ? 0.0 : (double) count / totalTime;
    }

    public List<FcfsProcess> getProcesses() {
        return processes;
    }

    public List<FcfsGanttSlice> getGantt() {
        return gantt;
    }

    public int getTotalTime() {
        return totalTime;
    }

    public double getAverageWaiting() {
        return averageWaiting;
    }

    public double getAverageTurnaround() {
        return averageTurnaround;
    }

    public double getAverageResponse() {
        return averageResponse;
    }

    public double getUtilization() {
        return utilization;
    }

    public double getThroughput() {
        return throughput;
    }
}
