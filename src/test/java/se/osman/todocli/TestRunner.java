package se.osman.todocli;

import java.util.ArrayList;
import java.util.List;

/** Runs every test suite and exits with status 1 if any test fails. */
public final class TestRunner {
    private static final List<String> failures = new ArrayList<>();
    private static int passed;

    private TestRunner() {
    }

    /** Runs one named test and records whether it passed. */
    static void check(String name, Assert.Action test) {
        try {
            test.run();
            passed++;
            System.out.println("  PASS " + name);
        } catch (Exception | AssertionError e) {
            failures.add(name + ": " + e);
            System.out.println("  FAIL " + name + " - " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        TaskTest.run();
        TaskRepositoryTest.run();
        TaskServiceTest.run();
        CommandParserTest.run();
        StatsCalculatorTest.run();

        System.out.println();
        System.out.printf("%d passed, %d failed%n", passed, failures.size());
        if (!failures.isEmpty()) {
            failures.forEach(failure -> System.out.println("  " + failure));
            System.exit(1);
        }
    }
}
