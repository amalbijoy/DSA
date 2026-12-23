import java.util.Scanner;
import java.util.Arrays;

public class InterpolationSearch {
/*
* Edge-case behavior:
* - Negative size is rejected.
* - Size 0 exits early with "Nothing to Search.".
* - Null/empty arrays return not found (-1).
*/
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter the length of the Array: ");
        int n = sc.nextInt();
        if (n < 0) {
            System.out.println("Invalid input: size cannot be negative.");
            sc.close();
            return;
        }
        if (n == 0) {
            System.out.println("Nothing to Search.");
            sc.close();
            return;
        }
        System.out.println("Enter Array elements in ascending (sorted) order: ");
        int arr[] = new int[n];
        for (int i = 0; i < n; i++) {
            arr[i] = sc.nextInt();
        }
        System.out.println("Entered Array: " + Arrays.toString(arr));
        if (!isSorted(arr)) {
            System.out.println("Invalid input: Interpolation Search requires a sorted Array in ascending order.");
            sc.close();
            return;
        }
        System.out.println("Enter the key element to be Found: ");
        int key = sc.nextInt();
        int result = interpolationSearch(arr, 0, arr.length - 1, key);
        if (result != -1) {
            System.out.println("Element " + key + " Found at Index: " + result);
        } else {
            System.out.println("Element " + key + " was NOT Found in the entered Array.");
        }
        sc.close();
    }
    public static int interpolationSearch(int arr[], int lo, int hi, int x) {
        if (arr == null || arr.length == 0 || lo < 0 || hi >= arr.length || lo > hi) {
            return -1;
        }
        while (lo <= hi && x >= arr[lo] && x <= arr[hi]) {
            if (arr[lo] == arr[hi]) {
                return arr[lo] == x ? lo : -1;
            }
            // Widen operands to 64-bit long before subtracting to prevent 32-bit int
            // overflow across extreme int ranges (e.g. Integer.MIN_VALUE..Integer.MAX_VALUE).
            // Since 0 <= indexSpan <= Integer.MAX_VALUE - 1 and
            // 0 <= keyOffset <= valueRange <= (2^32 - 1),
            // indexSpan * keyOffset <= (2^31 - 2) * (2^32 - 1) < Long.MAX_VALUE.
            long indexSpan = (long) hi - lo;
            long keyOffset = (long) x - arr[lo];
            long valueRange = (long) arr[hi] - arr[lo];
            int pos = (int) (lo + (indexSpan * keyOffset) / valueRange);
            if (arr[pos] == x) {
                return pos;
            }
            if (arr[pos] < x) {
                lo = pos + 1;
            } else {
                hi = pos - 1;
            }
        }
        return -1;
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