package fcfs;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Owner: Calanoc, Maryrose Meagan */

public final class FcfsTest {

    private static int failures;

    private FcfsTest() {
    }

    public static void main(String[] args) {
        FcfsScheduler scheduler = new FcfsScheduler();
        check("facilitator practice set",
                "Gantt: P3[0-3] Idle[3-4] P1[4-9] P5[9-13] P2[13-17] P4[17-19]\n"
                        + "Completion: P1=9, P2=17, P3=3, P4=19, P5=13\n"
                        + "Turnaround: P1=5, P2=11, P3=3, P4=13, P5=8 (average 8.00)\n"
                        + "Waiting: P1=0, P2=7, P3=0, P4=11, P5=4 (average 4.40)\n"
                        + "Response: P1=0, P2=7, P3=0, P4=11, P5=4 (average 4.40)\n"
                        + "CPU utilization = 94.74%\n"
                        + "Throughput = 0.2632 processes per time unit",
                describe(scheduler.schedule(processes(
                        new int[][]{{1, 4, 5}, {2, 6, 4}, {3, 0, 3},
                                {4, 6, 2}, {5, 5, 4}}))));
        System.out.println("Failures: " + failures);
        if (failures != 0) {
            System.exit(1);
        }
    }

    private static List<FcfsProcess> processes(int[][] rows) {
        List<FcfsProcess> result = new ArrayList<>();
        for (int[] row : rows) {
            result.add(new FcfsProcess(row[0], row[1], row[2]));
        }
        return result;
    }

    private static String describe(FcfsResult result) {
        StringBuilder gantt = new StringBuilder();
        for (FcfsGanttSlice slice : result.getGantt()) {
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
        for (FcfsProcess process : result.getProcesses()) {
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
