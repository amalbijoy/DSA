import java.util.Scanner;
import java.util.Arrays;

public class QuickSort_Hoare {
/*
* Edge-case behavior:
* - Negative size is rejected.
* - Size 0 exits early with "Nothing to Sort.".
* - Null/empty arrays and one-element ranges stop recursion.
*/
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter the size of the Array: ");
        int n = sc.nextInt();
        if (n < 0) {
            System.out.println("Invalid input: size cannot be negative.");
            sc.close();
            return;
        }
        if (n == 0) {
            System.out.println("Nothing to Sort.");
            sc.close();
            return;
        }
        System.out.println("Enter Array elements: ");
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) {
            arr[i] = sc.nextInt();
        }
        System.out.println("Entered Array: " + Arrays.toString(arr));
        quicksortrecursion(arr, 0, n - 1);
        System.out.println("Sorted Array: " + Arrays.toString(arr));
        sc.close();
    }
    public static int partition(int[] arr, int low, int high){
        if (arr == null || low < 0 || high >= arr.length || low > high) {
            throw new IllegalArgumentException("Invalid partition bounds: [" + low + ", " + high + "]");
        }
        int pivot = arr[low + (high - low) / 2];
        while (low <= high) {
            while (arr[low] < pivot) {
                low++;
            }
            while (arr[high] > pivot) {
                high--;
            }
            if (low <= high) {
                int temp = arr[low];
                arr[low] = arr[high];
                arr[high] = temp;
                low++;
                high--;
            }
        }
        return low;
    }
    public static void quicksortrecursion(int[] arr, int low, int high){
        if (arr == null || arr.length == 0) {
            return;
        }
        if (low >= high) {
            return;
        }
        if (low < 0 || high >= arr.length) {
            throw new IllegalArgumentException("Bounds out of range: [" + low + ", " + high + "] for length " + arr.length);
        }
        int pi = partition(arr, low, high);
        if (low < pi-1) {
            quicksortrecursion(arr, low, pi-1);
        }
        if (high > pi) {
            quicksortrecursion(arr, pi, high);
        }
    }
}