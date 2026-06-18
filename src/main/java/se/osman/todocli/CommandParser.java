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

    /**
     * Splits a line into tokens on whitespace. Text inside double quotes is kept
     * together as one token, and {@code ""} produces an empty token.
     *
     * @throws CommandParseException if a quote is not closed
     */
    List<String> tokenize(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        boolean inToken = false;
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
                inToken = true;
            } else if (Character.isWhitespace(c) && !inQuotes) {
                if (inToken) {
                    tokens.add(current.toString());
                    current.setLength(0);
                    inToken = false;
                }
            } else {
                current.append(c);
                inToken = true;
            }
        }
        if (inQuotes) {
            throw new CommandParseException("Unterminated quote in: " + line);
        }
        if (inToken) {
            tokens.add(current.toString());
        }
        return tokens;
    }
}
