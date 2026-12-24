import java.util.*;
import java.util.LinkedList;
import java.util.Queue;

public class BFS {
    private static void validateVertex(ArrayList<ArrayList<Integer>> adj, int vertex, String name) {
        if (adj == null) {
            throw new IllegalArgumentException("Adjacency list cannot be null.");
        }
        if (vertex < 0 || vertex >= adj.size()) {
            throw new IllegalArgumentException(name + " index out of bounds: " + vertex);
        }
    }
    static void addEdge(ArrayList<ArrayList<Integer>> adj, int i, int j) {
        validateVertex(adj, i, "Source vertex");
        validateVertex(adj, j, "Destination vertex");
        adj.get(i).add(j);
        if (i != j) {
            adj.get(j).add(i);
        }
    }
    static ArrayList<Integer> bfs(ArrayList<ArrayList<Integer>> adj) {
        if (adj == null) {
            return new ArrayList<>();
        }
        int v = adj.size();
        // BFS forest traversal: iterate vertices in index order so disconnected
        // components are also visited in a deterministic output order.
        boolean[] visited = new boolean[v];
        ArrayList<Integer> res = new ArrayList<>();
        for (int s = 0; s < v; s++) {
            if (!visited[s]) {
                Queue<Integer> q = new LinkedList<>();
                visited[s] = true;
                q.add(s);
                while (!q.isEmpty()) {
                    int curr = q.poll();
                    res.add(curr);
                    ArrayList<Integer> neighbors = adj.get(curr);
                    if (neighbors == null) {
                        continue;
                    }
                    for (int x : neighbors) {
                        if (x < 0 || x >= v) {
                            throw new IllegalArgumentException("Neighbor vertex index out of bounds: " + x);
                        }
                        if (!visited[x]) {
                            visited[x] = true;
                            q.add(x);
                        }
                    }
                }
            }
        }
        return res;
    }
    public static void main(String[] args) {
        int v = 5;
        ArrayList<ArrayList<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < v; i++) {
            adj.add(new ArrayList<>());
        }
        addEdge(adj, 1, 2);
        addEdge(adj, 1, 0);
        addEdge(adj, 2, 0);
        addEdge(adj, 2, 3);
        addEdge(adj, 2, 4);
        ArrayList<Integer> res = bfs(adj);
        System.out.println(res);
    }
}
