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

    static void filtersByTagPriorityAndOverdue() {
        TaskService service = newService();
        service.add("Buy milk", Priority.HIGH, TODAY.minusDays(2), List.of("home"));
        service.add("Write essay", Priority.MEDIUM, TODAY.plusDays(3), List.of("school"));
        service.add("Fix bike", Priority.HIGH, null, List.of("home"));
        assertEquals(List.of(1, 3), ids(service.filterByTag("home")));
        assertEquals(List.of(1, 3), ids(service.filterByPriority(Priority.HIGH)));
        assertEquals(List.of(1), ids(service.overdue()));
        assertEquals(List.of(2), ids(service.search("ESSAY")));
        assertEquals(List.of(1, 3), ids(service.search("hom")));
    }

    static void sortsByPriorityAndDueDate() {
        TaskService service = newService();
        service.add("Low", Priority.LOW, TODAY.plusDays(1), List.of());
        service.add("High", Priority.HIGH, null, List.of());
        service.add("Medium", Priority.MEDIUM, TODAY, List.of());
        assertEquals(List.of(2, 3, 1), ids(service.sort(service.getAll(), TaskService.SortKey.PRIORITY)));
        assertEquals(List.of(3, 1, 2), ids(service.sort(service.getAll(), TaskService.SortKey.DUE)));
    }

    static void editChangesOnlyGivenFieldsAndClearRemovesDone() {
        TaskService service = newService();
        Task task = service.add("Draft", Priority.LOW, TODAY, List.of());
        service.edit(task.getId(), null, Priority.HIGH, null);
        assertEquals("Draft", task.getTitle());
        assertEquals(Priority.HIGH, task.getPriority());
        assertEquals(TODAY, task.getDueDate());

        service.add("Other", null, null, List.of());
        service.complete(task.getId());
        assertEquals(1, service.clearCompleted());
        assertEquals(List.of(2), ids(service.getAll()));
    }

    static void run() {
        System.out.println("TaskServiceTest");
        TestRunner.check("add assigns increasing ids", TaskServiceTest::addAssignsIncreasingIds);
        TestRunner.check("complete and delete", TaskServiceTest::completeAndDeleteTasks);
        TestRunner.check("filter by tag, priority and overdue", TaskServiceTest::filtersByTagPriorityAndOverdue);
        TestRunner.check("sort by priority and due date", TaskServiceTest::sortsByPriorityAndDueDate);
        TestRunner.check("edit and clear completed", TaskServiceTest::editChangesOnlyGivenFieldsAndClearRemovesDone);
    }
}
