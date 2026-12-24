import java.util.*;
public class SuffixArray {
    public static int[] buildSuffixArray(String word) {
        if (word == null || word.isEmpty()) {
            return new int[0];
        }
        int n = word.length();
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
        }
        Arrays.sort(order, (a, b) -> {
            int i = a;
            int j = b;
            while (i < n && j < n) {
                char ca = word.charAt(i);
                char cb = word.charAt(j);
                if (ca != cb) {
                    return Character.compare(ca, cb);
                }
                i++;
                j++;
            }
            return Integer.compare(n - i, n - j);
        });
        int[] suffixArray = new int[n];
        for (int i = 0; i < n; i++) {
            suffixArray[i] = order[i];
        }
        return suffixArray;
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter the String: ");
        String word = sc.nextLine();
        int[] suffixArray = buildSuffixArray(word);
        System.out.println("Suffix Array: " + Arrays.toString(suffixArray));
        sc.close();
    }
}
