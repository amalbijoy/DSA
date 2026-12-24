import java.util.*;
import java.util.PriorityQueue;

public class Dijkstra {
    private static void validateVertex(ArrayList<ArrayList<int[]>> adj, int vertex, String name) {
        if (adj == null) {
            throw new IllegalArgumentException("Adjacency list cannot be null.");
        }
        if (vertex < 0 || vertex >= adj.size()) {
            throw new IllegalArgumentException(name + " index out of bounds: " + vertex);
        }
    }
/**
* Adds an undirected weighted edge between vertices {@code u} and {@code v}.
*
* <p>This inserts both {@code u -> v} and {@code v -> u} into the adjacency list.
*/
    static void addUndirectedEdge(ArrayList<ArrayList<int[]>> adj, int u, int v, int w) {
        validateVertex(adj, u, "Source vertex");
        validateVertex(adj, v, "Destination vertex");
        adj.get(u).add(new int[]{v, w});
        if (u != v) {
            adj.get(v).add(new int[]{u, w});
        }
    }
/**
* Adds a directed weighted edge from {@code u} to {@code v}.
*
* <p>This inserts only {@code u -> v}. No reverse edge is added.
*/
    static void addDirectedEdge(ArrayList<ArrayList<int[]>> adj, int u, int v, int w) {
        validateVertex(adj, u, "Source vertex");
        validateVertex(adj, v, "Destination vertex");
        adj.get(u).add(new int[]{v, w});
    }
/**
* Computes shortest paths from {@code src} with Dijkstra's algorithm.
*
* <p>Precondition: all edge weights in {@code adj} must be non-negative.
*/
    static long[] dijkstra(ArrayList<ArrayList<int[]>> adj, int src) {
        validateVertex(adj, src, "Source vertex");
        int n = adj.size();
        for (ArrayList<int[]> edges : adj) {
            if (edges == null) {
                continue;
            }
            for (int[] edge : edges) {
                if (edge == null || edge.length < 2) {
                    throw new IllegalArgumentException("Each edge must be a {target, weight} pair.");
                }
                int v = edge[0];
                int w = edge[1];
                if (v < 0 || v >= n) {
                    throw new IllegalArgumentException("Destination vertex index out of bounds: " + v);
                }
                if (w < 0) {
                    throw new IllegalArgumentException("Dijkstra requires non-negative edge weights");
                }
            }
        }
        long[] dist = new long[n];
        Arrays.fill(dist, Long.MAX_VALUE);
        dist[src] = 0;
        PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
        pq.offer(new long[]{0, src});
        while (!pq.isEmpty()) {
            long[] top = pq.poll();
            long d = top[0];
            int u = (int) top[1];
            if (d > dist[u]) continue;
            ArrayList<int[]> edges = adj.get(u);
            if (edges == null) continue;
            for (int[] edge : edges) {
                int v = edge[0];
                int w = edge[1];
                if (dist[u] <= Long.MAX_VALUE - w && dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    pq.offer(new long[]{dist[v], v});
                }
            }
        }
        return dist;
    }
    public static void main(String[] args) {
        int V = 5;
        ArrayList<ArrayList<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < V; i++) {
            adj.add(new ArrayList<>());
        }
        // This example graph is undirected, so we use addUndirectedEdge(...).
        addUndirectedEdge(adj, 0, 1, 2);
        addUndirectedEdge(adj, 0, 2, 4);
        addUndirectedEdge(adj, 1, 2, 1);
        addUndirectedEdge(adj, 1, 3, 7);
        addUndirectedEdge(adj, 2, 4, 3);
        addUndirectedEdge(adj, 3, 4, 1);
        long[] result = dijkstra(adj, 0);
        System.out.println(Arrays.toString(result));
    }
}
