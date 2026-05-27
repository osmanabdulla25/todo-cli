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
}
