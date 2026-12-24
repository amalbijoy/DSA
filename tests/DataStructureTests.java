import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

/**
 * Zero-dependency behavioral test suite covering all 23 data-structure
 * implementations in this repository:
 * - Graphs (5): AdjacencyList, AdjacencyMatrix, BFS, DFS, Dijkstra
 * - Hash Table (1): HashTable
 * - Linked Lists (3): LinkedList (SinglyLinkedList), DoubleLinkedList (DoublyLinkedLists),
 *   CircularLinkedList (CircularLinkedLists)
 * - Queues (4): BoundedQueue, CircularQueue (CircularArrayQueue),
 *   PriorityQueue (MaxHeapPriorityQueue), Queue
 * - Stack (1): Stack
 * - Trees & Tries (9): AVLTree, BinarySearchTree, BinaryTreeImplementation, BinaryTree,
 *   PrefixArray, PrefixTrie, SuffixArray, SuffixTrie, Trie
 */
public class DataStructureTests {
    // =========================================================================
    // Graphs (5 implementations)
    // =========================================================================

    private static void testAdjacencyList() {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            adj.add(new ArrayList<>());
        }

        AdjacencyList.addEdge(adj, 0, 1);
        AdjacencyList.addEdge(adj, 0, 2);
        AdjacencyList.addEdge(adj, 1, 2);
        AdjacencyList.addEdge(adj, 2, 3);
        TestSupport.assertEquals(List.of(1, 2), adj.get(0), "AdjacencyList vertex 0 neighbors");
        TestSupport.assertEquals(List.of(0, 2), adj.get(1), "AdjacencyList vertex 1 neighbors");
        TestSupport.assertEquals(List.of(0, 1, 3), adj.get(2), "AdjacencyList vertex 2 neighbors");
        TestSupport.assertEquals(List.of(2), adj.get(3), "AdjacencyList vertex 3 neighbors");

        // Self-loop should appear once and remove cleanly.
        AdjacencyList.addEdge(adj, 3, 3);
        TestSupport.assertEquals(List.of(2, 3), adj.get(3), "AdjacencyList self-loop added once");
        AdjacencyList.removeEdge(adj, 3, 3);
        TestSupport.assertEquals(List.of(2), adj.get(3), "AdjacencyList self-loop removed");

        // Remove existing and non-existing edges.
        AdjacencyList.removeEdge(adj, 1, 2);
        AdjacencyList.removeEdge(adj, 2, 3);
        AdjacencyList.removeEdge(adj, 0, 3); // missing edge is a no-op
        TestSupport.assertEquals(List.of(0), adj.get(1), "AdjacencyList vertex 1 after remove");
        TestSupport.assertEquals(List.of(0), adj.get(2), "AdjacencyList vertex 2 after remove");
        TestSupport.assertEquals(List.of(), adj.get(3), "AdjacencyList vertex 3 after remove");

        String out = TestSupport.captureStdout(() -> AdjacencyList.displayAdjList(adj));
        TestSupport.assertTrue(out.contains("0 --> 1 2 "), "AdjacencyList display output");

