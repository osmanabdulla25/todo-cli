package se.osman.todocli;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Application logic for managing tasks. The UI talks to this class and never
 * to the repository directly when it changes data.
 */
public class TaskService {
    private final TaskRepository repository;
    private final Clock clock;

    public TaskService(TaskRepository repository) {
        this(repository, Clock.systemDefaultZone());
    }

    /** Creates a service with an explicit clock, mainly so tests can control "today". */
    public TaskService(TaskRepository repository, Clock clock) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }
}
