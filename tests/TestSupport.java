import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;

/**
 * Shared zero-dependency assertion and stdout-capture helpers for DSA behavioral tests.
 */
final class TestSupport {
    private static int passedAssertions = 0;

    private TestSupport() {
    }

    static void resetCount() {
        passedAssertions = 0;
    }

    static int getPassedAssertions() {
        return passedAssertions;
    }

    static void recordPass() {
        passedAssertions++;
    }

    static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " | expected=" + expected + ", actual=" + actual);
        }
        passedAssertions++;
    }

    static void assertEquals(long expected, long actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " | expected=" + expected + ", actual=" + actual);
        }
        passedAssertions++;
    }

    static void assertEquals(boolean expected, boolean actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " | expected=" + expected + ", actual=" + actual);
        }
        passedAssertions++;
    }

    static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " | expected=" + expected + ", actual=" + actual);
        }
        passedAssertions++;
    }

    static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        passedAssertions++;
    }

    static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
        passedAssertions++;
    }

    static void assertNull(Object actual, String message) {
        if (actual != null) {
            throw new AssertionError(message + " | expected=null, actual=" + actual);
        }
        passedAssertions++;
    }

    static void assertNotNull(Object actual, String message) {
        if (actual == null) {
            throw new AssertionError(message + " | expected non-null");
        }
        passedAssertions++;
    }

    static void assertArrayEquals(int[] expected, int[] actual, String message) {
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError(
                message
                    + " | expected=" + Arrays.toString(expected)
                    + ", actual=" + Arrays.toString(actual)
            );
        }
        passedAssertions++;
    }

    static void assertArrayEquals(long[] expected, long[] actual, String message) {
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError(
                message
                    + " | expected=" + Arrays.toString(expected)
                    + ", actual=" + Arrays.toString(actual)
            );
        }
        passedAssertions++;
    }

    static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                passedAssertions++;
                return;
            }
            throw new AssertionError(
                message + " | expected=" + expectedType.getSimpleName()
                    + ", actual=" + t.getClass().getSimpleName() + ": " + t.getMessage(),
                t
            );
        }
        throw new AssertionError(message + " | expected=" + expectedType.getSimpleName() + ", but nothing was thrown");
    }

    static String captureStdout(Runnable action) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream captured = new PrintStream(baos, true, StandardCharsets.UTF_8);
        System.setOut(captured);
        try {
            action.run();
        } finally {
            System.setOut(originalOut);
            captured.close();
        }
        return baos.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
