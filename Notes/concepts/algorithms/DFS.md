---
created: 2026-12-01
---
# DFS

## In one sentence
Depth-first search follows one path as deep as it can before backtracking, using recursion or an explicit stack.

## How it works
- **Walk-through.** Adjacency `0:[1,2] 1:[0,3] 2:[0,3] 3:[1,2,4] 4:[3]`, start at 0:
  visit 0 → 1 → (0 seen) 3 → (1 seen) 2 → (0, 3 seen) back to 3 → 4. Order: `0, 1, 3, 2, 4`.
- **Visited set** for graphs, because of cycles. Trees don't need one.
- **Connected components:** loop over every node and start a DFS from each unvisited one. The number of starts is the number of components.
- **Directed cycle detection uses 3 states:** unvisited, *on the current path*, done. Reaching a node that's on the current path means there's a cycle. Example: `a→b→c→a`; at `c` you see `a`, which is still on the path.
- **Topological order:** the reverse of post-order (the order in which nodes *finish*).
- **Backtracking is DFS over choices:** choose → recurse → un-choose. Example: building subsets of `[1,2]` explores `[] → [1] → [1,2]`, backtrack → `[1]`, backtrack → `[] → [2]`.
- **Iterative version:** push onto a stack. It reaches the same nodes, but visit order can differ from the recursive version.

## Complexity
| Case                    | Time        | Space |
|-------------------------|-------------|-------|
| graph traversal         | O(V + E)    | O(V) (visited + stack depth) |
| grid R×C                | O(R·C)      | O(R·C) |
| backtracking (subsets)  | O(2ⁿ · n)   | O(n) depth |

## In each language
- **Java:**
  ```java
  void dfs(int u, List<List<Integer>> adj, boolean[] seen) {
      seen[u] = true;
      for (int v : adj.get(u)) if (!seen[v]) dfs(v, adj, seen);
  }
  ```
  Gotchas: deep graphs throw `StackOverflowError`.
- **Python:** a nested function closing over `seen`. Gotchas: the recursion limit is 1000 by default. *Assigning* an outer variable inside the nested function needs `nonlocal` (mutating a list doesn't). Append `path.copy()`, not `path`.
- **Go:** a recursive closure must be declared first (`var dfs func(int)`); `dfs := func…` can't call itself. Gotchas: `res = append(res, path)` stores a slice that shares memory with `path`, so later changes leak in; use `slices.Clone(path)`.

### Code template: count connected components
```python
def count_components(adj: list[list[int]]) -> int:
    seen = [False] * len(adj)

    def dfs(u: int) -> None:
        seen[u] = True
        for v in adj[u]:
            if not seen[v]:
                dfs(v)

    count = 0
    for u in range(len(adj)):
        if not seen[u]:
            dfs(u)
            count += 1
    return count
```
```go
func countComponents(adj [][]int) int {
	seen := make([]bool, len(adj))
	var dfs func(u int)
	dfs = func(u int) {
		seen[u] = true
		for _, v := range adj[u] {
			if !seen[v] {
				dfs(v)
			}
		}
	}
	count := 0
	for u := range adj {
		if !seen[u] {
			dfs(u)
			count++
		}
	}
	return count
}
```

## When to use it / pitfalls
**Signals:** "number of islands/components", "is there a path", "all paths / combinations / permutations" (backtracking), "detect a cycle", "course schedule" (topological order), most tree problems.

**Pitfalls:**
- No visited set, which recurses forever.
- Recursion depth on large inputs.
- Using DFS for shortest paths (use [[BFS]]).
- Forgetting to undo the choice in backtracking.
- Storing a reference to the mutable path instead of a copy.

## Related
[[Recursion]] · [[Stack]] · [[Graph]] · [[Grid]] · [[Tree Traversals]] · [[BFS]] · [[Memoization and DP]]

## My notes

