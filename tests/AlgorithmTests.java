import java.util.Arrays;
import java.util.Random;

/**
 * Zero-dependency regression test runner for fixed DSA algorithm implementations.
 */
public class AlgorithmTests {
    private static int passedAssertions = 0;

    private static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " | expected=" + expected + ", actual=" + actual);
        }
        passedAssertions++;
    }

    private static void assertEquals(long expected, long actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " | expected=" + expected + ", actual=" + actual);
        }
        passedAssertions++;
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        passedAssertions++;
    }

    private static void assertArrayEquals(int[] expected, int[] actual, String message) {
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError(
                message
                    + " | expected=" + Arrays.toString(expected)
                    + ", actual=" + Arrays.toString(actual)
            );
        }
        passedAssertions++;
    }

    private static void testSelectionSort() {
        // Null and empty arrays must not throw.
        SelectionSort.selectionsort(null);
        passedAssertions++;

        int[] empty = {};
        SelectionSort.selectionsort(empty);
        assertArrayEquals(new int[]{}, empty, "SelectionSort empty array");

        // Single-element arrays including extreme values.
        int[][] singles = {{42}, {0}, {Integer.MIN_VALUE}, {Integer.MAX_VALUE}};
        for (int[] arr : singles) {
            int[] expected = arr.clone();
            SelectionSort.selectionsort(arr);
            assertArrayEquals(expected, arr, "SelectionSort single element");
        }

        // Already sorted.
        int[] sorted = {-100, -10, -1, 0, 1, 10, 100};
        int[] sortedExpected = sorted.clone();
        SelectionSort.selectionsort(sorted);
        assertArrayEquals(sortedExpected, sorted, "SelectionSort already sorted");

        // Reverse sorted.
        int[] reverse = {9, 7, 5, 3, 1, 0, -2, -8, -50};
        int[] reverseExpected = reverse.clone();
        Arrays.sort(reverseExpected);
        SelectionSort.selectionsort(reverse);
        assertArrayEquals(reverseExpected, reverse, "SelectionSort reverse sorted");

        // All duplicates and mixed duplicates.
        int[] allEqual = {5, 5, 5, 5, 5};
        SelectionSort.selectionsort(allEqual);
        assertArrayEquals(new int[]{5, 5, 5, 5, 5}, allEqual, "SelectionSort all duplicates");

        int[] mixedDup = {3, 1, 2, 3, 1, 2, 0, 0, -1, -1};
        int[] mixedDupExpected = mixedDup.clone();
        Arrays.sort(mixedDupExpected);
        SelectionSort.selectionsort(mixedDup);
        assertArrayEquals(mixedDupExpected, mixedDup, "SelectionSort mixed duplicates");

        // Negative and extreme int values.
        int[] extremes = {
            Integer.MAX_VALUE, 0, Integer.MIN_VALUE, -1, 1,
            Integer.MIN_VALUE + 1, Integer.MAX_VALUE - 1, Integer.MIN_VALUE, Integer.MAX_VALUE
        };
        int[] extremesExpected = extremes.clone();
        Arrays.sort(extremesExpected);
        SelectionSort.selectionsort(extremes);
        assertArrayEquals(extremesExpected, extremes, "SelectionSort negative/extreme values");

        // Deterministic pseudo-random arrays across sizes 2..100.
        Random rng = new Random(20260417L);
        for (int n = 2; n <= 100; n++) {
            int[] arr = new int[n];
            for (int i = 0; i < n; i++) {
                arr[i] = rng.nextInt();
            }
            int[] expected = arr.clone();
            Arrays.sort(expected);
            SelectionSort.selectionsort(arr);
            assertArrayEquals(expected, arr, "SelectionSort random n=" + n);
        }
    }

    private static void verifyUniformBinarySearchExhaustive(int n) {
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) {
            arr[i] = 2 * i + 1; // 1, 3, 5, ..., 2n - 1
        }
        // Every existing element must be found at its exact index.
        for (int i = 0; i < n; i++) {
            int idx = UniformBinarySearch.binunisearch(arr, arr[i]);
            assertEquals(i, idx, "UBS existing element n=" + n + " i=" + i);
        }
        // Every missing gap (before first, between every adjacent pair, after last) must return -1.
        for (int gap = 0; gap <= 2 * n; gap += 2) {
            int idx = UniformBinarySearch.binunisearch(arr, gap);
            assertEquals(-1, idx, "UBS missing gap n=" + n + " key=" + gap);
        }
    }

    private static void testUniformBinarySearch() {
        // Null and empty arrays.
        assertEquals(-1, UniformBinarySearch.binunisearch(null, 0), "UBS null array");
        assertEquals(-1, UniformBinarySearch.binunisearch(new int[]{}, 0), "UBS empty array");

        // Exhaustive test for ALL sizes n = 0..256.
        for (int n = 0; n <= 256; n++) {
            verifyUniformBinarySearchExhaustive(n);
        }

        // Additional powers of 2 +/- 1 beyond 256.
        int[] powerEdgeSizes = {
            257, 511, 512, 513, 1023, 1024, 1025, 2047, 2048, 2049, 4095, 4096, 4097
        };
        for (int n : powerEdgeSizes) {
            verifyUniformBinarySearchExhaustive(n);
        }

        // Demo array from UniformBinarySearch.main().
        int[] demoArr = {2, 5, 8, 12, 16, 23, 38, 56, 72, 91};
        for (int i = 0; i < demoArr.length; i++) {
            assertEquals(i, UniformBinarySearch.binunisearch(demoArr, demoArr[i]), "UBS demo found i=" + i);
        }
        int[] demoAbsent = {Integer.MIN_VALUE, 1, 3, 6, 10, 15, 22, 24, 50, 71, 90, 92, Integer.MAX_VALUE};
        for (int key : demoAbsent) {
            assertEquals(-1, UniformBinarySearch.binunisearch(demoArr, key), "UBS demo absent key=" + key);
        }

        // Duplicates: all equal across sizes 1..16.
        for (int n = 1; n <= 16; n++) {
            int[] allEqual = new int[n];
            Arrays.fill(allEqual, 7);
            int idx = UniformBinarySearch.binunisearch(allEqual, 7);
            assertTrue(idx >= 0 && idx < n && allEqual[idx] == 7, "UBS all-duplicates found n=" + n);
            assertEquals(-1, UniformBinarySearch.binunisearch(allEqual, 6), "UBS all-duplicates below n=" + n);
            assertEquals(-1, UniformBinarySearch.binunisearch(allEqual, 8), "UBS all-duplicates above n=" + n);
        }

        // Duplicates: mixed blocks.
        int[] dupArr = {-5, -5, 0, 0, 0, 4, 4, 9, 9, 9, 9};
        for (int key : new int[]{-5, 0, 4, 9}) {
            int idx = UniformBinarySearch.binunisearch(dupArr, key);
            assertTrue(idx >= 0 && idx < dupArr.length && dupArr[idx] == key, "UBS mixed-dup key=" + key);
        }
        for (int key : new int[]{-6, -4, -1, 1, 3, 5, 8, 10}) {
            assertEquals(-1, UniformBinarySearch.binunisearch(dupArr, key), "UBS mixed-dup absent key=" + key);
        }

        // Extreme int values (Integer.MIN_VALUE / Integer.MAX_VALUE).
        int[] minOnly = {Integer.MIN_VALUE};
        assertEquals(0, UniformBinarySearch.binunisearch(minOnly, Integer.MIN_VALUE), "UBS single MIN found");
        assertEquals(-1, UniformBinarySearch.binunisearch(minOnly, Integer.MIN_VALUE + 1), "UBS single MIN absent");
        assertEquals(-1, UniformBinarySearch.binunisearch(minOnly, Integer.MAX_VALUE), "UBS single MIN absent MAX");

        int[] maxOnly = {Integer.MAX_VALUE};
        assertEquals(0, UniformBinarySearch.binunisearch(maxOnly, Integer.MAX_VALUE), "UBS single MAX found");
        assertEquals(-1, UniformBinarySearch.binunisearch(maxOnly, Integer.MAX_VALUE - 1), "UBS single MAX absent");
        assertEquals(-1, UniformBinarySearch.binunisearch(maxOnly, Integer.MIN_VALUE), "UBS single MAX absent MIN");

        int[] twoExtremes = {Integer.MIN_VALUE, Integer.MAX_VALUE};
        assertEquals(0, UniformBinarySearch.binunisearch(twoExtremes, Integer.MIN_VALUE), "UBS pair MIN");
        assertEquals(1, UniformBinarySearch.binunisearch(twoExtremes, Integer.MAX_VALUE), "UBS pair MAX");
        assertEquals(-1, UniformBinarySearch.binunisearch(twoExtremes, 0), "UBS pair 0");
        assertEquals(-1, UniformBinarySearch.binunisearch(twoExtremes, Integer.MIN_VALUE + 1), "UBS pair MIN+1");
        assertEquals(-1, UniformBinarySearch.binunisearch(twoExtremes, Integer.MAX_VALUE - 1), "UBS pair MAX-1");

        int[] extremes = {
            Integer.MIN_VALUE, Integer.MIN_VALUE + 1, -1, 0, 1, Integer.MAX_VALUE - 1, Integer.MAX_VALUE
        };
        for (int i = 0; i < extremes.length; i++) {
            assertEquals(i, UniformBinarySearch.binunisearch(extremes, extremes[i]), "UBS extremes i=" + i);
        }
        for (int absent : new int[]{Integer.MIN_VALUE + 2, -2, 2, Integer.MAX_VALUE - 2}) {
            assertEquals(-1, UniformBinarySearch.binunisearch(extremes, absent), "UBS extremes absent=" + absent);
        }

        // Verify delta table uses overflow-safe 64-bit arithmetic at large n up to Integer.MAX_VALUE.
        for (int largeN : new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE - 1, 1 << 30, (1 << 30) - 1}) {
            int[] deltas = UniformBinarySearch.buildDeltaTable(largeN);
            assertTrue(deltas.length > 0, "UBS delta table non-empty for n=" + largeN);
            assertEquals((int) (((long) largeN + 1L) / 2L), deltas[0], "UBS delta[0] for n=" + largeN);
            assertEquals(1, deltas[deltas.length - 1], "UBS last delta == 1 for n=" + largeN);
            long sum = 0L;
            for (int d : deltas) {
                assertTrue(d > 0, "UBS delta positive for n=" + largeN);
                sum += d;
            }
            assertEquals((long) largeN, sum, "UBS delta telescoping sum == n for n=" + largeN);
        }
    }

    private static void testInterpolationSearch() {
        // Null and empty arrays.
        assertEquals(-1, InterpolationSearch.interpolationSearch(null, 0, 0, 5), "Interp null array");
        assertEquals(-1, InterpolationSearch.interpolationSearch(new int[]{}, 0, -1, 5), "Interp empty array");
        assertEquals(-1, InterpolationSearch.interpolationSearch(new int[]{}, 0, 0, 5), "Interp empty bad hi");

        // Invalid lo/hi bounds must return -1 without throwing ArrayIndexOutOfBoundsException.
        int[] sample = {10, 20, 30, 40, 50};
        assertEquals(-1, InterpolationSearch.interpolationSearch(sample, -1, 4, 20), "Interp lo < 0");
        assertEquals(-1, InterpolationSearch.interpolationSearch(sample, 0, 5, 20), "Interp hi >= len");
        assertEquals(-1, InterpolationSearch.interpolationSearch(sample, 3, 1, 20), "Interp lo > hi");
        assertEquals(-1, InterpolationSearch.interpolationSearch(sample, -5, -1, 10), "Interp both negative");
        assertEquals(-1, InterpolationSearch.interpolationSearch(sample, 5, 10, 50), "Interp both past end");
        assertEquals(-1, InterpolationSearch.interpolationSearch(sample, Integer.MIN_VALUE, 4, 20), "Interp lo=MIN");
        assertEquals(-1, InterpolationSearch.interpolationSearch(sample, 0, Integer.MAX_VALUE, 20), "Interp hi=MAX");

        // Extreme integer ranges (regression for 32-bit int subtraction overflow).
        int[] threeExtremes = {Integer.MIN_VALUE, 0, Integer.MAX_VALUE};
        assertEquals(0, InterpolationSearch.interpolationSearch(threeExtremes, 0, 2, Integer.MIN_VALUE), "Interp 3-ext MIN");
        assertEquals(1, InterpolationSearch.interpolationSearch(threeExtremes, 0, 2, 0), "Interp 3-ext 0");
        assertEquals(2, InterpolationSearch.interpolationSearch(threeExtremes, 0, 2, Integer.MAX_VALUE), "Interp 3-ext MAX");
        assertEquals(-1, InterpolationSearch.interpolationSearch(threeExtremes, 0, 2, Integer.MIN_VALUE + 1), "Interp 3-ext MIN+1");
        assertEquals(-1, InterpolationSearch.interpolationSearch(threeExtremes, 0, 2, Integer.MAX_VALUE - 1), "Interp 3-ext MAX-1");
        assertEquals(-1, InterpolationSearch.interpolationSearch(threeExtremes, 0, 2, -1), "Interp 3-ext -1");
        assertEquals(-1, InterpolationSearch.interpolationSearch(threeExtremes, 0, 2, 1), "Interp 3-ext 1");

        int[] sevenExtremes = {
            Integer.MIN_VALUE, Integer.MIN_VALUE + 1, -1, 0, 1, Integer.MAX_VALUE - 1, Integer.MAX_VALUE
        };
        for (int i = 0; i < sevenExtremes.length; i++) {
            assertEquals(
                i,
                InterpolationSearch.interpolationSearch(sevenExtremes, 0, sevenExtremes.length - 1, sevenExtremes[i]),
                "Interp 7-ext present i=" + i
            );
        }
        for (int absent : new int[]{Integer.MIN_VALUE + 2, -2, 2, Integer.MAX_VALUE - 2, 123456, -123456}) {
            assertEquals(
                -1,
                InterpolationSearch.interpolationSearch(sevenExtremes, 0, sevenExtremes.length - 1, absent),
                "Interp 7-ext absent=" + absent
            );
        }

        int[] twoExtremes = {Integer.MIN_VALUE, Integer.MAX_VALUE};
        assertEquals(0, InterpolationSearch.interpolationSearch(twoExtremes, 0, 1, Integer.MIN_VALUE), "Interp pair MIN");
        assertEquals(1, InterpolationSearch.interpolationSearch(twoExtremes, 0, 1, Integer.MAX_VALUE), "Interp pair MAX");
        assertEquals(-1, InterpolationSearch.interpolationSearch(twoExtremes, 0, 1, 0), "Interp pair 0");
        assertEquals(-1, InterpolationSearch.interpolationSearch(twoExtremes, 0, 1, Integer.MIN_VALUE + 1), "Interp pair MIN+1");
        assertEquals(-1, InterpolationSearch.interpolationSearch(twoExtremes, 0, 1, Integer.MAX_VALUE - 1), "Interp pair MAX-1");

        // Single-element extreme arrays.
        assertEquals(0, InterpolationSearch.interpolationSearch(new int[]{Integer.MIN_VALUE}, 0, 0, Integer.MIN_VALUE), "Interp single MIN");
        assertEquals(-1, InterpolationSearch.interpolationSearch(new int[]{Integer.MIN_VALUE}, 0, 0, Integer.MIN_VALUE + 1), "Interp single MIN absent");
        assertEquals(0, InterpolationSearch.interpolationSearch(new int[]{Integer.MAX_VALUE}, 0, 0, Integer.MAX_VALUE), "Interp single MAX");
        assertEquals(-1, InterpolationSearch.interpolationSearch(new int[]{Integer.MAX_VALUE}, 0, 0, Integer.MAX_VALUE - 1), "Interp single MAX absent");

        // Highly skewed arrays (regression for StackOverflowError from deep recursion).
        int skewedSize = 50_000;
        int[] skewedHigh = new int[skewedSize];
        for (int i = 0; i < skewedSize - 1; i++) {
            skewedHigh[i] = i;
        }
        skewedHigh[skewedSize - 1] = Integer.MAX_VALUE;
        assertEquals(
            skewedSize - 2,
            InterpolationSearch.interpolationSearch(skewedHigh, 0, skewedSize - 1, skewedSize - 2),
            "Interp skewed-high worst-case found"
        );
        assertEquals(
            -1,
            InterpolationSearch.interpolationSearch(skewedHigh, 0, skewedSize - 1, skewedSize - 1),
            "Interp skewed-high worst-case missing"
        );
        assertEquals(
            skewedSize - 1,
            InterpolationSearch.interpolationSearch(skewedHigh, 0, skewedSize - 1, Integer.MAX_VALUE),
            "Interp skewed-high MAX"
        );
        assertEquals(
            0,
            InterpolationSearch.interpolationSearch(skewedHigh, 0, skewedSize - 1, 0),
            "Interp skewed-high 0"
        );

        int[] skewedLow = new int[skewedSize];
        skewedLow[0] = Integer.MIN_VALUE;
        for (int i = 1; i < skewedSize; i++) {
            skewedLow[i] = Integer.MAX_VALUE - (skewedSize - 1 - i);
        }
        assertEquals(
            1,
            InterpolationSearch.interpolationSearch(skewedLow, 0, skewedSize - 1, skewedLow[1]),
            "Interp skewed-low worst-case found"
        );
        assertEquals(
            -1,
            InterpolationSearch.interpolationSearch(skewedLow, 0, skewedSize - 1, skewedLow[1] - 1),
            "Interp skewed-low worst-case missing"
        );
        assertEquals(
            0,
            InterpolationSearch.interpolationSearch(skewedLow, 0, skewedSize - 1, Integer.MIN_VALUE),
            "Interp skewed-low MIN"
        );

        // Duplicates: all equal and mixed blocks.
        int[] allEqual = {7, 7, 7, 7, 7};
        int eqIdx = InterpolationSearch.interpolationSearch(allEqual, 0, allEqual.length - 1, 7);
        assertTrue(eqIdx >= 0 && eqIdx < allEqual.length && allEqual[eqIdx] == 7, "Interp all-duplicates found");
        assertEquals(-1, InterpolationSearch.interpolationSearch(allEqual, 0, allEqual.length - 1, 6), "Interp all-duplicates below");
        assertEquals(-1, InterpolationSearch.interpolationSearch(allEqual, 0, allEqual.length - 1, 8), "Interp all-duplicates above");

        int[] mixedDup = {-10, -10, -5, 0, 0, 0, 5, 10, 10};
        for (int key : new int[]{-10, -5, 0, 5, 10}) {
            int idx = InterpolationSearch.interpolationSearch(mixedDup, 0, mixedDup.length - 1, key);
            assertTrue(idx >= 0 && idx < mixedDup.length && mixedDup[idx] == key, "Interp mixed-dup key=" + key);
        }
        for (int key : new int[]{-11, -9, -6, -4, -1, 1, 4, 6, 9, 11}) {
            assertEquals(-1, InterpolationSearch.interpolationSearch(mixedDup, 0, mixedDup.length - 1, key), "Interp mixed-dup absent=" + key);
        }

        // Subrange [lo, hi] bounds.
        int[] sub = {10, 20, 30, 40, 50, 60, 70};
        assertEquals(-1, InterpolationSearch.interpolationSearch(sub, 2, 4, 10), "Interp subrange before lo (10)");
        assertEquals(-1, InterpolationSearch.interpolationSearch(sub, 2, 4, 20), "Interp subrange before lo (20)");
        assertEquals(2, InterpolationSearch.interpolationSearch(sub, 2, 4, 30), "Interp subrange at lo");
        assertEquals(3, InterpolationSearch.interpolationSearch(sub, 2, 4, 40), "Interp subrange middle");
        assertEquals(4, InterpolationSearch.interpolationSearch(sub, 2, 4, 50), "Interp subrange at hi");
        assertEquals(-1, InterpolationSearch.interpolationSearch(sub, 2, 4, 60), "Interp subrange after hi (60)");
        assertEquals(-1, InterpolationSearch.interpolationSearch(sub, 2, 4, 70), "Interp subrange after hi (70)");
        assertEquals(-1, InterpolationSearch.interpolationSearch(sub, 2, 4, 35), "Interp subrange gap");
        assertEquals(3, InterpolationSearch.interpolationSearch(sub, 3, 3, 40), "Interp single-element subrange hit");
        assertEquals(-1, InterpolationSearch.interpolationSearch(sub, 3, 3, 30), "Interp single-element subrange miss");

        // Exhaustive check on small arrays n = 1..64 with quadratic (non-uniform) spacing.
        for (int n = 1; n <= 64; n++) {
            int[] arr = new int[n];
            for (int i = 0; i < n; i++) {
                arr[i] = i * i * 2 + 1;
            }
            for (int i = 0; i < n; i++) {
                assertEquals(
                    i,
                    InterpolationSearch.interpolationSearch(arr, 0, n - 1, arr[i]),
                    "Interp non-uniform hit n=" + n + " i=" + i
                );
                assertEquals(
                    -1,
                    InterpolationSearch.interpolationSearch(arr, 0, n - 1, arr[i] - 1),
                    "Interp non-uniform miss below n=" + n + " i=" + i
                );
                assertEquals(
                    -1,
                    InterpolationSearch.interpolationSearch(arr, 0, n - 1, arr[i] + 1),
                    "Interp non-uniform miss above n=" + n + " i=" + i
                );
            }
        }
    }

    private static void testRadixSort() {
        RadixSort.radixsort(null);
        passedAssertions++;

        int[] empty = {};
        RadixSort.radixsort(empty);
        assertArrayEquals(new int[]{}, empty, "RadixSort empty");

        // Regression for 32-bit int exp overflow when max >= 1_000_000_000.
        int[] large = {
            Integer.MAX_VALUE, 1_000_000_000, 0, 42, 1_410_065_408,
            1_500_000_000, Integer.MAX_VALUE - 1, 999_999_999, 0
        };
        int[] expected = large.clone();
        Arrays.sort(expected);
        RadixSort.radixsort(large);
        assertArrayEquals(expected, large, "RadixSort large non-negative ints up to Integer.MAX_VALUE");
    }

    public static void main(String[] args) {
        testSelectionSort();
        testUniformBinarySearch();
        testInterpolationSearch();
        testRadixSort();
        System.out.println("All AlgorithmTests passed (" + passedAssertions + " assertions).");
    }
}
