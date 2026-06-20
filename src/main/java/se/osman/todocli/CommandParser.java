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

    /**
     * Parses a full input line. The first token is the command name; tokens starting
     * with {@code --} are options and everything else is a positional argument.
     */
    public Command parse(String line) {
        List<String> tokens = tokenize(line == null ? "" : line);
        if (tokens.isEmpty()) {
            throw new CommandParseException("Empty command");
        }
        String name = tokens.get(0).toLowerCase(Locale.ROOT);
        List<String> args = new ArrayList<>();
        Map<String, String> options = new HashMap<>();
        List<String> tags = new ArrayList<>();

        for (int i = 1; i < tokens.size(); i++) {
            String token = tokens.get(i);
            if (!token.startsWith("--") || token.length() == 2) {
                args.add(token);
                continue;
            }
            String key = token.substring(2).toLowerCase(Locale.ROOT);
            if (FLAG_OPTIONS.contains(key)) {
                options.put(key, "true");
            } else if (key.equals(TAG_OPTION) || VALUE_OPTIONS.contains(key)) {
                if (i + 1 >= tokens.size()) {
                    throw new CommandParseException("Option --" + key + " needs a value");
                }
                String value = tokens.get(++i);
                if (key.equals(TAG_OPTION)) {
                    tags.add(value);
                } else {
                    options.put(key, value);
                }
            } else {
                throw new CommandParseException("Unknown option --" + key);
            }
        }
        return new Command(name, args, options, tags);
    }

    /** Parses an ISO date ({@code YYYY-MM-DD}). */
    public static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.strip());
        } catch (DateTimeParseException e) {
            throw new CommandParseException("Invalid date '" + text + "', expected YYYY-MM-DD");
        }
    }

    /** Parses a positive task id. */
    public static int parseId(String text) {
        try {
            int id = Integer.parseInt(text.strip());
            if (id <= 0) {
                throw new CommandParseException("Task id must be positive: " + text);
            }
            return id;
        } catch (NumberFormatException e) {
            throw new CommandParseException("Not a valid task id: '" + text + "'");
        }
    }
}
