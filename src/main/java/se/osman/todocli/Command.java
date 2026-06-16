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
}
