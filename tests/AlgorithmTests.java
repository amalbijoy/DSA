import java.util.Arrays;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.ToIntBiFunction;

/**
 * Zero-dependency behavioral test suite covering all 14 searching and sorting
 * algorithm implementations in this repository.
 */
public class AlgorithmTests {
    // =========================================================================
    // Shared test suites
    // =========================================================================

    private static void verifyGeneralSort(String name, Consumer<int[]> sorter, long seed) {
        // Null and empty arrays must not throw.
        sorter.accept(null);
        TestSupport.recordPass();

        int[] empty = {};
        sorter.accept(empty);
        TestSupport.assertArrayEquals(new int[]{}, empty, name + " empty array");

        // Single-element arrays including extreme values.
        int[][] singles = {{42}, {0}, {-1}, {Integer.MIN_VALUE}, {Integer.MAX_VALUE}};
        for (int[] arr : singles) {
            int[] expected = arr.clone();
            sorter.accept(arr);
            TestSupport.assertArrayEquals(expected, arr, name + " single element");
        }

        // Two-element arrays (already sorted, swapped, equal, extremes).
        int[][] pairs = {
            {1, 2}, {2, 1}, {5, 5}, {Integer.MAX_VALUE, Integer.MIN_VALUE},
            {Integer.MIN_VALUE, Integer.MAX_VALUE}, {-1, 0}, {0, -1}
        };
        for (int[] arr : pairs) {
            int[] expected = arr.clone();
            Arrays.sort(expected);
            sorter.accept(arr);
            TestSupport.assertArrayEquals(expected, arr, name + " two elements");
        }

        // Already sorted.
        int[] sorted = {-100, -10, -1, 0, 1, 10, 100};
        int[] sortedExpected = sorted.clone();
        sorter.accept(sorted);
        TestSupport.assertArrayEquals(sortedExpected, sorted, name + " already sorted");

        // Reverse sorted.
        int[] reverse = {9, 7, 5, 3, 1, 0, -2, -8, -50};
        int[] reverseExpected = reverse.clone();
        Arrays.sort(reverseExpected);
        sorter.accept(reverse);
        TestSupport.assertArrayEquals(reverseExpected, reverse, name + " reverse sorted");

        // All duplicates and mixed duplicates.
        int[] allEqual = {5, 5, 5, 5, 5, 5, 5};
        sorter.accept(allEqual);
        TestSupport.assertArrayEquals(new int[]{5, 5, 5, 5, 5, 5, 5}, allEqual, name + " all duplicates");

        int[] mixedDup = {3, 1, 2, 3, 1, 2, 0, 0, -1, -1, 3, -1};
        int[] mixedDupExpected = mixedDup.clone();
        Arrays.sort(mixedDupExpected);
        sorter.accept(mixedDup);
        TestSupport.assertArrayEquals(mixedDupExpected, mixedDup, name + " mixed duplicates");

        // Negative and extreme int values.
        int[] extremes = {
            Integer.MAX_VALUE, 0, Integer.MIN_VALUE, -1, 1,
            Integer.MIN_VALUE + 1, Integer.MAX_VALUE - 1, Integer.MIN_VALUE, Integer.MAX_VALUE
        };
        int[] extremesExpected = extremes.clone();
        Arrays.sort(extremesExpected);
        sorter.accept(extremes);
        TestSupport.assertArrayEquals(extremesExpected, extremes, name + " negative/extreme values");

        // Deterministic pseudo-random arrays across sizes 2..100 (full int range + small-range duplicates).
        Random rng = new Random(seed);
        for (int n = 2; n <= 100; n++) {
            int[] arr = new int[n];
            for (int i = 0; i < n; i++) {
                arr[i] = (n % 3 == 0) ? (rng.nextInt(11) - 5) : rng.nextInt();
            }
            int[] expected = arr.clone();
            Arrays.sort(expected);
            sorter.accept(arr);
            TestSupport.assertArrayEquals(expected, arr, name + " random n=" + n);
        }
    }

