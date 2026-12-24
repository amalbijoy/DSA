import java.util.*;

public class DFS {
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
    static void dfsUtil(int node, boolean[] visited, ArrayList<ArrayList<Integer>> adj, ArrayList<Integer> res) {
        visited[node] = true;
        res.add(node);
        ArrayList<Integer> neighbors = adj.get(node);
        if (neighbors == null) {
            return;
        }
        for (int neighbor : neighbors) {
            if (neighbor < 0 || neighbor >= adj.size()) {
                throw new IllegalArgumentException("Neighbor vertex index out of bounds: " + neighbor);
            }
            if (!visited[neighbor]) {
                dfsUtil(neighbor, visited, adj, res);
            }
        }
    }
    static ArrayList<Integer> dfs(ArrayList<ArrayList<Integer>> adj) {
        if (adj == null) {
            return new ArrayList<>();
        }
        int v = adj.size();
        boolean[] visited = new boolean[v];
        ArrayList<Integer> res = new ArrayList<>();
        for (int i = 0; i < v; i++) {
            if (!visited[i]) {
                dfsUtil(i, visited, adj, res);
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
        ArrayList<Integer> res = dfs(adj);
        System.out.println(res);
    }
}
