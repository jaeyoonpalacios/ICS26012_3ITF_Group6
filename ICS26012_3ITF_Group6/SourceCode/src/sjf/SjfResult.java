package sjf;

import java.util.List;

/** Owner: Veracruz, Patricia Marie */

public final class SjfResult {

    private final List<SjfProcess> processes;
    private final List<SjfGanttSlice> gantt;
    private final int totalTime;
    private final double averageWaiting;
    private final double averageTurnaround;
    private final double averageResponse;
    private final double utilization;
    private final double throughput;

    SjfResult(List<SjfProcess> processes, List<SjfGanttSlice> gantt) {
        this.processes = processes;
        this.gantt = gantt;
        totalTime = gantt.isEmpty() ? 0 : gantt.get(gantt.size() - 1).getEnd();

        int waiting = 0;
        int turnaround = 0;
        int response = 0;
        int busy = 0;
        for (SjfProcess process : processes) {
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

    public List<SjfProcess> getProcesses() {
        return processes;
    }

    public List<SjfGanttSlice> getGantt() {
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
