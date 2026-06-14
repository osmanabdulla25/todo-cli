package se.osman.todocli;

import static se.osman.todocli.Assert.assertEquals;
import static se.osman.todocli.Assert.assertThrows;
import static se.osman.todocli.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

class TaskRepositoryTest {

    static void saveAndLoadRoundTrip() throws IOException {
        Path file = Files.createTempFile("todo-test", ".txt");
        try {
            TaskRepository repository = new TaskRepository();
            Task task = new Task(repository.nextId(), "Pack bag; check \\ tickets", Priority.HIGH);
            task.setDueDate(LocalDate.of(2026, 6, 10));
            task.addTag("travel");
            task.addTag("home");
            task.markDone();
            repository.add(task);
            repository.save(file);

            TaskRepository loaded = new TaskRepository();
            loaded.load(file);
            Task copy = loaded.findById(1).orElseThrow();
            assertEquals("Pack bag; check \\ tickets", copy.getTitle());
            assertEquals(Priority.HIGH, copy.getPriority());
            assertEquals(LocalDate.of(2026, 6, 10), copy.getDueDate());
            assertTrue(copy.isDone(), "done flag should survive a round trip");
            assertEquals(List.of("travel", "home"), List.copyOf(copy.getTags()));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    static void nextIdContinuesAfterLoadedTasks() throws IOException {
        Path file = Files.createTempFile("todo-test", ".txt");
        try {
            Files.writeString(file, "7;Old task;LOW;;false;\n");
            TaskRepository repository = new TaskRepository();
            repository.load(file);
            assertEquals(1, repository.size());
            assertEquals(8, repository.nextId());
        } finally {
            Files.deleteIfExists(file);
        }
    }

    static void malformedLineFailsToLoad() throws IOException {
        Path file = Files.createTempFile("todo-test", ".txt");
        try {
            Files.writeString(file, "1;Missing fields\n");
            assertThrows(IOException.class, () -> new TaskRepository().load(file));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    static void run() {
        System.out.println("TaskRepositoryTest");
        TestRunner.check("save and load round trip", TaskRepositoryTest::saveAndLoadRoundTrip);
        TestRunner.check("next id continues after load", TaskRepositoryTest::nextIdContinuesAfterLoadedTasks);
        TestRunner.check("malformed line fails", TaskRepositoryTest::malformedLineFailsToLoad);
    }
}
