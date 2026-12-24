import java.util.*;
class SuffixNode {
    SuffixNode[] children = new SuffixNode[26];
    boolean isEnd;
    SuffixNode() {
        isEnd = false;
    }
}
public class SuffixTrie {
    SuffixNode root;
    public SuffixTrie() {
        root = new SuffixNode();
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
        SuffixNode curr = root;
        for (int index : indices) {
            if (curr.children[index] == null) {
                curr.children[index] = new SuffixNode();
            }
            curr = curr.children[index];
        }
        curr.isEnd = true;
    }
    public void buildSuffixTrie(String text) {
        int[] indices = toValidatedIndices(text, "Text");
        for (int start = 0; start < indices.length; start++) {
            SuffixNode curr = root;
            for (int i = start; i < indices.length; i++) {
                int index = indices[i];
                if (curr.children[index] == null) {
                    curr.children[index] = new SuffixNode();
                }
                curr = curr.children[index];
            }
            curr.isEnd = true;
        }
    }
    public boolean search(String pattern) {
        int[] indices = toValidatedIndices(pattern, "Pattern");
        SuffixNode curr = root;
        for (int index : indices) {
            if (curr.children[index] == null) {
                return false;
            }
            curr = curr.children[index];
        }
        return true;
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        SuffixTrie trie = new SuffixTrie();
        System.out.print("Enter a string: ");
        String text = sc.nextLine();
        trie.buildSuffixTrie(text);
        System.out.print("Enter substring to search: ");
        String pattern = sc.nextLine();
        System.out.println("Substring exists: " + trie.search(pattern));
        sc.close();
    }
}
