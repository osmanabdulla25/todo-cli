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
}
