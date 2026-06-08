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

    public static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    /** Runs {@code action} and checks that it throws an exception of the given type. */
    public static <T extends Throwable> T assertThrows(Class<T> type, Action action) {
        try {
            action.run();
        } catch (Throwable thrown) {
            if (type.isInstance(thrown)) {
                return type.cast(thrown);
            }
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + thrown, thrown);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " to be thrown");
    }
}
