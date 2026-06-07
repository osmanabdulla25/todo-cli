package se.osman.todocli;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Application logic for managing tasks. The UI talks to this class and never
 * to the repository directly when it changes data.
 */
public class TaskService {
    private final TaskRepository repository;
    private final Clock clock;

    public TaskService(TaskRepository repository) {
        this(repository, Clock.systemDefaultZone());
    }

    /** Creates a service with an explicit clock, mainly so tests can control "today". */
    public TaskService(TaskRepository repository, Clock clock) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    /**
     * Creates and stores a new task.
     *
     * @param priority the priority, or {@code null} for {@link Priority#MEDIUM}
     * @param dueDate  the due date, or {@code null} for none
     * @param tags     tags to attach, may be empty
     */
    public Task add(String title, Priority priority, LocalDate dueDate, Collection<String> tags) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be empty");
        }
        Task task = new Task(repository.nextId(), title, priority == null ? Priority.MEDIUM : priority);
        task.setDueDate(dueDate);
        tags.forEach(task::addTag);
        repository.add(task);
        return task;
    }

    public List<Task> getAll() {
        return repository.findAll();
    }

    public Task complete(int id) {
        Task task = require(id);
        task.markDone();
        return task;
    }

    public void delete(int id) {
        if (!repository.remove(id)) {
            throw new TaskNotFoundException(id);
        }
    }

    private Task require(int id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    /** Updates the given fields of a task. {@code null} arguments leave the field unchanged. */
    public Task edit(int id, String newTitle, Priority newPriority, LocalDate newDueDate) {
        Task task = require(id);
        if (newTitle != null) {
            task.setTitle(newTitle);
        }
        if (newPriority != null) {
            task.setPriority(newPriority);
        }
        if (newDueDate != null) {
            task.setDueDate(newDueDate);
        }
        return task;
    }

    public List<Task> filterByTag(String tag) {
        return filter(task -> task.hasTag(tag));
    }

    public List<Task> filterByPriority(Priority priority) {
        return filter(task -> task.getPriority() == priority);
    }

    private List<Task> filter(Predicate<Task> predicate) {
        return repository.findAll().stream().filter(predicate).toList();
    }

    public List<Task> overdue() {
        LocalDate today = today();
        return filter(task -> task.isOverdue(today));
    }

    /** Case-insensitive search in task titles and tags. */
    public List<Task> search(String query) {
        String needle = query == null ? "" : query.strip().toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) {
            return List.of();
        }
        return filter(task -> task.getTitle().toLowerCase(Locale.ROOT).contains(needle)
                || task.getTags().stream().anyMatch(tag -> tag.contains(needle)));
    }

    /** Available sort orders for task lists. */
    public enum SortKey {
        ID, PRIORITY, DUE;

        public static SortKey parse(String text) {
            try {
                return valueOf(text.strip().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Unknown sort key: " + text + " (use id, priority or due)");
            }
        }
    }

    /**
     * Returns the tasks sorted by the given key. Ties are broken by id, and tasks
     * without a due date are placed last when sorting by due date.
     */
    public List<Task> sort(Collection<Task> tasks, SortKey key) {
        Comparator<Task> byId = Comparator.comparingInt(Task::getId);
        Comparator<Task> comparator = switch (key) {
            case ID -> byId;
            case PRIORITY -> Comparator.comparing(Task::getPriority).reversed().thenComparing(byId);
            case DUE -> Comparator.comparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(byId);
        };
        return tasks.stream().sorted(comparator).toList();
    }

    /** Removes all completed tasks and returns how many were removed. */
    public int clearCompleted() {
        List<Task> completed = filter(Task::isDone);
        completed.forEach(task -> repository.remove(task.getId()));
        return completed.size();
    }
}
