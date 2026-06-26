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
}
