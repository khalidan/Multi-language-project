---
created: 2026-12-01
---
# Graph

## In one sentence
A set of vertices (nodes) connected by edges, which may be directed or undirected, weighted or unweighted, and may contain cycles.

## How it works
- **Adjacency list** (the default): for each node, the list of its neighbours. Undirected edges `(0,1) (0,2) (1,2) (2,3)` become:
  `0: [1,2]` · `1: [0,2]` · `2: [0,1,3]` · `3: [2]`. Each undirected edge is stored twice, once per direction.
- **Adjacency matrix:** a V×V boolean grid, `m[u][v] = true` if there's an edge. Checking an edge is O(1), but it uses O(V²) space, which only pays off for dense graphs.
- **Edge lists** are how problems usually give input. Convert them to an adjacency list first.
- **Visited set is mandatory.** Cycles mean you'd loop forever without one. Example: 0 → 1 → 2 → 0 → … .
- **Disconnected graphs:** loop over *all* nodes and start a traversal from each unvisited one. The number of starts equals the number of connected components.
- **Directed + dependencies → topological sort** (Kahn's algorithm): repeatedly remove nodes with in-degree 0. Example: `a→b, b→c` gives order a, b, c. If some nodes are never removed, there's a cycle.
- [[Tree]]s are connected acyclic graphs; [[Grid]]s are implicit graphs.

## Complexity
| Operation             | Adjacency list | Adjacency matrix |
|-----------------------|----------------|------------------|
| space                 | O(V + E)       | O(V²)            |
| is u–v an edge?       | O(deg u)       | O(1)             |
| iterate neighbours of u | O(deg u)     | O(V)             |
| BFS / DFS             | O(V + E)       | O(V²)            |

## In each language
- **Java:**
  ```java
  List<List<Integer>> adj = new ArrayList<>();
  for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
  for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
  ```
- **Python:**
  ```python
  adj: list[list[int]] = [[] for _ in range(n)]   # NOT [[]] * n (one shared list)
  for u, v in edges:
      adj[u].append(v)
      adj[v].append(u)
  ```
  Gotchas: with `defaultdict(list)`, *reading* a missing key inserts it. Doing that while iterating over the dict raises `RuntimeError: dictionary changed size`. Isolated nodes don't appear unless you add them.
- **Go:**
  ```go
  adj := make([][]int, n)
  for _, e := range edges {
      adj[e[0]] = append(adj[e[0]], e[1])
      adj[e[1]] = append(adj[e[1]], e[0])
  }
  ```
  Gotchas: appending to a nil slice is fine (unlike writing to a nil map). Use `map[string][]string` for non-integer labels.

## When to use it / pitfalls
**Signals:** "network", "connections", "friends", "prerequisites / dependencies / order" (directed, topological sort), "islands", "shortest path", "connected components", "is there a path".

**Pitfalls:**
- Forgetting the reverse edge in an undirected graph.
- No visited set, which means infinite loops.
- Assuming the graph is connected.
- Nodes labelled `1..n` when you allocated `0..n-1`.
- Using BFS on weighted edges; use Dijkstra with a [[Heap]].

## Related
[[BFS]] · [[DFS]] · [[Grid]] · [[Tree]] · [[Hash Map]] · [[Heap]] · [[Recursion]]

## My notes

