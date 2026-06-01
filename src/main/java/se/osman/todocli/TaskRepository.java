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

    /** Writes all tasks to {@code file}, replacing its previous content. */
    public void save(Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Task task : tasks) {
            lines.add(toLine(task));
        }
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    private static String toLine(Task task) {
        String sep = String.valueOf(SEPARATOR);
        return String.join(sep,
                String.valueOf(task.getId()),
                escape(task.getTitle()),
                task.getPriority().name(),
                task.getDueDate() == null ? "" : task.getDueDate().toString(),
                String.valueOf(task.isDone()),
                String.join(",", task.getTags()));
    }

    private static String escape(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c == SEPARATOR || c == ESCAPE) {
                sb.append(ESCAPE);
            }
            sb.append(c);
        }
        return sb.toString();
    }

    /**
     * Replaces the in-memory tasks with the content of {@code file}.
     * A missing file is treated as an empty task list.
     *
     * @throws IOException if the file cannot be read or contains a malformed line
     */
    public void load(Path file) throws IOException {
        tasks.clear();
        nextId = 1;
        if (!Files.exists(file)) {
            return;
        }
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            if (!lines.get(i).isBlank()) {
                add(fromLine(lines.get(i), i + 1));
            }
        }
    }

    private static Task fromLine(String line, int lineNumber) throws IOException {
        List<String> fields = split(line);
        if (fields.size() != FIELD_COUNT) {
            throw new IOException("Malformed line " + lineNumber + ": expected "
                    + FIELD_COUNT + " fields but found " + fields.size());
        }
        try {
            Task task = new Task(Integer.parseInt(fields.get(0)), fields.get(1), Priority.valueOf(fields.get(2)));
            if (!fields.get(3).isEmpty()) {
                task.setDueDate(LocalDate.parse(fields.get(3)));
            }
            if (Boolean.parseBoolean(fields.get(4))) {
                task.markDone();
            }
            for (String tag : fields.get(5).split(",")) {
                if (!tag.isBlank()) {
                    task.addTag(tag);
                }
            }
            return task;
        } catch (RuntimeException e) {
            throw new IOException("Malformed line " + lineNumber + ": " + e.getMessage(), e);
        }
    }

    /** Splits a line on unescaped separators and removes the escape characters. */
    private static List<String> split(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == ESCAPE && i + 1 < line.length()) {
                current.append(line.charAt(++i));
            } else if (c == SEPARATOR) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