    private static void verifySortedSearch(
        String name,
        ToIntBiFunction<int[], Integer> searcher,
        int maxExhaustiveSize
    ) {
        // Null and empty arrays.
        TestSupport.assertEquals(-1, searcher.applyAsInt(null, 0), name + " null array");
        TestSupport.assertEquals(-1, searcher.applyAsInt(new int[]{}, 0), name + " empty array");

        // Exhaustive check for sizes n = 0..maxExhaustiveSize.
        for (int n = 0; n <= maxExhaustiveSize; n++) {
            int[] arr = new int[n];
            for (int i = 0; i < n; i++) {
                arr[i] = 2 * i + 1;
            }
            for (int i = 0; i < n; i++) {
                TestSupport.assertEquals(
                    i,
                    searcher.applyAsInt(arr, arr[i]),
                    name + " existing element n=" + n + " i=" + i
                );
            }
            for (int gap = 0; gap <= 2 * n; gap += 2) {
                TestSupport.assertEquals(
                    -1,
                    searcher.applyAsInt(arr, gap),
                    name + " missing gap n=" + n + " key=" + gap
                );
            }
        }

        // Duplicates: all equal across sizes 1..16.
        for (int n = 1; n <= 16; n++) {
            int[] allEqual = new int[n];
            Arrays.fill(allEqual, 7);
            int idx = searcher.applyAsInt(allEqual, 7);
            TestSupport.assertTrue(idx >= 0 && idx < n && allEqual[idx] == 7, name + " all-duplicates found n=" + n);
            TestSupport.assertEquals(-1, searcher.applyAsInt(allEqual, 6), name + " all-duplicates below n=" + n);
            TestSupport.assertEquals(-1, searcher.applyAsInt(allEqual, 8), name + " all-duplicates above n=" + n);
        }

        // Duplicates: mixed blocks.
        int[] dupArr = {-5, -5, 0, 0, 0, 4, 4, 9, 9, 9, 9};
        for (int key : new int[]{-5, 0, 4, 9}) {
            int idx = searcher.applyAsInt(dupArr, key);
            TestSupport.assertTrue(idx >= 0 && idx < dupArr.length && dupArr[idx] == key, name + " mixed-dup key=" + key);
        }
        for (int key : new int[]{-6, -4, -1, 1, 3, 5, 8, 10}) {
            TestSupport.assertEquals(-1, searcher.applyAsInt(dupArr, key), name + " mixed-dup absent key=" + key);
        }

        // Extreme int values (Integer.MIN_VALUE / Integer.MAX_VALUE).
        int[] minOnly = {Integer.MIN_VALUE};
        TestSupport.assertEquals(0, searcher.applyAsInt(minOnly, Integer.MIN_VALUE), name + " single MIN found");
        TestSupport.assertEquals(-1, searcher.applyAsInt(minOnly, Integer.MIN_VALUE + 1), name + " single MIN absent");
        TestSupport.assertEquals(-1, searcher.applyAsInt(minOnly, Integer.MAX_VALUE), name + " single MIN absent MAX");

        int[] maxOnly = {Integer.MAX_VALUE};
        TestSupport.assertEquals(0, searcher.applyAsInt(maxOnly, Integer.MAX_VALUE), name + " single MAX found");
        TestSupport.assertEquals(-1, searcher.applyAsInt(maxOnly, Integer.MAX_VALUE - 1), name + " single MAX absent");
        TestSupport.assertEquals(-1, searcher.applyAsInt(maxOnly, Integer.MIN_VALUE), name + " single MAX absent MIN");

        int[] twoExtremes = {Integer.MIN_VALUE, Integer.MAX_VALUE};
        TestSupport.assertEquals(0, searcher.applyAsInt(twoExtremes, Integer.MIN_VALUE), name + " pair MIN");
        TestSupport.assertEquals(1, searcher.applyAsInt(twoExtremes, Integer.MAX_VALUE), name + " pair MAX");
        TestSupport.assertEquals(-1, searcher.applyAsInt(twoExtremes, 0), name + " pair 0");
        TestSupport.assertEquals(-1, searcher.applyAsInt(twoExtremes, Integer.MIN_VALUE + 1), name + " pair MIN+1");
        TestSupport.assertEquals(-1, searcher.applyAsInt(twoExtremes, Integer.MAX_VALUE - 1), name + " pair MAX-1");

        int[] extremes = {
            Integer.MIN_VALUE, Integer.MIN_VALUE + 1, -1, 0, 1, Integer.MAX_VALUE - 1, Integer.MAX_VALUE
        };
        for (int i = 0; i < extremes.length; i++) {
            TestSupport.assertEquals(i, searcher.applyAsInt(extremes, extremes[i]), name + " extremes i=" + i);
        }
        for (int absent : new int[]{Integer.MIN_VALUE + 2, -2, 2, Integer.MAX_VALUE - 2}) {
            TestSupport.assertEquals(-1, searcher.applyAsInt(extremes, absent), name + " extremes absent=" + absent);
        }
    }

