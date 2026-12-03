---
created: 2026-12-01
---
# Grid

## In one sentence
A 2D array treated as an implicit graph, where each cell is a node and its neighbours are the adjacent cells.

## How it works
- **Cell = node, no adjacency list needed.** The neighbours of `(r, c)` come from direction vectors: 4-directional `(-1,0) (1,0) (0,-1) (0,1)`; 8-directional adds the diagonals.
- **Bounds check before every access:** `0 <= nr < rows and 0 <= nc < cols`.
- **Example (count islands, 4-directional):**
  ```
  1 1 0
  0 1 0
  0 0 1
  ```
  A DFS from (0,0) reaches (0,1), then (1,1), which is island #1. (2,2) touches no other land (diagonals don't count) → island #2. Answer: 2.
- **Visited:** keep a separate `bool` grid, or overwrite the cell (e.g. `'1'` → `'0'`) if you're allowed to mutate the input.
- **Flatten a cell to one int:** `id = r * cols + c`; back again with `r = id / cols`, `c = id % cols`. This is handy for sets and union-find.
- **Shortest path in a maze** = [[BFS]] from the start. "Spreads every minute" problems = multi-source BFS starting from all sources at once.

## Complexity
| Operation            | Time     | Space    |
|----------------------|----------|----------|
| visit every cell     | O(R·C)   | O(1)     |
| BFS / DFS            | O(R·C)   | O(R·C)   |
| neighbours of a cell | O(1)     | O(1)     |

## In each language
- **Java:**
  ```java
  int[][] g = new int[rows][cols];
  int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
  for (int[] d : dirs) { int nr = r + d[0], nc = c + d[1];
      if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) { /* neighbour */ } }
  ```
- **Python:**
  ```python
  grid = [[0] * cols for _ in range(rows)]      # NOT [[0] * cols] * rows
  for dr, dc in ((1, 0), (-1, 0), (0, 1), (0, -1)):
      nr, nc = r + dr, c + dc
      if 0 <= nr < rows and 0 <= nc < cols: ...
  ```
  Gotchas: `[[0] * cols] * rows` makes every row the *same* list, so setting one cell changes the whole column. Negative indices don't raise: `grid[-1][0]` silently reads the last row, so the bounds check matters even more.
- **Go:**
  ```go
  grid := make([][]int, rows)
  for i := range grid { grid[i] = make([]int, cols) }
  dirs := [4][2]int{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}
  for _, d := range dirs { nr, nc := r+d[0], c+d[1]; _, _ = nr, nc }
  ```
  Gotchas: there's no 2D `make`, so allocate each row. Out-of-range indexing panics.

## When to use it / pitfalls
**Signals:** "matrix", "board", "map of '1's and '0's", "islands", "flood fill", "maze", "minimum steps", "rotting / spreading", DP over grid paths.

**Pitfalls:**
- Swapping `(x, y)` with `(row, col)`.
- `grid[0]` on an empty grid.
- In BFS, marking visited when *dequeuing*, which enqueues the same cell many times.
- Recursive DFS on a 1000×1000 grid in Python blows the recursion limit; use an explicit stack or BFS.

## Related
[[Graph]] · [[BFS]] · [[DFS]] · [[Array]] · [[Memoization and DP]] · [[Prefix Sum]]

## My notes

