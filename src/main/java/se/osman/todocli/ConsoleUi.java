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

    private void handleAdd(Command command) {
        String title = command.argsAsText();
        if (title.isBlank()) {
            throw new CommandParseException("Missing title, e.g. add \"Buy milk\"");
        }
        Priority priority = command.option("priority").map(Priority::parse).orElse(Priority.MEDIUM);
        LocalDate due = command.option("due").map(CommandParser::parseDate).orElse(null);
        Task task = service.add(title, priority, due, command.tags());
        out.println("Added task " + task.getId() + ": " + task.getTitle());
    }

    private void handleList(Command command) {
        List<Task> tasks = new ArrayList<>(command.hasOption("overdue") ? service.overdue() : service.getAll());
        for (String tag : command.tags()) {
            tasks.retainAll(service.filterByTag(tag));
        }
        if (command.hasOption("priority")) {
            tasks.retainAll(service.filterByPriority(Priority.parse(command.option("priority").get())));
        }
        TaskService.SortKey key = command.option("sort")
                .map(TaskService.SortKey::parse)
                .orElse(TaskService.SortKey.ID);
        printTasks(service.sort(tasks, key));
    }

    private void handleDone(Command command) {
        Task task = service.complete(CommandParser.parseId(command.arg(0, "task id")));
        out.println("Completed task " + task.getId() + ": " + task.getTitle());
    }

    private void handleDelete(Command command) {
        int id = CommandParser.parseId(command.arg(0, "task id"));
        service.delete(id);
        out.println("Deleted task " + id);
    }

    private void handleEdit(Command command) {
        int id = CommandParser.parseId(command.arg(0, "task id"));
        String title = command.option("title").orElse(null);
        Priority priority = command.option("priority").map(Priority::parse).orElse(null);
        LocalDate due = command.option("due").map(CommandParser::parseDate).orElse(null);
        if (title == null && priority == null && due == null) {
            throw new CommandParseException("Nothing to edit, use --title, --priority or --due");
        }
        out.println("Updated: " + format(service.edit(id, title, priority, due)).strip());
    }
}
