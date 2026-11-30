package clook;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Owner: Escaner, Alessandra Loraine */

public final class ClookTest {

    private static int failures;

    private ClookTest() {
    }

    public static void main(String[] args) {
        ClookScheduler scheduler = new ClookScheduler();
        List<Integer> classic = Arrays.asList(98, 183, 37, 122, 14, 124, 65, 67);
        String expectedPracticeSet = String.join("\n",
                "Seek sequence: 53 -> 65 -> 67 -> 98 -> 122 -> 124 -> 183 -> 14 -> 37",
                "Head movement per step:",
                "53 -> 65 = 12",
                "65 -> 67 = 2",
                "67 -> 98 = 31",
                "98 -> 122 = 24",
                "122 -> 124 = 2",
                "124 -> 183 = 59",
                "183 -> 14 = 169 (return jump, counted; no request served)",
                "14 -> 37 = 23",
                "Total head movement = 322 cylinders",
                "Average seek distance = 322 / 8 = 40.25 cylinders per request",
                "Head path graph: 53 -> 65 -> 67 -> 98 -> 122 -> 124 -> 183 -> 14 -> 37",
                "Graph return jump: 183 -> 14 (dashed red)");
        check("facilitator practice set", expectedPracticeSet,
                describePracticeSet(scheduler.schedule(classic, 53, 200, true), classic.size()));
        check("classic downward", "[53, 37, 14, 183, 124, 122, 98, 67, 65]|326|40.75"
                        + "|[16, 23, 169, 59, 2, 24, 31, 2]|[14->183]",
                describe(scheduler.schedule(classic, 53, 200, false)));
        check("duplicates and head boundary", "[0, 0, 0, 50, 199]|199|49.75"
                        + "|[0, 0, 50, 149]|[]",
                describe(scheduler.schedule(Arrays.asList(0, 0, 199, 50), 0, 200, true)));
        check("request at initial head", "[50, 50, 80]|30|15.00|[0, 30]|[]",
                describe(scheduler.schedule(Arrays.asList(50, 80), 50, 200, true)));
        System.out.println("Failures: " + failures);
        if (failures != 0) {
            System.exit(1);
        }
    }

    private static String describe(ClookResult result) {
        List<Integer> movements = result.getSteps().stream()
                .map(step -> step.getMovement()).collect(Collectors.toList());
        List<String> jumps = result.getSteps().stream().filter(ClookStep::isJump)
                .map(step -> step.getFrom() + "->" + step.getTo()).collect(Collectors.toList());
        return result.getPath() + "|" + result.getTotalMovement() + "|"
                + String.format(Locale.ROOT, "%.2f", result.getAverageSeek())
                + "|" + movements + "|" + jumps;
    }

    private static String describePracticeSet(ClookResult result, int requestCount) {
        List<Integer> path = result.getPath();
        String pathText = path.stream().map(String::valueOf).collect(Collectors.joining(" -> "));
        List<String> lines = new java.util.ArrayList<>();
        lines.add("Seek sequence: " + pathText);
        lines.add("Head movement per step:");
        for (ClookStep step : result.getSteps()) {
            String movement = step.getFrom() + " -> " + step.getTo() + " = " + step.getMovement();
            if (step.isJump()) {
                movement += step.isServiced()
                        ? " (return jump, counted; request served)"
                        : " (return jump, counted; no request served)";
            }
            lines.add(movement);
        }
        lines.add("Total head movement = " + result.getTotalMovement() + " cylinders");
        lines.add("Average seek distance = " + result.getTotalMovement() + " / " + requestCount
                + " = " + String.format(Locale.ROOT, "%.2f", result.getAverageSeek())
                + " cylinders per request");
        lines.add("Head path graph: " + pathText);
        result.getSteps().stream().filter(ClookStep::isJump).findFirst().ifPresent(step ->
                lines.add("Graph return jump: " + step.getFrom() + " -> " + step.getTo()
                        + " (dashed red)"));
        return String.join("\n", lines);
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
