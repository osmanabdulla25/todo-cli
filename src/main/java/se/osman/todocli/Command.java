package se.osman.todocli;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A parsed input line: the command name, its positional arguments,
 * {@code --key value} options and any number of {@code --tag} values.
 */
public record Command(String name, List<String> args, Map<String, String> options, List<String> tags) {

    public Command {
        args = List.copyOf(args);
        options = Map.copyOf(options);
        tags = List.copyOf(tags);
    }

    public Optional<String> option(String key) {
        return Optional.ofNullable(options.get(key));
    }

    public boolean hasOption(String key) {
        return options.containsKey(key);
    }

    /** Returns positional argument {@code index}, or fails with a message naming what is missing. */
    public String arg(int index, String description) {
        if (index >= args.size()) {
            throw new CommandParseException("Missing " + description + " for '" + name + "'");
        }
        return args.get(index);
    }

    /** All positional arguments joined with spaces, useful for free text such as titles. */
    public String argsAsText() {
        return String.join(" ", args);
    }
}
