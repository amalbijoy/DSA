import java.util.Scanner;
import java.util.Arrays;

public class UniformBinarySearch {
/*
* Edge-case behavior:
* - Negative size is rejected.
* - Size 0 exits early with "Nothing to Search.".
* - Null/empty arrays return not found (-1).
*/
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter the length of the Array: ");
        int size = sc.nextInt();
        if (size < 0) {
            System.out.println("Invalid input: size cannot be negative.");
            sc.close();
            return;
        }
        if (size == 0) {
            System.out.println("Nothing to Search.");
            runDeterministicDemo();
            sc.close();
            return;
        }
        System.out.println("Enter Array elements in ascending (sorted) order: ");
        int arr[] = new int[size];
        for (int i = 0; i < size; i++) {
            arr[i] = sc.nextInt();
        }
        System.out.println("Entered Array: " + Arrays.toString(arr));
        if (!isSorted(arr)) {
            System.out.println("Invalid input: Uniform Binary Search requires a sorted Array in ascending order.");
            runDeterministicDemo();
            sc.close();
            return;
        }
        System.out.println("Enter the key element to be Found: ");
        int key = sc.nextInt();
        int result = binunisearch(arr, key);
        if (result != -1) {
            System.out.println("Element " + key + " Found at Index: " + result);
        } else {
            System.out.println("Element " + key + " was NOT Found in the entered Array.");
        }
        runDeterministicDemo();
        sc.close();
    }
    public static int binunisearch(int[] arr, int key) {
        if (arr == null || arr.length == 0) {
            return -1;
        }
        int n = arr.length;
        int[] deltas = buildDeltaTable(n);
        // Knuth Algorithm U (TAOCP Vol. 3, 6.2.1):
        // deltas[j] = floor((n + 2^j) / 2^(j + 1)) for j >= 0 while deltas[j] > 0.
        // Probe starts at 0-based index (deltas[0] - 1) and steps by +/- deltas[step]
        // without clamping out-of-bounds probes onto a valid index.
        int probe = deltas[0] - 1;
        int step = 1;
        while (true) {
            if (probe < 0 || probe >= n) {
                return -1;
            }
            if (arr[probe] == key) {
                return probe;
            }
            if (step >= deltas.length) {
                return -1;
            }
            int move = deltas[step++];
            if (key < arr[probe]) {
                probe -= move;
            } else {
                probe += move;
            }
        }
    }
    static int[] buildDeltaTable(int n) {
        if (n <= 0) {
            return new int[0];
        }
        int[] temp = new int[32];
        int count = 0;
        long power = 1L;
        while (true) {
            long delta = ((long) n + power) / (power << 1);
            if (delta == 0) {
                break;
            }
            temp[count++] = (int) delta;
            power <<= 1;
        }

        return Arrays.copyOf(temp, count);
    }
    private static void runDeterministicDemo() {
        int[] demoArr = {2, 5, 8, 12, 16, 23, 38, 56, 72, 91};
        int foundKey = 23;
        int notFoundKey = 24;
        System.out.println("\nDeterministic UBS demonstration");
        System.out.println("Demo array: " + Arrays.toString(demoArr));
        System.out.println("Search key (Found case) " + foundKey + " -> Index: " + binunisearch(demoArr, foundKey));
        System.out.println("Search key (NOT-Found case) " + notFoundKey + " -> Index: " + binunisearch(demoArr, notFoundKey));
    }
    public static boolean isSorted(int[] arr) {
        if (arr == null || arr.length < 2) {
            return true;
        }
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] < arr[i - 1]) {
                return false;
            }
        }
        return true;
    }
}