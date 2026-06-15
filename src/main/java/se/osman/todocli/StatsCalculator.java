package se.osman.todocli;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Calculates simple statistics over a list of tasks. */
public class StatsCalculator {

    /** Snapshot of task statistics at a given date. */
    public record Stats(int total, int completed, int overdue) {

        public int open() {
            return total - completed;
        }

        /** Share of completed tasks in percent (0-100). Returns 0 when there are no tasks. */
        public double completedPercent() {
            return total == 0 ? 0.0 : completed * 100.0 / total;
        }
    }
}
