package se.osman.todocli;

/** Thrown when a command refers to a task id that does not exist. */
public class TaskNotFoundException extends RuntimeException {
    private final int taskId;

    public TaskNotFoundException(int taskId) {
        super("No task with id " + taskId);
        this.taskId = taskId;
    }

    public int getTaskId() {
        return taskId;
    }
}
