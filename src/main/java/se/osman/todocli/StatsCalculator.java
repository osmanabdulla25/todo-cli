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

    public Stats calculate(List<Task> tasks, LocalDate today) {
        int completed = 0;
        int overdue = 0;
        for (Task task : tasks) {
            if (task.isDone()) {
                completed++;
            } else if (task.isOverdue(today)) {
                overdue++;
            }
        }
        return new Stats(tasks.size(), completed, overdue);
    }

    /** Counts open tasks per priority. Every priority is present in the result, possibly with 0. */
    public Map<Priority, Integer> openByPriority(List<Task> tasks) {
        Map<Priority, Integer> counts = new EnumMap<>(Priority.class);
        for (Priority priority : Priority.values()) {
            counts.put(priority, 0);
        }
        for (Task task : tasks) {
            if (!task.isDone()) {
                counts.merge(task.getPriority(), 1, Integer::sum);
            }
        }
        return counts;
    }
}
