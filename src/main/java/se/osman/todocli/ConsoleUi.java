package se.osman.todocli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Console front end: parses input lines, delegates to {@link TaskService}
 * and prints the results.
 */
public class ConsoleUi {
    private final TaskService service;
    private final TaskRepository repository;
    private final Path dataFile;
    private final PrintStream out;
    private final CommandParser parser = new CommandParser();
    private final StatsCalculator statsCalculator = new StatsCalculator();

    public ConsoleUi(TaskService service, TaskRepository repository, Path dataFile, PrintStream out) {
        this.service = service;
        this.repository = repository;
        this.dataFile = dataFile;
        this.out = out;
    }

    /** Formats a task as one line, e.g. {@code "  3 [x] H  Buy milk (due 2026-06-10) #home"}. */
    String format(Task task) {
        StringBuilder sb = new StringBuilder(String.format("%3d [%s] %s  %s",
                task.getId(), task.isDone() ? "x" : " ", task.getPriority().symbol(), task.getTitle()));
        if (task.getDueDate() != null) {
            sb.append(" (due ").append(task.getDueDate()).append(')');
            if (task.isOverdue(service.today())) {
                sb.append(" OVERDUE");
            }
        }
        for (String tag : task.getTags()) {
            sb.append(" #").append(tag);
        }
        return sb.toString();
    }

    private void printTasks(List<Task> tasks) {
        if (tasks.isEmpty()) {
            out.println("No tasks.");
            return;
        }
        tasks.forEach(task -> out.println(format(task)));
    }
}
