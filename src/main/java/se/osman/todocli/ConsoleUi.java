package se.osman.todocli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Console front end: parses input lines, delegates to {@link TaskService}
 * and prints the results.
 */
public class ConsoleUi {
    private final TaskService service;
    private final TaskRepository repository;
    private final Path dataFile;
    private final PrintStream out;
    private final CommandParser parser = new CommandParser();
    private final StatsCalculator statsCalculator = new StatsCalculator();

    public ConsoleUi(TaskService service, TaskRepository repository, Path dataFile, PrintStream out) {
        this.service = service;
        this.repository = repository;
        this.dataFile = dataFile;
        this.out = out;
    }
}
