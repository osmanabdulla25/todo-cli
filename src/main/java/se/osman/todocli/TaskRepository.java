package se.osman.todocli;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Keeps tasks in memory and persists them to a plain text file with one task per line:
 * <pre>id;title;priority;due;done;tag1,tag2</pre>
 * Backslashes and semicolons inside the title are escaped with a backslash.
 */
public class TaskRepository {
    private static final char SEPARATOR = ';';
    private static final char ESCAPE = '\\';
    private static final int FIELD_COUNT = 6;

    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    /** Reserves and returns a fresh id for a new task. */
    public int nextId() {
        return nextId++;
    }

    /**
     * Stores a task. Adding a task with a high id (for example when loading from file)
     * moves the id counter forward so new tasks never collide with existing ones.
     */
    public void add(Task task) {
        if (findById(task.getId()).isPresent()) {
            throw new IllegalArgumentException("Duplicate task id: " + task.getId());
        }
        tasks.add(task);
        nextId = Math.max(nextId, task.getId() + 1);
    }

    public Optional<Task> findById(int id) {
        return tasks.stream().filter(task -> task.getId() == id).findFirst();
    }

    /** Returns a snapshot of all tasks in insertion order. */
    public List<Task> findAll() {
        return List.copyOf(tasks);
    }

    public boolean remove(int id) {
        return tasks.removeIf(task -> task.getId() == id);
    }

    public int size() {
        return tasks.size();
    }
}