    // =========================================================================
    // Searching Algorithms (5 implementations)
    // =========================================================================

    private static void testLinearSearch() {
        // Null and empty arrays.
        TestSupport.assertEquals(-1, LinearSearch.linearsearch(null, 0), "LinearSearch null");
        TestSupport.assertEquals(-1, LinearSearch.linearsearch(new int[]{}, 0), "LinearSearch empty");

        // Unsorted arrays, boundaries, first-occurrence on duplicates, extremes.
        int[] unsorted = {42, -7, Integer.MAX_VALUE, 0, -7, Integer.MIN_VALUE, 42};
        TestSupport.assertEquals(0, LinearSearch.linearsearch(unsorted, 42), "LinearSearch first boundary & duplicate");
        TestSupport.assertEquals(1, LinearSearch.linearsearch(unsorted, -7), "LinearSearch first duplicate -7");
        TestSupport.assertEquals(2, LinearSearch.linearsearch(unsorted, Integer.MAX_VALUE), "LinearSearch MAX");
        TestSupport.assertEquals(3, LinearSearch.linearsearch(unsorted, 0), "LinearSearch zero");
        TestSupport.assertEquals(5, LinearSearch.linearsearch(unsorted, Integer.MIN_VALUE), "LinearSearch MIN");
        TestSupport.assertEquals(-1, LinearSearch.linearsearch(unsorted, 99), "LinearSearch missing");

        // Single element.
        TestSupport.assertEquals(0, LinearSearch.linearsearch(new int[]{-1}, -1), "LinearSearch single hit");
        TestSupport.assertEquals(-1, LinearSearch.linearsearch(new int[]{-1}, 1), "LinearSearch single miss");

        // Also passes general sorted search checks.
        verifySortedSearch("LinearSearch", LinearSearch::linearsearch, 40);
    }

    private static void testBinarySearch() {
        verifySortedSearch("BinarySearch", BinarySearch::binarysearch, 128);

        // isSorted checks.
        TestSupport.assertTrue(BinarySearch.isSorted(null), "BinarySearch.isSorted null");
        TestSupport.assertTrue(BinarySearch.isSorted(new int[]{}), "BinarySearch.isSorted empty");
        TestSupport.assertTrue(BinarySearch.isSorted(new int[]{5}), "BinarySearch.isSorted single");
        TestSupport.assertTrue(
            BinarySearch.isSorted(new int[]{Integer.MIN_VALUE, -1, 0, 0, Integer.MAX_VALUE}),
            "BinarySearch.isSorted ascending with duplicates & extremes"
        );
        TestSupport.assertFalse(BinarySearch.isSorted(new int[]{1, 3, 2}), "BinarySearch.isSorted unsorted");
        TestSupport.assertFalse(
            BinarySearch.isSorted(new int[]{Integer.MAX_VALUE, Integer.MIN_VALUE}),
            "BinarySearch.isSorted descending extremes"
        );
    }

    private static void testFibonacciSearch() {
        verifySortedSearch("FibonacciSearch", FibonacciSearch::fibonaccisearch, 128);

        // Fibonacci boundary sizes: F_k - 1, F_k, F_k + 1 for several k.
        int[] fibEdgeSizes = {143, 144, 145, 232, 233, 234, 376, 377, 378, 609, 610, 611};
        for (int n : fibEdgeSizes) {
            int[] arr = new int[n];
            for (int i = 0; i < n; i++) {
                arr[i] = 2 * i + 1;
            }
            for (int probe : new int[]{0, 1, n / 2, n - 2, n - 1}) {
                TestSupport.assertEquals(
                    probe,
                    FibonacciSearch.fibonaccisearch(arr, arr[probe]),
                    "FibonacciSearch fib-edge hit n=" + n + " i=" + probe
                );
            }
            TestSupport.assertEquals(-1, FibonacciSearch.fibonaccisearch(arr, 0), "FibonacciSearch fib-edge below n=" + n);
            TestSupport.assertEquals(-1, FibonacciSearch.fibonaccisearch(arr, 2 * n), "FibonacciSearch fib-edge above n=" + n);
            TestSupport.assertEquals(-1, FibonacciSearch.fibonaccisearch(arr, arr[n / 2] + 1), "FibonacciSearch fib-edge mid-gap n=" + n);
        }

        TestSupport.assertTrue(FibonacciSearch.isSorted(null), "FibonacciSearch.isSorted null");
        TestSupport.assertTrue(FibonacciSearch.isSorted(new int[]{1, 1, 2}), "FibonacciSearch.isSorted sorted");
        TestSupport.assertFalse(FibonacciSearch.isSorted(new int[]{2, 1}), "FibonacciSearch.isSorted unsorted");
    }

