import java.util.Scanner;
import java.util.Arrays;

public class QuickSort_Lomuto {
    public static int partition(int[] array, int low, int high) {
        if (array == null || low < 0 || high >= array.length || low > high) {
            throw new IllegalArgumentException("Invalid partition bounds: [" + low + ", " + high + "]");
        }
        int pivot = array[high]; 
        int i = low - 1; 
        for (int j = low; j < high; j++) {
            if (array[j] <= pivot) {
                i++;
                int temp = array[i];
                array[i] = array[j];
                array[j] = temp;
            }
        }
        int temp = array[i + 1];
        array[i + 1] = array[high];
        array[high] = temp;
        return i + 1;
    }
    public static void quickSort(int[] array, int low, int high) {
        if (array == null || array.length == 0 || low >= high) {
            return;
        }
        if (low < 0 || high >= array.length) {
            throw new IllegalArgumentException("Bounds out of range: [" + low + ", " + high + "] for length " + array.length);
        }
        // Recurse on the smaller partition and iterate on the larger one to bound
        // call-stack depth to O(log n) even on sorted or all-duplicate inputs.
        while (low < high) {
            int pi = partition(array, low, high);
            if (pi - low < high - pi) {
                quickSort(array, low, pi - 1);
                low = pi + 1;
            } else {
                quickSort(array, pi + 1, high);
                high = pi - 1;
            }
        }
    }
/*
* Edge-case behavior:
* - Negative size is rejected.
* - Size 0 exits early with "Nothing to Sort.".
* - Null/empty arrays stop recursion immediately.
*/
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter the number of elements: ");
        int n = scanner.nextInt();
        if (n < 0) {
            System.out.println("Invalid input: size cannot be negative.");
            scanner.close();
            return;
        }
        if (n == 0) {
            System.out.println("Nothing to Sort.");
            scanner.close();
            return;
        }
        int[] array = new int[n];
        System.out.println("Enter the elements: ");
        for (int i = 0; i < n; i++) {
            array[i] = scanner.nextInt();
        }
        quickSort(array, 0, n - 1);
        System.out.println("Sorted Array in ascending order: " + Arrays.toString(array));
        scanner.close();
    }
}