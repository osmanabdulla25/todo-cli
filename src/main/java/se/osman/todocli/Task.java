package se.osman.todocli;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * A single to-do item. The id is assigned by the repository and never changes;
 * everything else can be edited after creation.
 */
public class Task {
    private final int id;
    private String title;
    private Priority priority;
    private LocalDate dueDate;
    private boolean done;
    private final Set<String> tags = new LinkedHashSet<>();

    public Task(int id, String title, Priority priority) {
        if (id <= 0) {
            throw new IllegalArgumentException("Task id must be positive, was " + id);
        }
        this.id = id;
        setTitle(title);
        setPriority(priority);
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be empty");
        }
        this.title = title.strip();
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = Objects.requireNonNull(priority, "priority");
    }
}
