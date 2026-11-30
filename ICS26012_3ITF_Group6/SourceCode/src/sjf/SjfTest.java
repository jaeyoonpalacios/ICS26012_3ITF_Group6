package sjf;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Owner: Veracruz, Patricia Marie */

public final class SjfTest {

    private static int failures;

    private SjfTest() {
    }

    public static void main(String[] args) {
        SjfScheduler scheduler = new SjfScheduler();
        check("facilitator practice set",
                "Gantt: P4[0-3] P1[3-9] P3[9-16] P2[16-24]\n"
                        + "Completion: P1=9, P2=24, P3=16, P4=3\n"
                        + "Turnaround: P1=9, P2=24, P3=16, P4=3 (average 13.00)\n"
                        + "Waiting: P1=3, P2=16, P3=9, P4=0 (average 7.00)\n"
                        + "Response: P1=3, P2=16, P3=9, P4=0 (average 7.00)\n"
                        + "CPU utilization = 100.00%\n"
                        + "Throughput = 0.1667 processes per time unit",
                describePracticeResult(scheduler.schedule(processes(
                        new int[][]{{1, 0, 6}, {2, 0, 8}, {3, 0, 7}, {4, 0, 3}}))));
        check("classic", "P1[0-8] P2[8-12] P4[12-17] P3[17-26]"
                        + "|1:8:8:0:0,2:12:11:7:7,3:26:24:15:15,4:17:14:9:9"
                        + "|7.75|14.25|7.75|100.00|0.1538",
                describe(scheduler.schedule(processes(
                        new int[][]{{1, 0, 8}, {2, 1, 4}, {3, 2, 9}, {4, 3, 5}}))));
        check("idle and burst/PID tie", "Idle[0-3] P1[3-5] P2[5-7] Idle[7-10] P3[10-11]"
                        + "|2:7:4:2:2,1:5:2:0:0,3:11:1:0:0"
                        + "|0.67|2.33|0.67|45.45|0.2727",
                describe(scheduler.schedule(processes(
                        new int[][]{{2, 3, 2}, {1, 3, 2}, {3, 10, 1}}))));
        check("single process after idle", "Idle[0-5] P7[5-8]|7:8:3:0:0"
                        + "|0.00|3.00|0.00|37.50|0.1250",
                describe(scheduler.schedule(processes(new int[][]{{7, 5, 3}}))));
        System.out.println("Failures: " + failures);
        if (failures != 0) {
            System.exit(1);
        }
    }

    private static List<SjfProcess> processes(int[][] rows) {
        List<SjfProcess> result = new ArrayList<>();
        for (int[] row : rows) {
            result.add(new SjfProcess(row[0], row[1], row[2]));
        }
        return result;
    }

    private static String describe(SjfResult result) {
        StringBuilder gantt = new StringBuilder();
        for (SjfGanttSlice slice : result.getGantt()) {
            if (gantt.length() > 0) {
                gantt.append(' ');
            }
            gantt.append(slice.isIdle() ? "Idle" : "P" + slice.getPid())
                    .append('[').append(slice.getStart()).append('-').append(slice.getEnd()).append(']');
        }
        StringBuilder processMetrics = new StringBuilder();
        for (SjfProcess process : result.getProcesses()) {
            if (processMetrics.length() > 0) {
                processMetrics.append(',');
            }
            processMetrics.append(process.getPid()).append(':')
                    .append(process.getCompletion()).append(':')
                    .append(process.getTurnaround()).append(':')
                    .append(process.getWaiting()).append(':')
                    .append(process.getResponse());
        }
        return gantt + "|" + processMetrics + "|"
                + String.format(Locale.ROOT, "%.2f|%.2f|%.2f|%.2f|%.4f",
                result.getAverageWaiting(), result.getAverageTurnaround(),
                result.getAverageResponse(), result.getUtilization(), result.getThroughput());
    }

    private static String describePracticeResult(SjfResult result) {
        StringBuilder gantt = new StringBuilder();
        for (SjfGanttSlice slice : result.getGantt()) {
            if (gantt.length() > 0) {
                gantt.append(' ');
            }
            gantt.append(slice.isIdle() ? "Idle" : "P" + slice.getPid())
                    .append('[').append(slice.getStart()).append('-').append(slice.getEnd()).append(']');
        }

        StringBuilder completion = new StringBuilder("Completion: ");
        StringBuilder turnaround = new StringBuilder("Turnaround: ");
        StringBuilder waiting = new StringBuilder("Waiting: ");
        StringBuilder response = new StringBuilder("Response: ");
        for (SjfProcess process : result.getProcesses()) {
            if (completion.length() > "Completion: ".length()) {
                completion.append(", ");
                turnaround.append(", ");
                waiting.append(", ");
                response.append(", ");
            }
            completion.append('P').append(process.getPid()).append('=').append(process.getCompletion());
            turnaround.append('P').append(process.getPid()).append('=').append(process.getTurnaround());
            waiting.append('P').append(process.getPid()).append('=').append(process.getWaiting());
            response.append('P').append(process.getPid()).append('=').append(process.getResponse());
        }

        turnaround.append(String.format(Locale.ROOT, " (average %.2f)", result.getAverageTurnaround()));
        waiting.append(String.format(Locale.ROOT, " (average %.2f)", result.getAverageWaiting()));
        response.append(String.format(Locale.ROOT, " (average %.2f)", result.getAverageResponse()));
        return "Gantt: " + gantt + "\n"
                + completion + "\n"
                + turnaround + "\n"
                + waiting + "\n"
                + response + "\n"
                + String.format(Locale.ROOT, "CPU utilization = %.2f%%\n"
                        + "Throughput = %.4f processes per time unit",
                        result.getUtilization(), result.getThroughput());
    }

    private static void check(String name, String expected, String actual) {
        boolean passed = expected.equals(actual);
        System.out.println((passed ? "PASS " : "FAIL ") + name);
        System.out.println("  expected: " + expected);
        System.out.println("  actual:   " + actual);
        if (!passed) {
            failures++;
        }
    }
}
