package se.osman.todocli;

import static se.osman.todocli.Assert.assertEquals;
import static se.osman.todocli.Assert.assertThrows;
import static se.osman.todocli.Assert.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

class TaskServiceTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 6, 1);

    private static TaskService newService() {
        Clock clock = Clock.fixed(Instant.parse("2026-06-01T10:00:00Z"), ZoneOffset.UTC);
        return new TaskService(new TaskRepository(), clock);
    }

    private static List<Integer> ids(List<Task> tasks) {
        return tasks.stream().map(Task::getId).toList();
    }

    static void addAssignsIncreasingIds() {
        TaskService service = newService();
        Task first = service.add("First", null, null, List.of());
        Task second = service.add("Second", Priority.HIGH, null, List.of("work"));
        assertEquals(1, first.getId());
        assertEquals(2, second.getId());
        assertEquals(Priority.MEDIUM, first.getPriority());
        assertEquals(2, service.getAll().size());
    }

    static void completeAndDeleteTasks() {
        TaskService service = newService();
        Task task = service.add("Laundry", Priority.LOW, null, List.of());
        service.complete(task.getId());
        assertTrue(task.isDone(), "task should be completed");
        service.delete(task.getId());
        assertTrue(service.getAll().isEmpty(), "task should be deleted");
        assertThrows(TaskNotFoundException.class, () -> service.delete(42));
        assertThrows(TaskNotFoundException.class, () -> service.complete(42));
    }
}
