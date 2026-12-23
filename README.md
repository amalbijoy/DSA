# DSA

Java examples of [data structures](Data-Structures/) and [algorithms](Algorithms/), with [bootcamp notes](Notes/) and a [PDF reference](NOTES.pdf).

## Coverage

### Data structures

- Graphs: adjacency list/matrix, BFS, DFS, Dijkstra
- Hash table
- Singly, doubly, and circular linked lists
- Linear, circular, bounded, and priority queues
- Stack
- Trees: binary tree, BST, AVL tree, trie, and prefix/suffix structures

### Searching

- Linear search
- Binary search
- Uniform binary search
- Fibonacci search
- Interpolation search

### Sorting

- Bubble sort
- Selection sort
- Insertion sort
- Quick sort
- Radix sort
- Merge sort
- Shell sort
- Heap sort

## How the repository is organized

Each topic has its own directory. Start with [binary search](Algorithms/Searching-Algorithms/Binary-Search/BinarySearch.java) to see how the midpoint and bounds change as the search narrows.

## Run an example

Use a JDK with `javac` and `java` on your path. The [CI workflow](.github/workflows/ci.yml) uses Java 21. From the repository root, run these commands in a shell.

```bash
mkdir -p build/classes
javac -d build/classes Algorithms/Searching-Algorithms/Binary-Search/BinarySearch.java
java -cp build/classes BinarySearch
```

Enter the array length, the values in ascending order and the key to find, each on a separate line.

```text
5
2 4 6 8 10
8
```

The program reports index `3` for the key `8`. Try an absent key such as `7` or an unsorted array to see how the program handles each case.

## Checks

GitHub Actions compiles the binary search, Hoare quicksort, Dijkstra, hash table and AVL tree examples on pushes and pull requests. These checks cover compilation only.

## Provenance

This repository is a fork of [Pranav-173/DSA](https://github.com/Pranav-173/DSA). The commit history records the authors of the examples and notes.

## License

See [LICENSE](LICENSE).
