package se.osman.todocli;

import static se.osman.todocli.Assert.assertEquals;
import static se.osman.todocli.Assert.assertFalse;
import static se.osman.todocli.Assert.assertThrows;
import static se.osman.todocli.Assert.assertTrue;

import java.time.LocalDate;

class TaskTest {

    static void newTaskIsOpenWithoutDueDateOrTags() {
        Task task = new Task(1, "  Buy milk ", Priority.HIGH);
        assertEquals("Buy milk", task.getTitle());
        assertEquals(Priority.HIGH, task.getPriority());
        assertFalse(task.isDone(), "new task should be open");
        assertEquals(null, task.getDueDate());
        assertTrue(task.getTags().isEmpty(), "new task should have no tags");
    }

    static void blankTitleIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Task(1, "   ", Priority.LOW));
        assertThrows(IllegalArgumentException.class, () -> new Task(0, "Valid", Priority.LOW));
    }

    static void overdueOnlyWhenOpenAndPastDue() {
        LocalDate today = LocalDate.of(2026, 6, 1);
        Task task = new Task(1, "Pay rent", Priority.MEDIUM);
        assertFalse(task.isOverdue(today), "no due date means not overdue");
        task.setDueDate(today);
        assertFalse(task.isOverdue(today), "due today is not overdue");
        task.setDueDate(today.minusDays(1));
        assertTrue(task.isOverdue(today), "due yesterday should be overdue");
        task.markDone();
        assertFalse(task.isOverdue(today), "completed task is never overdue");
    }

    static void tagsAreNormalized() {
        Task task = new Task(1, "Call mom", Priority.LOW);
        task.addTag("#Family");
        task.addTag("family");
        assertEquals(1, task.getTags().size());
        assertTrue(task.hasTag("FAMILY"), "tag lookup should ignore case");
        assertThrows(IllegalArgumentException.class, () -> task.addTag("two words"));
    }

    static void run() {
        System.out.println("TaskTest");
        TestRunner.check("new task defaults", TaskTest::newTaskIsOpenWithoutDueDateOrTags);
        TestRunner.check("blank title is rejected", TaskTest::blankTitleIsRejected);
        TestRunner.check("overdue logic", TaskTest::overdueOnlyWhenOpenAndPastDue);
        TestRunner.check("tags are normalized", TaskTest::tagsAreNormalized);
    }
}