        // Null, empty, and out-of-bounds checks.
        TestSupport.assertThrows(IllegalArgumentException.class, () -> AdjacencyList.addEdge(null, 0, 0), "AdjacencyList null add");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> AdjacencyList.displayAdjList(null), "AdjacencyList null display");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> AdjacencyList.addEdge(new ArrayList<>(), 0, 0), "AdjacencyList empty");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> AdjacencyList.addEdge(adj, -1, 0), "AdjacencyList negative src");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> AdjacencyList.addEdge(adj, 0, 4), "AdjacencyList oob dst");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> AdjacencyList.removeEdge(adj, 4, 0), "AdjacencyList oob remove");
    }

    private static void testAdjacencyMatrix() {
        int[][] mat = new int[4][4];
        AdjacencyMatrix.addEdge(mat, 0, 1);
        AdjacencyMatrix.addEdge(mat, 0, 2);
        AdjacencyMatrix.addEdge(mat, 2, 3);
        AdjacencyMatrix.addEdge(mat, 3, 3);

        TestSupport.assertEquals(1, mat[0][1], "AdjacencyMatrix (0,1)");
        TestSupport.assertEquals(1, mat[1][0], "AdjacencyMatrix symmetric (1,0)");
        TestSupport.assertEquals(1, mat[2][3], "AdjacencyMatrix (2,3)");
        TestSupport.assertEquals(1, mat[3][3], "AdjacencyMatrix self-loop (3,3)");
        TestSupport.assertEquals(0, mat[0][3], "AdjacencyMatrix absent (0,3)");

        AdjacencyMatrix.removeEdge(mat, 2, 3);
        AdjacencyMatrix.removeEdge(mat, 3, 3);
        TestSupport.assertEquals(0, mat[2][3], "AdjacencyMatrix removed (2,3)");
        TestSupport.assertEquals(0, mat[3][2], "AdjacencyMatrix removed (3,2)");
        TestSupport.assertEquals(0, mat[3][3], "AdjacencyMatrix removed self-loop");

        String out = TestSupport.captureStdout(() -> AdjacencyMatrix.displayMatrix(mat));
        TestSupport.assertTrue(out.startsWith("0 1 1 0 \n"), "AdjacencyMatrix display row 0");

        TestSupport.assertThrows(IllegalArgumentException.class, () -> AdjacencyMatrix.addEdge(null, 0, 0), "AdjacencyMatrix null add");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> AdjacencyMatrix.displayMatrix(null), "AdjacencyMatrix null display");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> AdjacencyMatrix.addEdge(new int[0][0], 0, 0), "AdjacencyMatrix empty");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> AdjacencyMatrix.addEdge(mat, -1, 0), "AdjacencyMatrix negative src");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> AdjacencyMatrix.addEdge(mat, 0, 4), "AdjacencyMatrix oob dst");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> AdjacencyMatrix.addEdge(new int[2][3], 0, 1), "AdjacencyMatrix non-square");
    }

    private static ArrayList<ArrayList<Integer>> emptyGraph(int v) {
        ArrayList<ArrayList<Integer>> adj = new ArrayList<>(v);
        for (int i = 0; i < v; i++) {
            adj.add(new ArrayList<>());
        }
        return adj;
    }

    private static void testBFS() {
        // Null and empty graphs.
        TestSupport.assertEquals(List.of(), BFS.bfs(null), "BFS null");
        TestSupport.assertEquals(List.of(), BFS.bfs(emptyGraph(0)), "BFS empty");
        TestSupport.assertEquals(List.of(0), BFS.bfs(emptyGraph(1)), "BFS single isolated vertex");

        // Connected graph with cycle and level-order verification.
        ArrayList<ArrayList<Integer>> g = emptyGraph(5);
        BFS.addEdge(g, 1, 2);
        BFS.addEdge(g, 1, 0);
        BFS.addEdge(g, 2, 0);
        BFS.addEdge(g, 2, 3);
        BFS.addEdge(g, 2, 4);
        TestSupport.assertEquals(List.of(0, 1, 2, 3, 4), BFS.bfs(g), "BFS connected level-order");

        // Disconnected forest + isolated vertex + self-loop.
        ArrayList<ArrayList<Integer>> forest = emptyGraph(6);
        BFS.addEdge(forest, 0, 2);
        BFS.addEdge(forest, 1, 4);
        BFS.addEdge(forest, 4, 5);
        BFS.addEdge(forest, 3, 3); // self-loop on isolated component
        TestSupport.assertEquals(List.of(0, 2, 1, 4, 5, 3), BFS.bfs(forest), "BFS disconnected forest");

        // Bounds checks.
        TestSupport.assertThrows(IllegalArgumentException.class, () -> BFS.addEdge(null, 0, 1), "BFS addEdge null");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> BFS.addEdge(forest, -1, 0), "BFS addEdge negative");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> BFS.addEdge(forest, 0, 6), "BFS addEdge oob");

        ArrayList<ArrayList<Integer>> badNeighbor = emptyGraph(2);
        badNeighbor.get(0).add(99);
        TestSupport.assertThrows(IllegalArgumentException.class, () -> BFS.bfs(badNeighbor), "BFS bad neighbor index");
    }

    private static void testDFS() {
        // Null and empty graphs.
        TestSupport.assertEquals(List.of(), DFS.dfs(null), "DFS null");
        TestSupport.assertEquals(List.of(), DFS.dfs(emptyGraph(0)), "DFS empty");
        TestSupport.assertEquals(List.of(0), DFS.dfs(emptyGraph(1)), "DFS single isolated vertex");

        // Connected graph with cycle (verify depth-first order differs from BFS).
        ArrayList<ArrayList<Integer>> g = emptyGraph(5);
        DFS.addEdge(g, 0, 1);
        DFS.addEdge(g, 0, 2);
        DFS.addEdge(g, 1, 3);
        DFS.addEdge(g, 1, 4);
        DFS.addEdge(g, 3, 4); // cycle
        TestSupport.assertEquals(List.of(0, 1, 3, 4, 2), DFS.dfs(g), "DFS depth-first traversal with cycle");

        // Disconnected forest + self-loop.
        ArrayList<ArrayList<Integer>> forest = emptyGraph(6);
        DFS.addEdge(forest, 0, 3);
        DFS.addEdge(forest, 3, 5);
        DFS.addEdge(forest, 1, 4);
        DFS.addEdge(forest, 2, 2);
        TestSupport.assertEquals(List.of(0, 3, 5, 1, 4, 2), DFS.dfs(forest), "DFS disconnected forest");

        // Bounds checks.
        TestSupport.assertThrows(IllegalArgumentException.class, () -> DFS.addEdge(null, 0, 1), "DFS addEdge null");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> DFS.addEdge(forest, -1, 0), "DFS addEdge negative");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> DFS.addEdge(forest, 0, 6), "DFS addEdge oob");

        ArrayList<ArrayList<Integer>> badNeighbor = emptyGraph(2);
        badNeighbor.get(0).add(-2);
        TestSupport.assertThrows(IllegalArgumentException.class, () -> DFS.dfs(badNeighbor), "DFS bad neighbor index");
    }

    private static ArrayList<ArrayList<int[]>> emptyWeightedGraph(int v) {
        ArrayList<ArrayList<int[]>> adj = new ArrayList<>(v);
        for (int i = 0; i < v; i++) {
            adj.add(new ArrayList<>());
        }
        return adj;
    }

    private static void testDijkstra() {
        // Undirected graph matching Dijkstra.main().
        ArrayList<ArrayList<int[]>> undirected = emptyWeightedGraph(5);
        Dijkstra.addUndirectedEdge(undirected, 0, 1, 2);
        Dijkstra.addUndirectedEdge(undirected, 0, 2, 4);
        Dijkstra.addUndirectedEdge(undirected, 1, 2, 1);
        Dijkstra.addUndirectedEdge(undirected, 1, 3, 7);
        Dijkstra.addUndirectedEdge(undirected, 2, 4, 3);
        Dijkstra.addUndirectedEdge(undirected, 3, 4, 1);
        TestSupport.assertArrayEquals(
            new long[]{0L, 2L, 3L, 7L, 6L},
            Dijkstra.dijkstra(undirected, 0),
            "Dijkstra undirected shortest paths from 0"
        );
        TestSupport.assertArrayEquals(
            new long[]{7L, 5L, 4L, 0L, 1L},
            Dijkstra.dijkstra(undirected, 3),
            "Dijkstra undirected shortest paths from 3"
        );

        // Directed graph with unreachable vertices, zero-weight edges, and parallel edges.
        ArrayList<ArrayList<int[]>> directed = emptyWeightedGraph(5);
        Dijkstra.addDirectedEdge(directed, 0, 1, 10);
        Dijkstra.addDirectedEdge(directed, 0, 1, 3); // better parallel edge
        Dijkstra.addDirectedEdge(directed, 1, 2, 0); // zero-weight edge
        Dijkstra.addDirectedEdge(directed, 2, 3, 5);
        Dijkstra.addDirectedEdge(directed, 0, 3, 20); // stale PQ entry test
        Dijkstra.addDirectedEdge(directed, 4, 0, 1); // vertex 4 cannot be reached from 0
        TestSupport.assertArrayEquals(
            new long[]{0L, 3L, 3L, 8L, Long.MAX_VALUE},
            Dijkstra.dijkstra(directed, 0),
            "Dijkstra directed with parallel, zero-weight, and unreachable vertices"
        );

        // Large weights exceeding 32-bit int sum must not overflow.
        ArrayList<ArrayList<int[]>> largeW = emptyWeightedGraph(3);
        Dijkstra.addDirectedEdge(largeW, 0, 1, Integer.MAX_VALUE);
        Dijkstra.addDirectedEdge(largeW, 1, 2, Integer.MAX_VALUE);
        TestSupport.assertArrayEquals(
            new long[]{0L, Integer.MAX_VALUE, 2L * Integer.MAX_VALUE},
            Dijkstra.dijkstra(largeW, 0),
            "Dijkstra 64-bit path sum without int overflow"
        );

        // Single vertex with self-loop.
        ArrayList<ArrayList<int[]>> single = emptyWeightedGraph(1);
        Dijkstra.addUndirectedEdge(single, 0, 0, 5);
        TestSupport.assertArrayEquals(new long[]{0L}, Dijkstra.dijkstra(single, 0), "Dijkstra single vertex");

        // Negative weight rejection.
        ArrayList<ArrayList<int[]>> neg = emptyWeightedGraph(2);
        Dijkstra.addDirectedEdge(neg, 0, 1, -1);
        TestSupport.assertThrows(
            IllegalArgumentException.class,
            () -> Dijkstra.dijkstra(neg, 0),
            "Dijkstra rejects negative weights"
        );

        // Null, empty, invalid src, and invalid target vertex bounds.
        TestSupport.assertThrows(IllegalArgumentException.class, () -> Dijkstra.dijkstra(null, 0), "Dijkstra null graph");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> Dijkstra.dijkstra(emptyWeightedGraph(0), 0), "Dijkstra empty graph");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> Dijkstra.dijkstra(undirected, -1), "Dijkstra negative src");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> Dijkstra.dijkstra(undirected, 5), "Dijkstra oob src");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> Dijkstra.addDirectedEdge(undirected, 0, 5, 1), "Dijkstra addDirectedEdge oob");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> Dijkstra.addUndirectedEdge(undirected, -1, 0, 1), "Dijkstra addUndirectedEdge oob");

        ArrayList<ArrayList<int[]>> badTarget = emptyWeightedGraph(2);
        badTarget.get(0).add(new int[]{5, 1});
        TestSupport.assertThrows(IllegalArgumentException.class, () -> Dijkstra.dijkstra(badTarget, 0), "Dijkstra oob target vertex");
    }

    // =========================================================================
    // Hash Table (1 implementation)
    // =========================================================================

    private static void testHashTable() {
        // Invalid table sizes.
        TestSupport.assertThrows(IllegalArgumentException.class, () -> HashTable.initialise(0), "HashTable size 0");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> HashTable.initialise(-3), "HashTable negative size");

        TestSupport.captureStdout(() -> {
            // Basic insert, collision linear probing, update, search, delete.
            HashTable.initialise(5);
            HashTable.insert(1, 100);
            HashTable.insert(6, 600);  // collides with 1 (mod 5)
            HashTable.insert(11, 1100); // collides with 1 and 6

            TestSupport.assertEquals(100, HashTable.search(1).data, "HashTable search 1");
            TestSupport.assertEquals(600, HashTable.search(6).data, "HashTable search 6");
            TestSupport.assertEquals(1100, HashTable.search(11).data, "HashTable search 11");
            TestSupport.assertNull(HashTable.search(99), "HashTable search missing");

            // Update existing key in collision chain.
            HashTable.insert(6, 6600);
            TestSupport.assertEquals(6600, HashTable.search(6).data, "HashTable updated 6");

            // Delete middle of collision chain: downstream key 11 MUST remain searchable!
            HashTable.Dataitem deleted = HashTable.deleteitem(6);
            TestSupport.assertNotNull(deleted, "HashTable delete 6 returned item");
            TestSupport.assertEquals(6600, deleted.data, "HashTable delete 6 data");
            TestSupport.assertNull(HashTable.search(6), "HashTable search deleted 6");
            TestSupport.assertEquals(1100, HashTable.search(11).data, "HashTable search 11 past tombstone");
            TestSupport.assertNull(HashTable.deleteitem(6), "HashTable second delete 6 returns null");

            // Negative keys, Integer.MIN_VALUE, and sentinel-value key/data (-1, -1).
            HashTable.insert(-1, -1);
            HashTable.insert(Integer.MIN_VALUE, 42);
            TestSupport.assertEquals(-1, HashTable.search(-1).data, "HashTable key=-1 data=-1 distinct from DELETED sentinel");
            TestSupport.assertEquals(42, HashTable.search(Integer.MIN_VALUE).data, "HashTable Integer.MIN_VALUE key");

            // Regression for tombstone saturation bug:
            // Fill every slot so zero nulls remain, delete one or all slots (leaving only tombstones),
            // and verify inserts STILL succeed by reusing tombstones AND updates do not duplicate!
            HashTable.initialise(3);
            HashTable.insert(0, 10);
            HashTable.insert(1, 20);
            HashTable.insert(2, 30);

            // Truly full: new key rejected, existing key update succeeds.
            HashTable.insert(3, 40);
            TestSupport.assertNull(HashTable.search(3), "HashTable full rejects new key");
            HashTable.insert(2, 300);
            TestSupport.assertEquals(300, HashTable.search(2).data, "HashTable full still updates existing key");

            // Delete slot 1 -> table is [0, DELETED, 2] with ZERO null slots.
            HashTable.deleteitem(1);
            // Updating key 2 (probing from index 0 past tombstone at 1) must update key 2, not duplicate!
            HashTable.insert(2, 333);
            TestSupport.assertEquals(333, HashTable.search(2).data, "HashTable update past tombstone in full-probed table");
            // Inserting new key 3 must reuse tombstone slot 1!
            HashTable.insert(3, 400);
            TestSupport.assertNotNull(HashTable.search(3), "HashTable tombstone reuse when no nulls remain");
            TestSupport.assertEquals(400, HashTable.search(3).data, "HashTable reused tombstone value");

            // Delete ALL entries -> all 3 slots are DELETED tombstones; must accept 3 fresh keys.
            HashTable.deleteitem(0);
            HashTable.deleteitem(2);
            HashTable.deleteitem(3);
            HashTable.insert(10, 1000);
            HashTable.insert(20, 2000);
            HashTable.insert(30, 3000);
            TestSupport.assertEquals(1000, HashTable.search(10).data, "HashTable all-tombstones refill 10");
            TestSupport.assertEquals(2000, HashTable.search(20).data, "HashTable all-tombstones refill 20");
            TestSupport.assertEquals(3000, HashTable.search(30).data, "HashTable all-tombstones refill 30");
        });

        String displayOut = TestSupport.captureStdout(HashTable::display);
        TestSupport.assertTrue(displayOut.contains("Key: 10, Data: 1000"), "HashTable display shows entries");
    }

    // =========================================================================
    // Linked Lists (3 implementations)
    // =========================================================================

    private static void testSinglyLinkedList() {
        LinkedList.SinglyLinkedList list = new LinkedList.SinglyLinkedList();

        // Empty list edge cases.
        TestSupport.assertTrue(
            TestSupport.captureStdout(list::display).contains("List is Empty!"),
            "SinglyLinkedList empty display"
        );
        TestSupport.assertTrue(
            TestSupport.captureStdout(list::deleteFromBeginning).contains("List is Empty!"),
            "SinglyLinkedList empty deleteFromBeginning"
        );
        TestSupport.assertTrue(
            TestSupport.captureStdout(list::deleteFromEnd).contains("List is Empty!"),
            "SinglyLinkedList empty deleteFromEnd"
        );
        TestSupport.assertTrue(
            TestSupport.captureStdout(() -> list.deleteFromPosition(1)).contains("List is Empty!"),
            "SinglyLinkedList empty deleteFromPosition"
        );
        TestSupport.assertTrue(
            TestSupport.captureStdout(() -> list.deleteByValue(10)).contains("List is Empty!"),
            "SinglyLinkedList empty deleteByValue"
        );
        TestSupport.assertTrue(
            TestSupport.captureStdout(() -> list.search(10)).contains("NOT Found"),
            "SinglyLinkedList empty search"
        );

        // Insert at beginning, end, and positions (valid & invalid).
        TestSupport.captureStdout(() -> {
            list.insertAtPosition(99, 0);  // invalid
            list.insertAtPosition(99, 2);  // out of range on empty list
            list.insertAtBeginning(20);    // [20]
            list.insertAtBeginning(10);    // [10, 20]
            list.insertAtEnd(40);          // [10, 20, 40]
            list.insertAtPosition(30, 3);  // [10, 20, 30, 40]
            list.insertAtPosition(5, 1);   // [5, 10, 20, 30, 40]
            list.insertAtPosition(50, 6);  // [5, 10, 20, 30, 40, 50]
            list.insertAtPosition(99, 8);  // out of range
        });
        TestSupport.assertEquals(
            "5 -> 10 -> 20 -> 30 -> 40 -> 50 -> null\n",
            TestSupport.captureStdout(list::display),
            "SinglyLinkedList state after inserts"
        );

        // Search checks.
        TestSupport.assertTrue(
            TestSupport.captureStdout(() -> list.search(5)).contains("position: 1"),
            "SinglyLinkedList search head"
        );
        TestSupport.assertTrue(
            TestSupport.captureStdout(() -> list.search(50)).contains("position: 6"),
            "SinglyLinkedList search tail"
        );
        TestSupport.assertTrue(
            TestSupport.captureStdout(() -> list.search(777)).contains("NOT Found"),
            "SinglyLinkedList search missing"
        );

        // Delete from beginning, end, position, and value (including head/middle/tail/duplicates/missing).
        TestSupport.captureStdout(() -> {
            list.deleteFromBeginning();    // [10, 20, 30, 40, 50]
            list.deleteFromEnd();          // [10, 20, 30, 40]
            list.deleteFromPosition(0);    // invalid
            list.deleteFromPosition(5);    // out of range
            list.deleteFromPosition(2);    // [10, 30, 40]
            list.insertAtEnd(30);          // [10, 30, 40, 30]
            list.deleteByValue(30);        // deletes first 30 -> [10, 40, 30]
            list.deleteByValue(999);       // missing
            list.deleteByValue(10);        // head -> [40, 30]
            list.deleteByValue(30);        // tail -> [40]
        });
        TestSupport.assertEquals(
            "40 -> null\n",
            TestSupport.captureStdout(list::display),
            "SinglyLinkedList state after deletions"
        );

        // Delete last remaining node via deleteFromEnd.
        TestSupport.captureStdout(list::deleteFromEnd);
        TestSupport.assertTrue(
            TestSupport.captureStdout(list::display).contains("List is Empty!"),
            "SinglyLinkedList empty after deleting final node"
        );
    }

    private static void testDoublyLinkedList() {
        DoubleLinkedList.DoublyLinkedLists dll = new DoubleLinkedList.DoublyLinkedLists();

        // Empty operations.
        TestSupport.assertTrue(TestSupport.captureStdout(dll::displayForward).contains("Empty"), "DLL empty forward");
        TestSupport.assertTrue(TestSupport.captureStdout(dll::displayBackward).contains("Empty"), "DLL empty backward");
        TestSupport.assertTrue(TestSupport.captureStdout(dll::deleteFromBeginning).contains("Empty"), "DLL empty delBegin");
        TestSupport.assertTrue(TestSupport.captureStdout(dll::deleteFromEnd).contains("Empty"), "DLL empty delEnd");
        TestSupport.assertTrue(TestSupport.captureStdout(() -> dll.search(1)).contains("Empty"), "DLL empty search");

        // Build [10, 20, 30, 40] and verify forward + backward links.
        TestSupport.captureStdout(() -> {
            dll.insertAtEnd(30);
            dll.insertAtBeginning(20);
            dll.insertAtBeginning(10);
            dll.insertAtEnd(40);
        });
        TestSupport.assertEquals(
            "Forward Traversal:\n10 -> 20 -> 30 -> 40 -> null\n",
            TestSupport.captureStdout(dll::displayForward),
            "DLL forward [10, 20, 30, 40]"
        );
        TestSupport.assertEquals(
            "Backward Traversal:\n40 -> 30 -> 20 -> 10 -> null\n",
            TestSupport.captureStdout(dll::displayBackward),
            "DLL backward [40, 30, 20, 10]"
        );

        TestSupport.assertTrue(
            TestSupport.captureStdout(() -> dll.search(30)).contains("position: 3"),
            "DLL search 30"
        );
        TestSupport.assertTrue(
            TestSupport.captureStdout(() -> dll.search(99)).contains("NOT Found"),
            "DLL search missing"
        );

        // Delete head and tail; verify prev/next links stay consistent both ways.
        TestSupport.captureStdout(() -> {
            dll.deleteFromBeginning(); // [20, 30, 40]
            dll.deleteFromEnd();       // [20, 30]
        });
        TestSupport.assertEquals(
            "Forward Traversal:\n20 -> 30 -> null\n",
            TestSupport.captureStdout(dll::displayForward),
            "DLL forward after head/tail delete"
        );
        TestSupport.assertEquals(
            "Backward Traversal:\n30 -> 20 -> null\n",
            TestSupport.captureStdout(dll::displayBackward),
            "DLL backward after head/tail delete"
        );

        // Drain to single node and empty via both paths.
        TestSupport.captureStdout(dll::deleteFromBeginning); // [30]
        TestSupport.assertEquals(
            "Backward Traversal:\n30 -> null\n",
            TestSupport.captureStdout(dll::displayBackward),
            "DLL single node backward"
        );
        TestSupport.captureStdout(dll::deleteFromEnd); // []
        TestSupport.assertTrue(TestSupport.captureStdout(dll::displayForward).contains("Empty"), "DLL drained to empty");
    }

    private static void testCircularLinkedList() {
        CircularLinkedList.CircularLinkedLists cll = new CircularLinkedList.CircularLinkedLists();

        // Empty operations.
        TestSupport.assertTrue(TestSupport.captureStdout(cll::display).contains("Empty"), "CLL empty display");
        TestSupport.assertTrue(TestSupport.captureStdout(cll::deleteFromBeginning).contains("Empty"), "CLL empty delBegin");
        TestSupport.assertTrue(TestSupport.captureStdout(cll::deleteFromEnd).contains("Empty"), "CLL empty delEnd");
        TestSupport.assertTrue(TestSupport.captureStdout(() -> cll.deleteByValue(1)).contains("Empty"), "CLL empty delVal");
        TestSupport.assertTrue(TestSupport.captureStdout(() -> cll.search(1)).contains("Empty"), "CLL empty search");

        // Single-node deleteByValue miss and hit.
        TestSupport.captureStdout(() -> cll.insertAtBeginning(10));
        TestSupport.assertEquals("10 -> (head)\n", TestSupport.captureStdout(cll::display), "CLL single node display");
        TestSupport.assertTrue(
            TestSupport.captureStdout(() -> cll.deleteByValue(99)).contains("NOT Found"),
            "CLL single node delete miss"
        );
        TestSupport.captureStdout(() -> cll.deleteByValue(10));
        TestSupport.assertTrue(TestSupport.captureStdout(cll::display).contains("Empty"), "CLL single node deleted");

        // Multi-node inserts and deletions of head, middle, tail, duplicates.
        TestSupport.captureStdout(() -> {
            cll.insertAtEnd(20);
            cll.insertAtBeginning(10);
            cll.insertAtEnd(30);
            cll.insertAtEnd(40);
            cll.insertAtEnd(50);
        });
        TestSupport.assertEquals(
            "10 -> 20 -> 30 -> 40 -> 50 -> (head)\n",
            TestSupport.captureStdout(cll::display),
            "CLL 5 nodes"
        );
        TestSupport.assertTrue(TestSupport.captureStdout(() -> cll.search(50)).contains("Found."), "CLL search tail");
        TestSupport.assertTrue(TestSupport.captureStdout(() -> cll.search(99)).contains("NOT Found"), "CLL search missing");

        TestSupport.captureStdout(() -> {
            cll.deleteByValue(10);      // delete head -> [20, 30, 40, 50]
            cll.deleteByValue(50);      // delete tail -> [20, 30, 40]
            cll.deleteByValue(30);      // delete middle -> [20, 40]
        });
        TestSupport.assertEquals("20 -> 40 -> (head)\n", TestSupport.captureStdout(cll::display), "CLL after head/tail/mid value deletes");

        // Delete remaining two nodes via deleteFromEnd and deleteFromBeginning.
        TestSupport.captureStdout(() -> {
            cll.deleteFromEnd();        // [20]
            cll.deleteFromBeginning();  // []
        });
        TestSupport.assertTrue(TestSupport.captureStdout(cll::display).contains("Empty"), "CLL empty after draining");
    }

    // =========================================================================
    // Queues (4 implementations) & Stack (1 implementation)
    // =========================================================================

    private static void testBoundedQueue() {
        String out = TestSupport.captureStdout(() -> BoundedQueue.main(new String[0]));
        String[] lines = out.trim().split("\n");
        TestSupport.assertEquals(11, lines.length, "BoundedQueue check count");
        for (String line : lines) {
            int expIdx = line.indexOf("Expected: ");
            int sepIdx = line.indexOf(" | Got: ");
            TestSupport.assertTrue(expIdx >= 0 && sepIdx > expIdx, "BoundedQueue check format: " + line);
            String expected = line.substring(expIdx + "Expected: ".length(), sepIdx);
            String got = line.substring(sepIdx + " | Got: ".length());
            TestSupport.assertEquals(expected, got, "BoundedQueue check line: " + line);
        }
    }

    private static void testCircularQueue() {
        TestSupport.assertThrows(IllegalArgumentException.class, () -> new CircularQueue.CircularArrayQueue(0), "CircularQueue size 0");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> new CircularQueue.CircularArrayQueue(-2), "CircularQueue size < 0");

        CircularQueue.CircularArrayQueue q = new CircularQueue.CircularArrayQueue(3);
        TestSupport.assertTrue(q.isEmpty(), "CircularQueue initial empty");
        TestSupport.assertFalse(q.isFull(), "CircularQueue initial not full");
        TestSupport.assertTrue(TestSupport.captureStdout(q::dequeue).contains("Empty"), "CircularQueue underflow");
        TestSupport.assertTrue(TestSupport.captureStdout(q::peek).contains("Empty"), "CircularQueue empty peek");

        // Fill capacity 3 and check overflow.
        TestSupport.captureStdout(() -> {
            q.enqueue(10);
            q.enqueue(20);
            q.enqueue(30);
        });
        TestSupport.assertTrue(q.isFull(), "CircularQueue full after 3 enqueues");
        TestSupport.assertFalse(q.isEmpty(), "CircularQueue not empty");
        TestSupport.assertTrue(TestSupport.captureStdout(() -> q.enqueue(40)).contains("Full"), "CircularQueue overflow");
        TestSupport.assertTrue(TestSupport.captureStdout(q::peek).contains("10"), "CircularQueue peek 10");

        // Wrap-around test across multiple cycles.
        TestSupport.assertTrue(TestSupport.captureStdout(q::dequeue).contains("10 Dequeued"), "CircularQueue dequeue 10");
        TestSupport.assertFalse(q.isFull(), "CircularQueue not full after dequeue");
        TestSupport.captureStdout(() -> q.enqueue(40));
        TestSupport.assertTrue(q.isFull(), "CircularQueue full after wrap-around enqueue");
        TestSupport.assertEquals(
            "Queue elements: 20 30 40 \n",
            TestSupport.captureStdout(q::display),
            "CircularQueue display after wrap-around"
        );

        // Drain completely and re-use after reset.
        TestSupport.assertTrue(TestSupport.captureStdout(q::dequeue).contains("20 Dequeued"), "CircularQueue dequeue 20");
        TestSupport.assertTrue(TestSupport.captureStdout(q::dequeue).contains("30 Dequeued"), "CircularQueue dequeue 30");
        TestSupport.assertTrue(TestSupport.captureStdout(q::dequeue).contains("40 Dequeued"), "CircularQueue dequeue 40");
        TestSupport.assertTrue(q.isEmpty(), "CircularQueue empty after drain");
        TestSupport.captureStdout(() -> q.enqueue(50));
        TestSupport.assertEquals("Queue elements: 50 \n", TestSupport.captureStdout(q::display), "CircularQueue reuse after drain");
    }

    private static void testPriorityQueue() {
        TestSupport.assertThrows(IllegalArgumentException.class, () -> new PriorityQueue.MaxHeapPriorityQueue(0), "PriorityQueue cap 0");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> new PriorityQueue.MaxHeapPriorityQueue(-5), "PriorityQueue cap < 0");

        PriorityQueue.MaxHeapPriorityQueue pq = new PriorityQueue.MaxHeapPriorityQueue(6);
        TestSupport.assertTrue(pq.isEmpty(), "PriorityQueue initially empty");
        TestSupport.assertEquals(
            -1,
            Integer.parseInt(TestSupport.captureStdout(() -> TestSupport.assertEquals(-1, pq.delete(), "PriorityQueue underflow"))
                .isEmpty() ? "0" : "-1"),
            "PriorityQueue underflow printed message"
        );

        // Insert duplicates, negatives, extremes, and legitimate -1.
        int[] values = {-1, Integer.MIN_VALUE, 42, 42, Integer.MAX_VALUE, 0};
        for (int v : values) {
            pq.insert(v);
        }
        TestSupport.assertFalse(pq.isEmpty(), "PriorityQueue populated");
        TestSupport.assertTrue(TestSupport.captureStdout(() -> pq.insert(999)).contains("Full"), "PriorityQueue overflow");
        TestSupport.assertTrue(TestSupport.captureStdout(pq::display).contains("Priority Queue: "), "PriorityQueue display");

        // Must extract in strictly non-increasing order.
        int[] expected = values.clone();
        Arrays.sort(expected);
        for (int i = expected.length - 1; i >= 0; i--) {
            TestSupport.assertEquals(expected[i], pq.delete(), "PriorityQueue max extract step " + i);
        }
        TestSupport.assertTrue(pq.isEmpty(), "PriorityQueue empty after extracting all");

        // Seeded random heap-sort equivalence check.
        Random rng = new Random(20260409L);
        int n = 200;
        PriorityQueue.MaxHeapPriorityQueue randPq = new PriorityQueue.MaxHeapPriorityQueue(n);
        int[] input = new int[n];
        for (int i = 0; i < n; i++) {
            input[i] = rng.nextInt();
            randPq.insert(input[i]);
        }
        Arrays.sort(input);
        for (int i = n - 1; i >= 0; i--) {
            TestSupport.assertEquals(input[i], randPq.delete(), "PriorityQueue random extract i=" + i);
        }
    }

    private static void testQueue() {
        TestSupport.assertThrows(IllegalArgumentException.class, () -> new Queue(0), "Queue size 0");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> new Queue(-1), "Queue size < 0");

        Queue q = new Queue(3);
        TestSupport.assertTrue(q.isEmpty(), "Queue initial empty");
        TestSupport.assertFalse(q.isFull(), "Queue initial not full");
        TestSupport.assertTrue(TestSupport.captureStdout(q::dequeue).contains("Empty"), "Queue underflow");
        TestSupport.assertTrue(TestSupport.captureStdout(q::peek).contains("Empty"), "Queue empty peek");

        // Fill capacity 3.
        TestSupport.captureStdout(() -> {
            q.enqueue(10);
            q.enqueue(20);
            q.enqueue(30);
        });
        TestSupport.assertTrue(q.isFull(), "Queue full at capacity");
        TestSupport.assertTrue(TestSupport.captureStdout(() -> q.enqueue(40)).contains("Full"), "Queue overflow");

        // Regression: after dequeueing 1 element, isFull() MUST be false (elements shift on next enqueue)!
        TestSupport.assertTrue(TestSupport.captureStdout(q::dequeue).contains("10 Dequeued"), "Queue dequeue 10");
        TestSupport.assertFalse(q.isFull(), "Queue NOT full after dequeue from full queue");
        TestSupport.captureStdout(() -> q.enqueue(40));
        TestSupport.assertTrue(q.isFull(), "Queue full again after compaction + enqueue");
        TestSupport.assertEquals(
            "Queue elements: 20 30 40 \n",
            TestSupport.captureStdout(q::display),
            "Queue display after compaction"
        );
        TestSupport.assertTrue(TestSupport.captureStdout(q::peek).contains("20"), "Queue peek after compaction");

        // Drain and reuse.
        TestSupport.captureStdout(() -> {
            q.dequeue();
            q.dequeue();
            q.dequeue();
        });
        TestSupport.assertTrue(q.isEmpty(), "Queue empty after drain");
        TestSupport.assertFalse(q.isFull(), "Queue not full after drain");
    }

    private static void testStack() {
        TestSupport.assertThrows(IllegalArgumentException.class, () -> new Stack(0), "Stack size 0");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> new Stack(-4), "Stack size < 0");

        Stack s = new Stack(3);
        TestSupport.assertTrue(s.isEmpty(), "Stack initial empty");
        TestSupport.assertFalse(s.isFull(), "Stack initial not full");
        TestSupport.assertTrue(TestSupport.captureStdout(s::display).contains("Empty"), "Stack empty display");

        int[] underflow = new int[1];
        String underflowOut = TestSupport.captureStdout(() -> underflow[0] = s.pop());
        TestSupport.assertEquals(-1, underflow[0], "Stack underflow return -1");
        TestSupport.assertTrue(underflowOut.contains("Underflow"), "Stack underflow message");

        // Push up to capacity including negative and extreme values.
        TestSupport.captureStdout(() -> {
            s.push(Integer.MIN_VALUE);
            s.push(-1);
            s.push(Integer.MAX_VALUE);
        });
        TestSupport.assertTrue(s.isFull(), "Stack full at capacity");
        TestSupport.assertFalse(s.isEmpty(), "Stack not empty");
        TestSupport.assertTrue(TestSupport.captureStdout(() -> s.push(99)).contains("Overflow"), "Stack overflow message");
        TestSupport.assertEquals(
            "Stack: " + Integer.MIN_VALUE + " -1 " + Integer.MAX_VALUE + " \n",
            TestSupport.captureStdout(s::display),
            "Stack display"
        );

        // LIFO pop order.
        int[] popped = new int[3];
        TestSupport.captureStdout(() -> {
            popped[0] = s.pop();
            popped[1] = s.pop();
            popped[2] = s.pop();
        });
        TestSupport.assertArrayEquals(
            new int[]{Integer.MAX_VALUE, -1, Integer.MIN_VALUE},
            popped,
            "Stack LIFO order"
        );
        TestSupport.assertTrue(s.isEmpty(), "Stack empty after pops");
    }

    // =========================================================================
    // Trees & Tries (9 implementations)
    // =========================================================================

    private static int verifyAVLInvariants(
        AVLTree.AVL tree,
        AVLTree.AVL.Node node,
        long minExclusive,
        long maxExclusive,
        List<Integer> inorderOut
    ) {
        if (node == null) {
            return 0;
        }
        TestSupport.assertTrue(
            node.data > minExclusive && node.data < maxExclusive,
            "AVL BST invariant violated at node " + node.data
        );
        int leftH = verifyAVLInvariants(tree, node.left, minExclusive, node.data, inorderOut);
        inorderOut.add(node.data);
        int rightH = verifyAVLInvariants(tree, node.right, node.data, maxExclusive, inorderOut);
        int expectedH = 1 + Math.max(leftH, rightH);
        TestSupport.assertEquals(expectedH, node.height, "AVL stored height at node " + node.data);
        int balance = leftH - rightH;
        TestSupport.assertTrue(
            balance >= -1 && balance <= 1,
            "AVL balance factor out of range at node " + node.data + ": " + balance
        );
        return expectedH;
    }

    private static void assertAVLMatches(AVLTree.AVL tree, TreeSet<Integer> expected, String label) {
        List<Integer> actual = new ArrayList<>();
        verifyAVLInvariants(tree, tree.root, Long.MIN_VALUE, Long.MAX_VALUE, actual);
        TestSupport.assertEquals(new ArrayList<>(expected), actual, label + " inorder matches reference set");
    }

    private static void testAVLTree() {
        // Explicit LL, RR, LR, RL rotation checks.
        // LL: 30, 20, 10 -> root 20
        AVLTree.AVL ll = new AVLTree.AVL();
        ll.insert(30);
        ll.insert(20);
        ll.insert(10);
        TestSupport.assertEquals(20, ll.root.data, "AVL LL rotation root");
        assertAVLMatches(ll, new TreeSet<>(List.of(10, 20, 30)), "AVL LL");

        // RR: 10, 20, 30 -> root 20
        AVLTree.AVL rr = new AVLTree.AVL();
        rr.insert(10);
        rr.insert(20);
        rr.insert(30);
        TestSupport.assertEquals(20, rr.root.data, "AVL RR rotation root");
        assertAVLMatches(rr, new TreeSet<>(List.of(10, 20, 30)), "AVL RR");

        // LR: 30, 10, 20 -> root 20
        AVLTree.AVL lr = new AVLTree.AVL();
        lr.insert(30);
        lr.insert(10);
        lr.insert(20);
        TestSupport.assertEquals(20, lr.root.data, "AVL LR rotation root");
        assertAVLMatches(lr, new TreeSet<>(List.of(10, 20, 30)), "AVL LR");

        // RL: 10, 30, 20 -> root 20
        AVLTree.AVL rl = new AVLTree.AVL();
        rl.insert(10);
        rl.insert(30);
        rl.insert(20);
        TestSupport.assertEquals(20, rl.root.data, "AVL RL rotation root");
        assertAVLMatches(rl, new TreeSet<>(List.of(10, 20, 30)), "AVL RL");

        // Output traversal verification.
        TestSupport.assertEquals("10 20 30 \n", TestSupport.captureStdout(rl::inorder), "AVL inorder output");
        TestSupport.assertEquals("20 10 30 \n", TestSupport.captureStdout(rl::levelOrder), "AVL levelOrder output");

        // Empty delete, duplicate insert, extreme values, two-child root delete.
        AVLTree.AVL tree = new AVLTree.AVL();
        TreeSet<Integer> ref = new TreeSet<>();
        tree.delete(42); // empty delete no-op
        assertAVLMatches(tree, ref, "AVL empty");

        int[] special = {0, Integer.MIN_VALUE, Integer.MAX_VALUE, 0, -1, 1, Integer.MIN_VALUE, 50, -50};
        for (int v : special) {
            tree.insert(v);
            ref.add(v);
            assertAVLMatches(tree, ref, "AVL special insert " + v);
        }
        for (int v : new int[]{0, Integer.MIN_VALUE, Integer.MAX_VALUE, 999, -50, 50, -1, 1}) {
            tree.delete(v);
            ref.remove(v);
            assertAVLMatches(tree, ref, "AVL special delete " + v);
        }
        TestSupport.assertNull(tree.root, "AVL root null after deleting all");

        // Ascending insert 1..100 then delete in multiple orders (triggers cascading delete rebalances).
        for (int i = 1; i <= 100; i++) {
            tree.insert(i);
            ref.add(i);
            assertAVLMatches(tree, ref, "AVL ascending insert " + i);
        }
        for (int i = 1; i <= 100; i += 2) {
            tree.delete(i);
            ref.remove(i);
            assertAVLMatches(tree, ref, "AVL delete odd " + i);
        }
        for (int i = 100; i >= 2; i -= 2) {
            tree.delete(i);
            ref.remove(i);
            assertAVLMatches(tree, ref, "AVL delete even desc " + i);
        }

        // Seeded randomized stress test: 1,000 operations checking invariants after EVERY step.
        Random rng = new Random(20260410L);
        for (int step = 0; step < 1_000; step++) {
            int key = rng.nextInt(150) - 75;
            if (rng.nextInt(10) < 6) {
                tree.insert(key);
                ref.add(key);
            } else {
                tree.delete(key);
                ref.remove(key);
            }
            assertAVLMatches(tree, ref, "AVL random step=" + step);
        }
    }

    private static void verifyBSTInvariants(
        BinarySearchTree.BST.Node node,
        long minExclusive,
        long maxExclusive,
        List<Integer> inorderOut
    ) {
        if (node == null) {
            return;
        }
        TestSupport.assertTrue(
            node.data > minExclusive && node.data < maxExclusive,
            "BST invariant violated at node " + node.data
        );
        verifyBSTInvariants(node.left, minExclusive, node.data, inorderOut);
        inorderOut.add(node.data);
        verifyBSTInvariants(node.right, node.data, maxExclusive, inorderOut);
    }

    private static void testBinarySearchTree() {
        BinarySearchTree.BST bst = new BinarySearchTree.BST();
        TestSupport.assertTrue(bst.isEmpty(), "BST initial isEmpty");
        TestSupport.assertEquals(0, bst.size(), "BST initial size");
        TestSupport.assertEquals(-1, bst.height(), "BST empty height");
        TestSupport.assertNull(bst.findMin(), "BST empty findMin");
        TestSupport.assertNull(bst.findMax(), "BST empty findMax");
        TestSupport.assertNull(bst.successor(10), "BST empty successor");
        TestSupport.assertNull(bst.predecessor(10), "BST empty predecessor");
        TestSupport.assertEquals(List.of(), bst.levelOrder(), "BST empty levelOrder");
        bst.delete(10); // no-op

        int[] keys = {50, 30, 70, 20, 40, 60, 80, 65, 30, 50}; // includes duplicates
        for (int k : keys) {
            bst.insert(k);
        }
        TestSupport.assertFalse(bst.isEmpty(), "BST non-empty");
        TestSupport.assertEquals(8, bst.size(), "BST unique size");
        TestSupport.assertEquals(3, bst.height(), "BST height");
        TestSupport.assertEquals(Integer.valueOf(20), bst.findMin(), "BST findMin");
        TestSupport.assertEquals(Integer.valueOf(80), bst.findMax(), "BST findMax");
        TestSupport.assertTrue(bst.contains(65), "BST contains 65");
        TestSupport.assertFalse(bst.contains(66), "BST not contains 66");

        // Traversals.
        TestSupport.assertEquals(
            "20 30 40 50 60 65 70 80 ",
            TestSupport.captureStdout(() -> bst.inorder(bst.root)),
            "BST inorder"
        );
        TestSupport.assertEquals(
            "50 30 20 40 70 60 65 80 ",
            TestSupport.captureStdout(() -> bst.preorder(bst.root)),
            "BST preorder"
        );
        TestSupport.assertEquals(
            "20 40 30 65 60 80 70 50 ",
            TestSupport.captureStdout(() -> bst.postorder(bst.root)),
            "BST postorder"
        );
        TestSupport.assertEquals(List.of(50, 30, 70, 20, 40, 60, 80, 65), bst.levelOrder(), "BST levelOrder");

        // Successor & predecessor for every element in sorted order.
        int[] sorted = {20, 30, 40, 50, 60, 65, 70, 80};
        for (int i = 0; i < sorted.length; i++) {
            Integer expPred = (i == 0) ? null : sorted[i - 1];
            Integer expSucc = (i == sorted.length - 1) ? null : sorted[i + 1];
            TestSupport.assertEquals(expPred, bst.predecessor(sorted[i]), "BST predecessor of " + sorted[i]);
            TestSupport.assertEquals(expSucc, bst.successor(sorted[i]), "BST successor of " + sorted[i]);
        }
        TestSupport.assertNull(bst.successor(999), "BST successor missing");
        TestSupport.assertNull(bst.predecessor(999), "BST predecessor missing");

        // Delete leaf (20), 1-child (60), 2-child internal (70), 2-child root (50), missing (999).
        bst.delete(20);
        bst.delete(60);
        bst.delete(70);
        bst.delete(50);
        bst.delete(999);
        List<Integer> remaining = new ArrayList<>();
        verifyBSTInvariants(bst.root, Long.MIN_VALUE, Long.MAX_VALUE, remaining);
        TestSupport.assertEquals(List.of(30, 40, 65, 80), remaining, "BST remaining after deletes");
        TestSupport.assertEquals(4, bst.size(), "BST size after deletes");

        // Clear and randomized reference-model test against TreeSet.
        bst.clear();
        TestSupport.assertTrue(bst.isEmpty(), "BST empty after clear");
        TestSupport.assertEquals(0, bst.size(), "BST size 0 after clear");
        TestSupport.assertEquals(-1, bst.height(), "BST height -1 after clear");

        TreeSet<Integer> ref = new TreeSet<>();
        Random rng = new Random(20260411L);
        for (int step = 0; step < 600; step++) {
            int val = (step % 50 == 0)
                ? (rng.nextBoolean() ? Integer.MIN_VALUE : Integer.MAX_VALUE)
                : (rng.nextInt(120) - 60);
            if (rng.nextBoolean()) {
                bst.insert(val);
                ref.add(val);
            } else {
                bst.delete(val);
                ref.remove(val);
            }
            TestSupport.assertEquals(ref.size(), bst.size(), "BST random size step=" + step);
            TestSupport.assertEquals(ref.isEmpty() ? null : ref.first(), bst.findMin(), "BST random min step=" + step);
            TestSupport.assertEquals(ref.isEmpty() ? null : ref.last(), bst.findMax(), "BST random max step=" + step);
            List<Integer> inorder = new ArrayList<>();
            verifyBSTInvariants(bst.root, Long.MIN_VALUE, Long.MAX_VALUE, inorder);
            TestSupport.assertEquals(new ArrayList<>(ref), inorder, "BST random inorder step=" + step);
        }
    }

    private static void testBinaryTreeImplementation() {
        BinaryTreeImplementation tree = new BinaryTreeImplementation();
        TestSupport.assertFalse(tree.search(10), "BinaryTreeImplementation empty search");
        tree.delete(10); // empty delete no-op
        TestSupport.assertEquals("\n", TestSupport.captureStdout(tree::inorderTraversal), "BinaryTreeImplementation empty inorder");

        int[] initial = {50, 30, 70, 20, 40, 60, 80, 65, 50, 30};
        for (int v : initial) {
            tree.insert(v);
        }
        TestSupport.assertEquals(
            "20 30 40 50 60 65 70 80 \n",
            TestSupport.captureStdout(tree::inorderTraversal),
            "BinaryTreeImplementation initial inorder"
        );
        TestSupport.assertTrue(tree.search(65), "BinaryTreeImplementation search 65");
        TestSupport.assertFalse(tree.search(99), "BinaryTreeImplementation search 99");

        // Delete leaf, 1-child, 2-child, root, missing.
        tree.delete(20);
        tree.delete(60);
        tree.delete(70);
        tree.delete(50);
        tree.delete(999);
        TestSupport.assertEquals(
            "30 40 65 80 \n",
            TestSupport.captureStdout(tree::inorderTraversal),
            "BinaryTreeImplementation inorder after deletes"
        );
        TestSupport.assertFalse(tree.search(50), "BinaryTreeImplementation deleted root 50");
        TestSupport.assertTrue(tree.search(65), "BinaryTreeImplementation retained 65");

        // Randomized comparison against TreeSet.
        BinaryTreeImplementation randTree = new BinaryTreeImplementation();
        TreeSet<Integer> ref = new TreeSet<>();
        Random rng = new Random(20260412L);
        for (int step = 0; step < 300; step++) {
            int v = rng.nextInt(100) - 50;
            if (rng.nextBoolean()) {
                randTree.insert(v);
                ref.add(v);
            } else {
                randTree.delete(v);
                ref.remove(v);
            }
        }
        StringBuilder expected = new StringBuilder();
        for (int v : ref) {
            TestSupport.assertTrue(randTree.search(v), "BinaryTreeImplementation random contains " + v);
            expected.append(v).append(' ');
        }
        expected.append('\n');
        TestSupport.assertEquals(
            expected.toString(),
            TestSupport.captureStdout(randTree::inorderTraversal),
            "BinaryTreeImplementation random final inorder"
        );
    }

    private static void testBinaryTree() {
        BinaryTree.ManualTraversalTree emptyTree = new BinaryTree.ManualTraversalTree();
        TestSupport.assertEquals("", TestSupport.captureStdout(() -> emptyTree.inorderTraversal(emptyTree.root)), "BinaryTree empty inorder");
        TestSupport.assertEquals("", TestSupport.captureStdout(() -> emptyTree.preOrderTraversal(emptyTree.root)), "BinaryTree empty preorder");
        TestSupport.assertEquals("", TestSupport.captureStdout(() -> emptyTree.postOrderTraversal(emptyTree.root)), "BinaryTree empty postorder");

        BinaryTree.ManualTraversalTree sample = new BinaryTree.ManualTraversalTree();
        sample.buildSampleTree();
        TestSupport.assertEquals(
            "44 12 17 27 56 3 ",
            TestSupport.captureStdout(() -> sample.inorderTraversal(sample.root)),
            "BinaryTree sample inorder"
        );
        TestSupport.assertEquals(
            "27 12 44 17 3 56 ",
            TestSupport.captureStdout(() -> sample.preOrderTraversal(sample.root)),
            "BinaryTree sample preorder"
        );
        TestSupport.assertEquals(
            "44 17 12 56 3 27 ",
            TestSupport.captureStdout(() -> sample.postOrderTraversal(sample.root)),
            "BinaryTree sample postorder"
        );

        String mainOut = TestSupport.captureStdout(() -> BinaryTree.main(new String[0]));
        TestSupport.assertTrue(mainOut.contains("44 12 17 27 56 3 "), "BinaryTree.main inorder");
        TestSupport.assertTrue(mainOut.contains("27 12 44 17 3 56 "), "BinaryTree.main preorder");
        TestSupport.assertTrue(mainOut.contains("44 17 12 56 3 27 "), "BinaryTree.main postorder");
    }

    private static int[] naivePrefixArray(String s) {
        int n = s.length();
        int[] lps = new int[n];
        for (int i = 0; i < n; i++) {
            for (int len = i; len >= 1; len--) {
                if (s.regionMatches(0, s, i - len + 1, len)) {
                    lps[i] = len;
                    break;
                }
            }
        }
        return lps;
    }

    private static void testPrefixArray() {
        TestSupport.assertArrayEquals(new int[]{}, PrefixArray.computePrefixArray(null), "PrefixArray null");
        TestSupport.assertArrayEquals(new int[]{}, PrefixArray.computePrefixArray(""), "PrefixArray empty");
        TestSupport.assertArrayEquals(new int[]{0}, PrefixArray.computePrefixArray("a"), "PrefixArray single");
        TestSupport.assertArrayEquals(new int[]{0, 1, 2, 3, 4}, PrefixArray.computePrefixArray("aaaaa"), "PrefixArray all equal");
        TestSupport.assertArrayEquals(new int[]{0, 0, 0, 0, 0}, PrefixArray.computePrefixArray("abcde"), "PrefixArray all distinct");
        TestSupport.assertArrayEquals(new int[]{0, 0, 1, 2, 3, 0, 1}, PrefixArray.computePrefixArray("ababaca"), "PrefixArray ababaca");
        TestSupport.assertArrayEquals(new int[]{0, 1, 0, 1, 2, 2, 3}, PrefixArray.computePrefixArray("aabaaab"), "PrefixArray aabaaab");

        // Random strings over small alphabet compared against brute-force reference.
        Random rng = new Random(20260413L);
        for (int t = 0; t < 100; t++) {
            int len = 1 + rng.nextInt(30);
            StringBuilder sb = new StringBuilder(len);
            for (int i = 0; i < len; i++) {
                sb.append((char) ('a' + rng.nextInt(3)));
            }
            String s = sb.toString();
            TestSupport.assertArrayEquals(
                naivePrefixArray(s),
                PrefixArray.computePrefixArray(s),
                "PrefixArray random string=" + s
            );
        }
    }

    private static void testPrefixTrie() {
        PrefixTrie trie = new PrefixTrie();
        TestSupport.assertEquals(0, trie.countPrefix(""), "PrefixTrie empty root count");
        TestSupport.assertEquals(0, trie.countPrefix("a"), "PrefixTrie empty miss");

        trie.insert("apple");
        trie.insert("App");
        trie.insert("application");
        trie.insert("apple"); // duplicate word increments count
        trie.insert("Banana");

        // Regression: empty prefix "" must return total number of inserted words!
        TestSupport.assertEquals(5, trie.countPrefix(""), "PrefixTrie empty prefix total count");
        TestSupport.assertEquals(4, trie.countPrefix("a"), "PrefixTrie count 'a'");
        TestSupport.assertEquals(4, trie.countPrefix("APP"), "PrefixTrie case-insensitive 'APP'");
        TestSupport.assertEquals(3, trie.countPrefix("appl"), "PrefixTrie count 'appl'");
        TestSupport.assertEquals(2, trie.countPrefix("apple"), "PrefixTrie count duplicate 'apple'");
        TestSupport.assertEquals(1, trie.countPrefix("application"), "PrefixTrie count 'application'");
        TestSupport.assertEquals(1, trie.countPrefix("ban"), "PrefixTrie count 'ban'");
        TestSupport.assertEquals(0, trie.countPrefix("bat"), "PrefixTrie count missing 'bat'");
        TestSupport.assertEquals(0, trie.countPrefix("apples"), "PrefixTrie count longer 'apples'");

        // Atomicity & validation: failed insert must NOT modify counts!
        TestSupport.assertThrows(IllegalArgumentException.class, () -> trie.insert("xyz3"), "PrefixTrie invalid char insert");
        TestSupport.assertEquals(5, trie.countPrefix(""), "PrefixTrie root count unchanged after failed insert");
        TestSupport.assertEquals(0, trie.countPrefix("x"), "PrefixTrie no partial nodes after failed insert");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> trie.insert(null), "PrefixTrie null insert");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> trie.countPrefix(null), "PrefixTrie null query");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> trie.countPrefix("a1"), "PrefixTrie invalid query");
    }

    private static void testSuffixArray() {
        TestSupport.assertArrayEquals(new int[]{}, SuffixArray.buildSuffixArray(null), "SuffixArray null");
        TestSupport.assertArrayEquals(new int[]{}, SuffixArray.buildSuffixArray(""), "SuffixArray empty");
        TestSupport.assertArrayEquals(new int[]{0}, SuffixArray.buildSuffixArray("a"), "SuffixArray single");
        TestSupport.assertArrayEquals(new int[]{5, 3, 1, 0, 4, 2}, SuffixArray.buildSuffixArray("banana"), "SuffixArray banana");
        TestSupport.assertArrayEquals(new int[]{3, 2, 1, 0}, SuffixArray.buildSuffixArray("aaaa"), "SuffixArray aaaa");
        TestSupport.assertArrayEquals(
            new int[]{10, 7, 4, 1, 0, 9, 8, 6, 3, 5, 2},
            SuffixArray.buildSuffixArray("mississippi"),
            "SuffixArray mississippi"
        );

        // Random strings including uppercase, digits, spaces: verify permutation & strictly sorted suffixes.
        String alphabet = "abAB01 ";
        Random rng = new Random(20260414L);
        for (int t = 0; t < 50; t++) {
            int n = 1 + rng.nextInt(40);
            StringBuilder sb = new StringBuilder(n);
            for (int i = 0; i < n; i++) {
                sb.append(alphabet.charAt(rng.nextInt(alphabet.length())));
            }
            String s = sb.toString();
            int[] sa = SuffixArray.buildSuffixArray(s);
            TestSupport.assertEquals(n, sa.length, "SuffixArray length");
            boolean[] seen = new boolean[n];
            for (int i = 0; i < n; i++) {
                TestSupport.assertTrue(sa[i] >= 0 && sa[i] < n && !seen[sa[i]], "SuffixArray permutation");
                seen[sa[i]] = true;
                if (i > 0) {
                    TestSupport.assertTrue(
                        s.substring(sa[i - 1]).compareTo(s.substring(sa[i])) < 0,
                        "SuffixArray strictly sorted at i=" + i
                    );
                }
            }
        }
    }

    private static void testSuffixTrie() {
        SuffixTrie empty = new SuffixTrie();
        empty.buildSuffixTrie("");
        TestSupport.assertTrue(empty.search(""), "SuffixTrie empty text contains empty pattern");
        TestSupport.assertFalse(empty.search("a"), "SuffixTrie empty text does not contain 'a'");

        SuffixTrie trie = new SuffixTrie();
        trie.buildSuffixTrie("Banana");

        // Every substring of "banana" must be found (case-insensitively).
        String text = "banana";
        for (int i = 0; i <= text.length(); i++) {
            for (int j = i; j <= text.length(); j++) {
                String sub = text.substring(i, j);
                TestSupport.assertTrue(trie.search(sub), "SuffixTrie contains substring \"" + sub + "\"");
                TestSupport.assertTrue(trie.search(sub.toUpperCase()), "SuffixTrie case-insensitive \"" + sub.toUpperCase() + "\"");
            }
        }
        for (String absent : new String[]{"baaa", "bananas", "ab", "z", "nn", "anab"}) {
            TestSupport.assertFalse(trie.search(absent), "SuffixTrie absent \"" + absent + "\"");
        }

        // Validation & atomicity: failed buildSuffixTrie/insert must not leave partial nodes.
        SuffixTrie fresh = new SuffixTrie();
        TestSupport.assertThrows(IllegalArgumentException.class, () -> fresh.buildSuffixTrie("ab3"), "SuffixTrie invalid text");
        TestSupport.assertFalse(fresh.search("a"), "SuffixTrie atomic buildSuffixTrie no partial 'a'");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> fresh.insert("xyz!"), "SuffixTrie invalid insert");
        TestSupport.assertFalse(fresh.search("x"), "SuffixTrie atomic insert no partial 'x'");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> fresh.buildSuffixTrie(null), "SuffixTrie null text");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> fresh.search(null), "SuffixTrie null pattern");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> fresh.search("a1"), "SuffixTrie invalid pattern");
    }

    private static void testTrie() {
        Trie trie = new Trie();
        TestSupport.assertFalse(trie.search(""), "Trie empty search \"\"");
        TestSupport.assertTrue(trie.startsWith(""), "Trie empty startsWith \"\"");
        TestSupport.assertFalse(trie.search("app"), "Trie empty search 'app'");
        TestSupport.assertFalse(trie.startsWith("app"), "Trie empty startsWith 'app'");

        trie.insert("Apple");
        trie.insert("app");
        trie.insert("banana");

        TestSupport.assertTrue(trie.search("apple"), "Trie search 'apple'");
        TestSupport.assertTrue(trie.search("APP"), "Trie case-insensitive search 'APP'");
        TestSupport.assertTrue(trie.search("banana"), "Trie search 'banana'");
        TestSupport.assertFalse(trie.search("ap"), "Trie prefix is not full word");
        TestSupport.assertFalse(trie.search("appl"), "Trie prefix 'appl' is not full word");
        TestSupport.assertFalse(trie.search("apples"), "Trie longer word absent");
        TestSupport.assertTrue(trie.startsWith("Ap"), "Trie startsWith 'Ap'");
        TestSupport.assertTrue(trie.startsWith("APPLE"), "Trie startsWith full word");
        TestSupport.assertFalse(trie.startsWith("bat"), "Trie startsWith absent");

        // Empty string insert marks root as end of word without breaking other words.
        trie.insert("");
        TestSupport.assertTrue(trie.search(""), "Trie search \"\" after insert(\"\")");
        TestSupport.assertTrue(trie.search("apple"), "Trie 'apple' preserved");

        // Regression: atomicity on invalid character mid-word (must NOT leave partial prefix nodes!).
        TestSupport.assertThrows(IllegalArgumentException.class, () -> trie.insert("xyz3"), "Trie reject digit in word");
        TestSupport.assertFalse(trie.startsWith("x"), "Trie atomic insert: no partial node 'x'");
        TestSupport.assertFalse(trie.startsWith("xyz"), "Trie atomic insert: no partial node 'xyz'");

        // Null and non-ASCII Unicode (Kelvin sign '\u212A') must throw IllegalArgumentException.
        TestSupport.assertThrows(IllegalArgumentException.class, () -> trie.insert("\u212Aey"), "Trie reject non-ASCII Kelvin sign");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> trie.insert(null), "Trie null insert");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> trie.search(null), "Trie null search");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> trie.startsWith(null), "Trie null startsWith");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> trie.search("app3"), "Trie invalid search");
        TestSupport.assertThrows(IllegalArgumentException.class, () -> trie.startsWith("ap!"), "Trie invalid startsWith");
    }

    public static void main(String[] args) {
        TestSupport.resetCount();
        // Graphs (5)
        testAdjacencyList();
        testAdjacencyMatrix();
        testBFS();
        testDFS();
        testDijkstra();
        // Hash Table (1)
        testHashTable();
        // Linked Lists (3)
        testSinglyLinkedList();
        testDoublyLinkedList();
        testCircularLinkedList();
        // Queues (4) & Stack (1)
        testBoundedQueue();
        testCircularQueue();
        testPriorityQueue();
        testQueue();
        testStack();
        // Trees & Tries (9)
        testAVLTree();
        testBinarySearchTree();
        testBinaryTreeImplementation();
        testBinaryTree();
        testPrefixArray();
        testPrefixTrie();
        testSuffixArray();
        testSuffixTrie();
        testTrie();
        System.out.println(
            "All DataStructureTests passed (23/23 data structures, "
                + TestSupport.getPassedAssertions() + " assertions)."
        );
    }
}
