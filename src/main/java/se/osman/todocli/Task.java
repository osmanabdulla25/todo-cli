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

    /** Returns the due date, or {@code null} if the task has none. */
    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    /**
     * A task is overdue when it is still open and its due date is before {@code today}.
     * Tasks without a due date are never overdue.
     */
    public boolean isOverdue(LocalDate today) {
        return !done && dueDate != null && dueDate.isBefore(today);
    }

    public boolean isDone() {
        return done;
    }

    public void markDone() {
        this.done = true;
    }

    public void markOpen() {
        this.done = false;
    }

    /** Returns the tags in insertion order. The returned set is read-only. */
    public Set<String> getTags() {
        return Collections.unmodifiableSet(tags);
    }

    /**
     * Adds a tag. Tags are stored in lower case without a leading {@code #},
     * so {@code "#Home"} and {@code "home"} are the same tag.
     */
    public void addTag(String tag) {
        String normalized = normalizeTag(tag);
        if (normalized.isEmpty() || normalized.matches(".*[\\s,;].*")) {
            throw new IllegalArgumentException("Invalid tag: '" + tag + "'");
        }
        tags.add(normalized);
    }

    public boolean removeTag(String tag) {
        return tags.remove(normalizeTag(tag));
    }

    public boolean hasTag(String tag) {
        return tag != null && tags.contains(normalizeTag(tag));
    }

    private static String normalizeTag(String tag) {
        if (tag == null) {
            return "";
        }
        String stripped = tag.strip();
        if (stripped.startsWith("#")) {
            stripped = stripped.substring(1);
        }
        return stripped.toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Task other && other.id == id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "Task{id=" + id + ", title='" + title + "', priority=" + priority
                + ", due=" + dueDate + ", done=" + done + ", tags=" + tags + "}";
    }
}
