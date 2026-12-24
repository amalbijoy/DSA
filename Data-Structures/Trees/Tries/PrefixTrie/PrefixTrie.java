import java.util.*;
class PrefixNode {
    PrefixNode[] children = new PrefixNode[26];
    int count; 
    PrefixNode() {
        count = 0;
    }
}
public class PrefixTrie {
    PrefixNode root;
    public PrefixTrie() {
        root = new PrefixNode();
    }
    private int getValidatedIndex(char ch, int position, String input) {
        if (ch >= 'A' && ch <= 'Z') {
            return ch - 'A';
        }
        if (ch >= 'a' && ch <= 'z') {
            return ch - 'a';
        }
        throw new IllegalArgumentException(
            "Invalid character '" + ch + "' at position " + position
                + " in \"" + input + "\". Please use letters a-z only."
        );
    }
    private int[] toValidatedIndices(String text, String name) {
        if (text == null) {
            throw new IllegalArgumentException(name + " cannot be null.");
        }
        int[] indices = new int[text.length()];
        for (int i = 0; i < text.length(); i++) {
            indices[i] = getValidatedIndex(text.charAt(i), i, text);
        }
        return indices;
    }
    public void insert(String word) {
        int[] indices = toValidatedIndices(word, "Word");
        PrefixNode curr = root;
        curr.count++;
        for (int index : indices) {
            if (curr.children[index] == null) {
                curr.children[index] = new PrefixNode();
            }
            curr = curr.children[index];
            curr.count++;
        }
    }
    public int countPrefix(String prefix) {
        int[] indices = toValidatedIndices(prefix, "Prefix");
        PrefixNode curr = root;
        for (int index : indices) {
            if (curr.children[index] == null) {
                return 0;
            }
            curr = curr.children[index];
        }
        return curr.count;
    }
    public static void main(String[] args) {
        PrefixTrie trie = new PrefixTrie();
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter a String: ");
        String word = sc.nextLine();
        trie.insert(word);
        System.out.print("Enter prefix to count: ");
        String query = sc.nextLine();
        int result = trie.countPrefix(query);
        System.out.println("Prefix count: " + result);
        sc.close();
    }
}
