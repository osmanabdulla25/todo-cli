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

    private void handleSearch(Command command) {
        String query = command.argsAsText();
        if (query.isBlank()) {
            throw new CommandParseException("Missing search text");
        }
        printTasks(service.search(query));
    }

    private void handleStats() {
        List<Task> tasks = service.getAll();
        StatsCalculator.Stats stats = statsCalculator.calculate(tasks, service.today());
        out.println("Total:     " + stats.total());
        out.printf(Locale.ROOT, "Completed: %d (%.0f%%)%n", stats.completed(), stats.completedPercent());
        out.println("Open:      " + stats.open());
        out.println("Overdue:   " + stats.overdue());
        Map<Priority, Integer> byPriority = statsCalculator.openByPriority(tasks);
        out.println("Open by priority: " + byPriority.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining(", ")));
    }

    private void handleClear() {
        out.println("Removed " + service.clearCompleted() + " completed task(s)");
    }

    private void printHelp() {
        out.println("""
                Commands:
                  add <title> [--priority low|medium|high] [--due YYYY-MM-DD] [--tag t]...
                  list [--tag t] [--priority p] [--overdue] [--sort id|priority|due]
                  done <id>
                  edit <id> [--title t] [--priority p] [--due YYYY-MM-DD]
                  delete <id>
                  search <text>
                  clear
                  stats
                  help
                  quit""");
    }

    /**
     * Executes a single input line. Errors are printed rather than thrown.
     *
     * @return {@code false} if the user asked to quit, otherwise {@code true}
     */
    public boolean execute(String line) {
        if (line == null || line.isBlank()) {
            return true;
        }
        try {
            Command command = parser.parse(line);
            switch (command.name()) {
                case "add" -> handleAdd(command);
                case "list", "ls" -> handleList(command);
                case "done" -> handleDone(command);
                case "edit" -> handleEdit(command);
                case "delete", "rm" -> handleDelete(command);
                case "search" -> handleSearch(command);
                case "stats" -> handleStats();
                case "clear" -> handleClear();
                case "help" -> printHelp();
                case "quit", "exit" -> {
                    return false;
                }
                default -> out.println("Unknown command '" + command.name() + "'. Type 'help' for a list of commands.");
            }
        } catch (CommandParseException | TaskNotFoundException | IllegalArgumentException e) {
            out.println("Error: " + e.getMessage());
        }
        return true;
    }

    /** Saves all tasks to the data file and reports, but does not throw, on failure. */
    public void save() {
        try {
            repository.save(dataFile);
        } catch (IOException e) {
            out.println("Warning: could not save tasks to " + dataFile + ": " + e.getMessage());
        }
    }

    /** Runs the interactive read-eval-print loop until the user quits or input ends. */
    public void run(BufferedReader in) throws IOException {
        out.println("todo-cli - type 'help' to see the available commands");
        while (true) {
            out.print("> ");
            out.flush();
            String line = in.readLine();
            if (line == null) {
                break;
            }
            boolean keepGoing = execute(line);
            save();
            if (!keepGoing) {
                break;
            }
        }
        out.println("Bye!");
    }
}