    private static void verifyUniformBinarySearchExhaustive(int n) {
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) {
            arr[i] = 2 * i + 1; // 1, 3, 5, ..., 2n - 1
        }
        for (int i = 0; i < n; i++) {
            int idx = UniformBinarySearch.binunisearch(arr, arr[i]);
            TestSupport.assertEquals(i, idx, "UBS existing element n=" + n + " i=" + i);
        }
        for (int gap = 0; gap <= 2 * n; gap += 2) {
            int idx = UniformBinarySearch.binunisearch(arr, gap);
            TestSupport.assertEquals(-1, idx, "UBS missing gap n=" + n + " key=" + gap);
        }
    }

    private static void testUniformBinarySearch() {
        verifySortedSearch("UniformBinarySearch", UniformBinarySearch::binunisearch, 256);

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
            TestSupport.assertEquals(i, UniformBinarySearch.binunisearch(demoArr, demoArr[i]), "UBS demo found i=" + i);
        }
        int[] demoAbsent = {Integer.MIN_VALUE, 1, 3, 6, 10, 15, 22, 24, 50, 71, 90, 92, Integer.MAX_VALUE};
        for (int key : demoAbsent) {
            TestSupport.assertEquals(-1, UniformBinarySearch.binunisearch(demoArr, key), "UBS demo absent key=" + key);
        }

        // Verify delta table uses overflow-safe 64-bit arithmetic at large n up to Integer.MAX_VALUE.
        for (int largeN : new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE - 1, 1 << 30, (1 << 30) - 1}) {
            int[] deltas = UniformBinarySearch.buildDeltaTable(largeN);
            TestSupport.assertTrue(deltas.length > 0, "UBS delta table non-empty for n=" + largeN);
            TestSupport.assertEquals((int) (((long) largeN + 1L) / 2L), deltas[0], "UBS delta[0] for n=" + largeN);
            TestSupport.assertEquals(1, deltas[deltas.length - 1], "UBS last delta == 1 for n=" + largeN);
            long sum = 0L;
            for (int d : deltas) {
                TestSupport.assertTrue(d > 0, "UBS delta positive for n=" + largeN);
                sum += d;
            }
            TestSupport.assertEquals((long) largeN, sum, "UBS delta telescoping sum == n for n=" + largeN);
        }

        TestSupport.assertEquals(0, UniformBinarySearch.buildDeltaTable(0).length, "UBS delta table n=0");
        TestSupport.assertEquals(0, UniformBinarySearch.buildDeltaTable(-5).length, "UBS delta table n<0");
        TestSupport.assertTrue(UniformBinarySearch.isSorted(new int[]{-3, 0, 5}), "UBS isSorted sorted");
        TestSupport.assertFalse(UniformBinarySearch.isSorted(new int[]{5, 0}), "UBS isSorted unsorted");
    }

    private static void testInterpolationSearch() {
        // Null and empty arrays.
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(null, 0, 0, 5), "Interp null array");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(new int[]{}, 0, -1, 5), "Interp empty array");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(new int[]{}, 0, 0, 5), "Interp empty bad hi");

        // Invalid lo/hi bounds must return -1 without throwing ArrayIndexOutOfBoundsException.
        int[] sample = {10, 20, 30, 40, 50};
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(sample, -1, 4, 20), "Interp lo < 0");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(sample, 0, 5, 20), "Interp hi >= len");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(sample, 3, 1, 20), "Interp lo > hi");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(sample, -5, -1, 10), "Interp both negative");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(sample, 5, 10, 50), "Interp both past end");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(sample, Integer.MIN_VALUE, 4, 20), "Interp lo=MIN");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(sample, 0, Integer.MAX_VALUE, 20), "Interp hi=MAX");

        // Extreme integer ranges (regression for 32-bit int subtraction overflow).
        int[] threeExtremes = {Integer.MIN_VALUE, 0, Integer.MAX_VALUE};
        TestSupport.assertEquals(0, InterpolationSearch.interpolationSearch(threeExtremes, 0, 2, Integer.MIN_VALUE), "Interp 3-ext MIN");
        TestSupport.assertEquals(1, InterpolationSearch.interpolationSearch(threeExtremes, 0, 2, 0), "Interp 3-ext 0");
        TestSupport.assertEquals(2, InterpolationSearch.interpolationSearch(threeExtremes, 0, 2, Integer.MAX_VALUE), "Interp 3-ext MAX");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(threeExtremes, 0, 2, Integer.MIN_VALUE + 1), "Interp 3-ext MIN+1");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(threeExtremes, 0, 2, Integer.MAX_VALUE - 1), "Interp 3-ext MAX-1");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(threeExtremes, 0, 2, -1), "Interp 3-ext -1");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(threeExtremes, 0, 2, 1), "Interp 3-ext 1");

        // Standard sorted-search matrix.
        verifySortedSearch(
            "InterpolationSearch",
            (arr, key) -> arr == null
                ? InterpolationSearch.interpolationSearch(null, 0, 0, key)
                : InterpolationSearch.interpolationSearch(arr, 0, arr.length - 1, key),
            64
        );

        // Highly skewed arrays (regression for StackOverflowError from deep recursion).
        int skewedSize = 50_000;
        int[] skewedHigh = new int[skewedSize];
        for (int i = 0; i < skewedSize - 1; i++) {
            skewedHigh[i] = i;
        }
        skewedHigh[skewedSize - 1] = Integer.MAX_VALUE;
        TestSupport.assertEquals(
            skewedSize - 2,
            InterpolationSearch.interpolationSearch(skewedHigh, 0, skewedSize - 1, skewedSize - 2),
            "Interp skewed-high worst-case found"
        );
        TestSupport.assertEquals(
            -1,
            InterpolationSearch.interpolationSearch(skewedHigh, 0, skewedSize - 1, skewedSize - 1),
            "Interp skewed-high worst-case missing"
        );
        TestSupport.assertEquals(
            skewedSize - 1,
            InterpolationSearch.interpolationSearch(skewedHigh, 0, skewedSize - 1, Integer.MAX_VALUE),
            "Interp skewed-high MAX"
        );
        TestSupport.assertEquals(
            0,
            InterpolationSearch.interpolationSearch(skewedHigh, 0, skewedSize - 1, 0),
            "Interp skewed-high 0"
        );

        int[] skewedLow = new int[skewedSize];
        skewedLow[0] = Integer.MIN_VALUE;
        for (int i = 1; i < skewedSize; i++) {
            skewedLow[i] = Integer.MAX_VALUE - (skewedSize - 1 - i);
        }
        TestSupport.assertEquals(
            1,
            InterpolationSearch.interpolationSearch(skewedLow, 0, skewedSize - 1, skewedLow[1]),
            "Interp skewed-low worst-case found"
        );
        TestSupport.assertEquals(
            -1,
            InterpolationSearch.interpolationSearch(skewedLow, 0, skewedSize - 1, skewedLow[1] - 1),
            "Interp skewed-low worst-case missing"
        );
        TestSupport.assertEquals(
            0,
            InterpolationSearch.interpolationSearch(skewedLow, 0, skewedSize - 1, Integer.MIN_VALUE),
            "Interp skewed-low MIN"
        );

        // Subrange [lo, hi] bounds.
        int[] sub = {10, 20, 30, 40, 50, 60, 70};
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(sub, 2, 4, 10), "Interp subrange before lo (10)");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(sub, 2, 4, 20), "Interp subrange before lo (20)");
        TestSupport.assertEquals(2, InterpolationSearch.interpolationSearch(sub, 2, 4, 30), "Interp subrange at lo");
        TestSupport.assertEquals(3, InterpolationSearch.interpolationSearch(sub, 2, 4, 40), "Interp subrange middle");
        TestSupport.assertEquals(4, InterpolationSearch.interpolationSearch(sub, 2, 4, 50), "Interp subrange at hi");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(sub, 2, 4, 60), "Interp subrange after hi (60)");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(sub, 2, 4, 70), "Interp subrange after hi (70)");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(sub, 2, 4, 35), "Interp subrange gap");
        TestSupport.assertEquals(3, InterpolationSearch.interpolationSearch(sub, 3, 3, 40), "Interp single-element subrange hit");
        TestSupport.assertEquals(-1, InterpolationSearch.interpolationSearch(sub, 3, 3, 30), "Interp single-element subrange miss");

        // Exhaustive check on small arrays n = 1..64 with quadratic (non-uniform) spacing.
        for (int n = 1; n <= 64; n++) {
            int[] arr = new int[n];
            for (int i = 0; i < n; i++) {
                arr[i] = i * i * 2 + 1;
            }
            for (int i = 0; i < n; i++) {
                TestSupport.assertEquals(
                    i,
                    InterpolationSearch.interpolationSearch(arr, 0, n - 1, arr[i]),
                    "Interp non-uniform hit n=" + n + " i=" + i
                );
                TestSupport.assertEquals(
                    -1,
                    InterpolationSearch.interpolationSearch(arr, 0, n - 1, arr[i] - 1),
                    "Interp non-uniform miss below n=" + n + " i=" + i
                );
                TestSupport.assertEquals(
                    -1,
                    InterpolationSearch.interpolationSearch(arr, 0, n - 1, arr[i] + 1),
                    "Interp non-uniform miss above n=" + n + " i=" + i
                );
            }
        }

        TestSupport.assertTrue(InterpolationSearch.isSorted(new int[]{-10, 0, 10}), "Interp isSorted sorted");
        TestSupport.assertFalse(InterpolationSearch.isSorted(new int[]{10, 0}), "Interp isSorted unsorted");
    }

    // =========================================================================
    // Sorting Algorithms (9 implementations)
    // =========================================================================

    private static void testBubbleSort() {
        verifyGeneralSort("BubbleSort", BubbleSort::bubblesort, 20260401L);
    }

    private static void testSelectionSort() {
        verifyGeneralSort("SelectionSort", SelectionSort::selectionsort, 20260417L);
    }

    private static void testInsertionSort() {
        verifyGeneralSort("InsertionSort", InsertionSort::insertionsort, 20260402L);
    }

    private static void testShellSort() {
        verifyGeneralSort("ShellSort", ShellSort::shellSort, 20260403L);
    }

    private static void testHeapSort() {
        HeapSort heapSort = new HeapSort();
        verifyGeneralSort("HeapSort", heapSort::sort, 20260404L);

        // Guarded direct heapify calls must not throw on null or out-of-range bounds.
        heapSort.heapify(null, 5, 0);
        heapSort.heapify(new int[]{1, 2, 3}, 0, 0);
        heapSort.heapify(new int[]{1, 2, 3}, 5, 0);
        heapSort.heapify(new int[]{1, 2, 3}, 3, -1);
        heapSort.heapify(new int[]{1, 2, 3}, 3, 3);
        TestSupport.recordPass();
    }

    private static void testMergeSort() {
        verifyGeneralSort(
            "MergeSort",
            arr -> MergeSort.mergeSort(arr, 0, arr == null ? 0 : arr.length - 1),
            20260405L
        );

        // Subrange sorting leaves prefix and suffix untouched.
        int[] arr = {99, 5, 1, 4, 2, 3, -99};
        MergeSort.mergeSort(arr, 1, 5);
        TestSupport.assertArrayEquals(new int[]{99, 1, 2, 3, 4, 5, -99}, arr, "MergeSort subrange");

        // Invalid bounds throw IllegalArgumentException.
        TestSupport.assertThrows(
            IllegalArgumentException.class,
            () -> MergeSort.mergeSort(new int[]{3, 2, 1}, -1, 2),
            "MergeSort negative left"
        );
        TestSupport.assertThrows(
            IllegalArgumentException.class,
            () -> MergeSort.mergeSort(new int[]{3, 2, 1}, 0, 3),
            "MergeSort right >= length"
        );
        TestSupport.assertThrows(
            IllegalArgumentException.class,
            () -> MergeSort.merge(new int[]{1, 2}, 0, 2, 1),
            "MergeSort.merge invalid bounds"
        );
    }

    private static void testQuickSortHoare() {
        verifyGeneralSort(
            "QuickSort_Hoare",
            arr -> QuickSort_Hoare.quicksortrecursion(arr, 0, arr == null ? 0 : arr.length - 1),
            20260406L
        );

        // Subrange sorting leaves prefix and suffix untouched.
        int[] arr = {50, 9, 3, 7, 1, 5, -50};
        QuickSort_Hoare.quicksortrecursion(arr, 1, 5);
        TestSupport.assertArrayEquals(new int[]{50, 1, 3, 5, 7, 9, -50}, arr, "QuickSort_Hoare subrange");

        // Large sorted and all-duplicate inputs (no stack overflow).
        int[] bigSorted = new int[20_000];
        for (int i = 0; i < bigSorted.length; i++) {
            bigSorted[i] = i - 10_000;
        }
        int[] bigSortedExpected = bigSorted.clone();
        QuickSort_Hoare.quicksortrecursion(bigSorted, 0, bigSorted.length - 1);
        TestSupport.assertArrayEquals(bigSortedExpected, bigSorted, "QuickSort_Hoare large sorted");

        int[] bigDup = new int[20_000];
        Arrays.fill(bigDup, -42);
        QuickSort_Hoare.quicksortrecursion(bigDup, 0, bigDup.length - 1);
        TestSupport.assertEquals(-42, bigDup[0], "QuickSort_Hoare large all-duplicates head");
        TestSupport.assertEquals(-42, bigDup[bigDup.length - 1], "QuickSort_Hoare large all-duplicates tail");

        // Invalid bounds throw IllegalArgumentException.
        TestSupport.assertThrows(
            IllegalArgumentException.class,
            () -> QuickSort_Hoare.quicksortrecursion(new int[]{3, 2, 1}, -1, 2),
            "QuickSort_Hoare negative low"
        );
        TestSupport.assertThrows(
            IllegalArgumentException.class,
            () -> QuickSort_Hoare.quicksortrecursion(new int[]{3, 2, 1}, 0, 3),
            "QuickSort_Hoare high >= length"
        );
    }

    private static void testQuickSortLomuto() {
        verifyGeneralSort(
            "QuickSort_Lomuto",
            arr -> QuickSort_Lomuto.quickSort(arr, 0, arr == null ? 0 : arr.length - 1),
            20260407L
        );

        // Subrange sorting leaves prefix and suffix untouched.
        int[] arr = {50, 9, 3, 7, 1, 5, -50};
        QuickSort_Lomuto.quickSort(arr, 1, 5);
        TestSupport.assertArrayEquals(new int[]{50, 1, 3, 5, 7, 9, -50}, arr, "QuickSort_Lomuto subrange");

        // Regression: tail-call elimination prevents StackOverflowError on worst-case sorted/all-equal arrays.
        int[] worstSorted = new int[10_000];
        for (int i = 0; i < worstSorted.length; i++) {
            worstSorted[i] = i;
        }
        int[] worstExpected = worstSorted.clone();
        QuickSort_Lomuto.quickSort(worstSorted, 0, worstSorted.length - 1);
        TestSupport.assertArrayEquals(worstExpected, worstSorted, "QuickSort_Lomuto large sorted no StackOverflow");

        int[] worstDup = new int[10_000];
        Arrays.fill(worstDup, 7);
        QuickSort_Lomuto.quickSort(worstDup, 0, worstDup.length - 1);
        TestSupport.assertEquals(7, worstDup[0], "QuickSort_Lomuto large duplicates head");
        TestSupport.assertEquals(7, worstDup[worstDup.length - 1], "QuickSort_Lomuto large duplicates tail");

        // Invalid bounds throw IllegalArgumentException.
        TestSupport.assertThrows(
            IllegalArgumentException.class,
            () -> QuickSort_Lomuto.quickSort(new int[]{3, 2, 1}, -1, 2),
            "QuickSort_Lomuto negative low"
        );
        TestSupport.assertThrows(
            IllegalArgumentException.class,
            () -> QuickSort_Lomuto.quickSort(new int[]{3, 2, 1}, 0, 3),
            "QuickSort_Lomuto high >= length"
        );
    }

    private static void testRadixSort() {
        // Null and empty arrays.
        RadixSort.radixsort(null);
        TestSupport.recordPass();

        int[] empty = {};
        RadixSort.radixsort(empty);
        TestSupport.assertArrayEquals(new int[]{}, empty, "RadixSort empty");

        // Single elements (0, positive, Integer.MAX_VALUE).
        for (int val : new int[]{0, 1, 42, Integer.MAX_VALUE}) {
            int[] single = {val};
            RadixSort.radixsort(single);
            TestSupport.assertArrayEquals(new int[]{val}, single, "RadixSort single=" + val);
        }

        // All zeros, sorted, reverse, duplicates.
        int[] zeros = {0, 0, 0, 0};
        RadixSort.radixsort(zeros);
        TestSupport.assertArrayEquals(new int[]{0, 0, 0, 0}, zeros, "RadixSort all zeros");

        int[] reverse = {9999, 1000, 500, 100, 10, 9, 1, 0};
        int[] reverseExpected = reverse.clone();
        Arrays.sort(reverseExpected);
        RadixSort.radixsort(reverse);
        TestSupport.assertArrayEquals(reverseExpected, reverse, "RadixSort reverse");

        int[] duplicates = {170, 45, 75, 90, 802, 24, 2, 66, 45, 0, 802, 0};
        int[] dupExpected = duplicates.clone();
        Arrays.sort(dupExpected);
        RadixSort.radixsort(duplicates);
        TestSupport.assertArrayEquals(dupExpected, duplicates, "RadixSort duplicates");

        // Regression for 32-bit int exp overflow when max >= 1_000_000_000.
        int[] large = {
            Integer.MAX_VALUE, 1_000_000_000, 0, 42, 1_410_065_408,
            1_500_000_000, Integer.MAX_VALUE - 1, 999_999_999, 0
        };
        int[] expected = large.clone();
        Arrays.sort(expected);
        RadixSort.radixsort(large);
        TestSupport.assertArrayEquals(expected, large, "RadixSort large non-negative ints up to Integer.MAX_VALUE");

        // Seeded random non-negative arrays.
        Random rng = new Random(20260408L);
        for (int n = 2; n <= 100; n++) {
            int[] arr = new int[n];
            for (int i = 0; i < n; i++) {
                arr[i] = rng.nextInt() & Integer.MAX_VALUE; // [0, Integer.MAX_VALUE]
            }
            int[] exp = arr.clone();
            Arrays.sort(exp);
            RadixSort.radixsort(arr);
            TestSupport.assertArrayEquals(exp, arr, "RadixSort random non-negative n=" + n);
        }

        // Negative values must be rejected explicitly (not AIOOBE or silently left unsorted!).
        TestSupport.assertFalse(RadixSort.containsNegative(null), "RadixSort.containsNegative null");
        TestSupport.assertFalse(RadixSort.containsNegative(new int[]{0, 1, Integer.MAX_VALUE}), "RadixSort.containsNegative non-negative");
        TestSupport.assertTrue(RadixSort.containsNegative(new int[]{0, -1, 5}), "RadixSort.containsNegative mixed");
        TestSupport.assertTrue(RadixSort.containsNegative(new int[]{Integer.MIN_VALUE}), "RadixSort.containsNegative MIN");

        TestSupport.assertThrows(
            IllegalArgumentException.class,
            () -> RadixSort.radixsort(new int[]{-5, -1, -10}),
            "RadixSort all-negative must throw IllegalArgumentException"
        );
        TestSupport.assertThrows(
            IllegalArgumentException.class,
            () -> RadixSort.radixsort(new int[]{10, -3, 2}),
            "RadixSort mixed-negative must throw IllegalArgumentException"
        );
        TestSupport.assertThrows(
            IllegalArgumentException.class,
            () -> RadixSort.radixsort(new int[]{Integer.MIN_VALUE, 0, Integer.MAX_VALUE}),
            "RadixSort MIN_VALUE must throw IllegalArgumentException"
        );
        TestSupport.assertThrows(
            IllegalArgumentException.class,
            () -> RadixSort.getMax(null),
            "RadixSort.getMax null"
        );
        TestSupport.assertThrows(
            IllegalArgumentException.class,
            () -> RadixSort.getMax(new int[]{}),
            "RadixSort.getMax empty"
        );
        TestSupport.assertThrows(
            IllegalArgumentException.class,
            () -> RadixSort.countSort(new int[]{1, 2}, 0),
            "RadixSort.countSort exp <= 0"
        );
    }

    public static void main(String[] args) {
        TestSupport.resetCount();
        // Searching (5)
        testLinearSearch();
        testBinarySearch();
        testFibonacciSearch();
        testUniformBinarySearch();
        testInterpolationSearch();
        // Sorting (9)
        testBubbleSort();
        testSelectionSort();
        testInsertionSort();
        testShellSort();
        testHeapSort();
        testMergeSort();
        testQuickSortHoare();
        testQuickSortLomuto();
        testRadixSort();
        System.out.println(
            "All AlgorithmTests passed (14/14 algorithms, "
                + TestSupport.getPassedAssertions() + " assertions)."
        );
    }
}
