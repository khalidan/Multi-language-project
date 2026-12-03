---
created: 2026-12-01
---
# BFS

## In one sentence
Breadth-first search explores a graph layer by layer from a start node using a FIFO queue, so it reaches every node by a shortest path when edges are unweighted.

## How it works
- **Walk-through.** Graph `0–1, 0–2, 1–3, 2–3, 3–4`, start at 0:
  queue `[0]` → pop 0, enqueue 1, 2 → pop 1, enqueue 3 → pop 2 (3 already seen) → pop 3, enqueue 4 → pop 4.
  Distances: `0:0, 1:1, 2:1, 3:2, 4:3`.
- **Why shortest:** every node at distance d is dequeued before any at d+1, so the first time you reach a node is via a fewest-edges path.
- **Mark visited when you *enqueue*, not when you dequeue.** Otherwise node 3 above would be enqueued twice (from 1 and from 2), and on dense graphs that blows up.
- **Level by level:** read `len(queue)` at the start of a round and process exactly that many. That round is one level (used for level-order traversal and "minutes until…").
- **Multi-source:** put *all* sources in the queue at distance 0. Example: every rotten orange starts at minute 0.
- **Weights change the tool:** with weighted edges use Dijkstra (a [[Heap]] instead of a queue). For 0/1 weights, use a deque, pushing 0-weight edges to the front.

## Complexity
| Case          | Time     | Space |
|---------------|----------|-------|
| graph         | O(V + E) | O(V)  |
| grid R×C      | O(R·C)   | O(R·C)|

## In each language
- **Java:** `ArrayDeque` with `offer` / `poll`.
  ```java
  Deque<Integer> q = new ArrayDeque<>(List.of(start));
  boolean[] seen = new boolean[n]; seen[start] = true;
  while (!q.isEmpty()) { int u = q.poll();
      for (int v : adj.get(u)) if (!seen[v]) { seen[v] = true; q.offer(v); } }
  ```
- **Python:** `collections.deque` with `append` / `popleft`. Never `list.pop(0)`, which is O(n) per pop. See the template.
- **Go:** a slice queue, `x := q[0]; q = q[1:]`. See the template.

### Code template: distances from `start`
```python
from collections import deque

def bfs(adj: list[list[int]], start: int) -> list[int]:
    dist = [-1] * len(adj)            # -1 = unvisited; doubles as the visited set
    dist[start] = 0
    q = deque([start])
    while q:
        u = q.popleft()
        for v in adj[u]:
            if dist[v] == -1:
                dist[v] = dist[u] + 1
                q.append(v)
    return dist
```
```go
func bfs(adj [][]int, start int) []int {
	dist := make([]int, len(adj))
	for i := range dist {
		dist[i] = -1 // unvisited
	}
	dist[start] = 0
	q := []int{start}
	for len(q) > 0 {
		u := q[0]
		q = q[1:]
		for _, v := range adj[u] {
			if dist[v] == -1 {
				dist[v] = dist[u] + 1
				q = append(q, v)
			}
		}
	}
	return dist
}
```

## When to use it / pitfalls
**Signals:** "shortest path" / "minimum number of steps/moves/transformations" with unweighted moves, "nearest", "level order", "spreads each minute", word ladder.

**Pitfalls:**
- Marking visited on dequeue.
- Using DFS for shortest paths.
- Applying BFS to weighted edges.
- Not handling unreachable nodes (they stay `-1`).
- Forgetting the case where start == target.

## Related
[[Queue and Deque]] · [[Graph]] · [[Grid]] · [[Tree Traversals]] · [[DFS]] · [[Heap]]

## My notes

