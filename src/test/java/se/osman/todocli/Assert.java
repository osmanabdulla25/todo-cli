package se.osman.todocli;

import java.util.Objects;

/** Minimal assertion helpers so the project can be tested without JUnit. */
public final class Assert {

    /** Like {@link Runnable}, but allowed to throw checked exceptions. */
    @FunctionalInterface
    public interface Action {
        void run() throws Exception;
    }

    private Assert() {
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }
}
