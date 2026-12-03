---
created: 2026-12-01
---
# Heap

## In one sentence
A complete binary tree stored in an array where every parent is ≤ its children (min-heap), so the smallest item is always at index 0.

## How it works
- **Array layout (0-based):** children of `i` sit at `2i+1` and `2i+2`, and the parent at `(i-1)/2`. There are no pointers.
- **Push = append + sift up.** Min-heap `[1,3,5,7]`, push 2 → `[1,3,5,7,2]`. Its parent (index 1) is 3 > 2, so swap → `[1,2,5,7,3]`. The next parent is 1 < 2, so stop.
- **Pop = take root, move last to root, sift down.** Pop from `[1,2,5,7,3]` returns 1. Move 3 to the root → `[3,2,5,7]`. The smaller child is 2 < 3, so swap → `[2,3,5,7]`. 3's child is 7 > 3, so stop.
- **Only the top is ordered.** `[1,3,2,7,4]` is a valid min-heap but not sorted, and iterating a heap does *not* give sorted order.
- **Heapify** (building from n items) is O(n), not O(n log n).
- **Max-heap:** flip the comparison (Java/Go), or push negated values (Python).

## Complexity
| Operation             | Time     | Space |
|-----------------------|----------|-------|
| peek min              | O(1)     | O(1)  |
| push / pop            | O(log n) | O(1)  |
| heapify n items       | O(n)     | O(1) in place |
| find / remove arbitrary | O(n)   |       |
| total                 |          | O(n)  |

## In each language
- **Java:** `PriorityQueue<E>` (a min-heap by default).
  ```java
  PriorityQueue<Integer> minH = new PriorityQueue<>();
  PriorityQueue<Integer> maxH = new PriorityQueue<>(Comparator.reverseOrder());
  PriorityQueue<int[]> byDist = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));
  minH.offer(5); int top = minH.poll();
  ```
  Gotchas: the comparator `(a, b) -> a - b` can overflow, so use `Integer.compare`. `toString()` and the iterator aren't sorted. `remove(obj)` is O(n).
- **Python:** `heapq` functions on a plain `list` (min-heap only).
  ```python
  import heapq
  h: list[tuple[int, str]] = []
  heapq.heappush(h, (dist, node))      # tuples compare element by element
  d, node = heapq.heappop(h)
  heapq.heapify(xs)                    # O(n), in place
  ```
  Gotchas: for a max-heap, push `-x`. If two tuples tie on priority, Python compares the next element, and a non-comparable object there raises `TypeError`. Add a counter: `(priority, count, item)`.
- **Go:** `container/heap`. Implement `heap.Interface` on your own type.
  ```go
  type MinHeap []int
  func (h MinHeap) Len() int           { return len(h) }
  func (h MinHeap) Less(i, j int) bool { return h[i] < h[j] } // > for a max-heap
  func (h MinHeap) Swap(i, j int)      { h[i], h[j] = h[j], h[i] }
  func (h *MinHeap) Push(x any)        { *h = append(*h, x.(int)) }
  func (h *MinHeap) Pop() any {
      old := *h
      x := old[len(old)-1]
      *h = old[:len(old)-1]
      return x
  }
  // h := &MinHeap{3, 1}; heap.Init(h); heap.Push(h, 2); x := heap.Pop(h).(int)
  ```
  Gotchas: call the **package** functions `heap.Push(h, x)` / `heap.Pop(h)`. Calling the methods `h.Push` / `h.Pop` directly only appends or removes and doesn't restore heap order.

## When to use it / pitfalls
**Signals:** "k largest/smallest", "k-th", "merge k sorted lists", "median of a stream" (two heaps), "repeatedly take the min/max", Dijkstra, scheduling by deadline.

**Pitfalls:**
- Using a heap when one sort would do.
- Forgetting Java and Python default to a **min**-heap.
- Keeping all n items when a size-k heap suffices (see [[Top K with Heap]]).

## Related
[[Top K with Heap]] · [[Tree]] · [[Sorting]] · [[Graph]] · [[Queue and Deque]] · [[Binary Search Tree]]

## My notes

