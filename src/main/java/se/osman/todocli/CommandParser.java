package se.osman.todocli;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Turns a raw input line such as
 * {@code add "Buy milk" --priority high --due 2026-06-10 --tag home}
 * into a {@link Command}.
 */
public class CommandParser {
    /** Options that must be followed by a value. */
    private static final Set<String> VALUE_OPTIONS = Set.of("priority", "due", "title", "sort");
    /** Options that act as boolean flags. */
    private static final Set<String> FLAG_OPTIONS = Set.of("overdue");
    private static final String TAG_OPTION = "tag";
}
