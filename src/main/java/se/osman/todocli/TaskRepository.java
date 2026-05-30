package se.osman.todocli;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Keeps tasks in memory and persists them to a plain text file with one task per line:
 * <pre>id;title;priority;due;done;tag1,tag2</pre>
 * Backslashes and semicolons inside the title are escaped with a backslash.
 */
public class TaskRepository {
    private static final char SEPARATOR = ';';
    private static final char ESCAPE = '\\';
    private static final int FIELD_COUNT = 6;

    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;
}
