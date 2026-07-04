package se.osman.todocli;

import static se.osman.todocli.Assert.assertEquals;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

class StatsCalculatorTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 6, 1);
    private static final StatsCalculator CALCULATOR = new StatsCalculator();

    static void calculatesCompletedAndOverdue() {
        Task done = new Task(1, "Done", Priority.LOW);
        done.markDone();
        Task late = new Task(2, "Late", Priority.HIGH);
        late.setDueDate(TODAY.minusDays(1));
        Task open = new Task(3, "Open", Priority.HIGH);
        Task future = new Task(4, "Future", Priority.MEDIUM);
        future.setDueDate(TODAY.plusDays(5));

        List<Task> tasks = List.of(done, late, open, future);
        StatsCalculator.Stats stats = CALCULATOR.calculate(tasks, TODAY);
        assertEquals(4, stats.total());
        assertEquals(1, stats.completed());
        assertEquals(3, stats.open());
        assertEquals(1, stats.overdue());
        assertEquals(25.0, stats.completedPercent());
        assertEquals(Map.of(Priority.LOW, 0, Priority.MEDIUM, 1, Priority.HIGH, 2),
                CALCULATOR.openByPriority(tasks));
    }

    static void emptyListGivesZeroPercent() {
        StatsCalculator.Stats stats = CALCULATOR.calculate(List.of(), TODAY);
        assertEquals(0, stats.total());
        assertEquals(0.0, stats.completedPercent());
    }

    static void run() {
        System.out.println("StatsCalculatorTest");
        TestRunner.check("completed and overdue counts", StatsCalculatorTest::calculatesCompletedAndOverdue);
        TestRunner.check("empty list gives zero percent", StatsCalculatorTest::emptyListGivesZeroPercent);
    }
}
