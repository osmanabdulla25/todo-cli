package se.osman.todocli;

import java.util.Locale;

/**
 * Priority level of a task. The constants are declared from lowest to highest,
 * so the natural enum order can be used when sorting.
 */
public enum Priority {
    LOW("L"),
    MEDIUM("M"),
    HIGH("H");

    private final String symbol;

    Priority(String symbol) {
        this.symbol = symbol;
    }

    /** Short one-letter symbol used in list output. */
    public String symbol() {
        return symbol;
    }

    /**
     * Parses a priority from user input, for example {@code "high"} or {@code "h"}.
     *
     * @throws IllegalArgumentException if the text is not a known priority
     */
    public static Priority parse(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Priority must not be empty");
        }
        String normalized = text.strip().toUpperCase(Locale.ROOT);
        for (Priority priority : values()) {
            if (priority.name().equals(normalized) || priority.symbol.equals(normalized)) {
                return priority;
            }
        }
        throw new IllegalArgumentException("Unknown priority: " + text + " (use low, medium or high)");
    }
}
