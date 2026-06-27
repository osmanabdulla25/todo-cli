package se.osman.todocli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.StringJoiner;

/**
 * Entry point. Without arguments an interactive session is started; with arguments
 * a single command is executed, e.g. {@code java -cp out se.osman.todocli.TodoApp list}.
 */
public final class TodoApp {
    private static final String DATA_FILE_PROPERTY = "todo.file";
    private static final String DEFAULT_DATA_FILE = "todo.txt";

    private TodoApp() {
    }

    public static void main(String[] args) throws IOException {
        Path dataFile = Path.of(System.getProperty(DATA_FILE_PROPERTY, DEFAULT_DATA_FILE));
        TaskRepository repository = new TaskRepository();
        try {
            repository.load(dataFile);
        } catch (IOException e) {
            System.err.println("Could not read " + dataFile + ": " + e.getMessage());
            System.exit(1);
        }
        ConsoleUi ui = new ConsoleUi(new TaskService(repository), repository, dataFile, System.out);

        if (args.length > 0) {
            ui.execute(joinArguments(args));
            ui.save();
        } else {
            ui.run(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)));
        }
    }

    /** The shell has already removed quotes, so arguments containing spaces are quoted again. */
    private static String joinArguments(String[] args) {
        StringJoiner joiner = new StringJoiner(" ");
        for (String arg : args) {
            joiner.add(arg.contains(" ") ? "\"" + arg + "\"" : arg);
        }
        return joiner.toString();
    }
}
