---
created: 2026-12-01
---
# Top K with Heap

## In one sentence
To get the k largest items, keep a min-heap of size k whose root is the smallest of the current top k: the bar a new item has to beat.

## How it works
- **Walk-through.** k = 2 over `[5,1,9,3,7]`:
  push 5 → `{5}`; push 1 → `{1,5}`; push 9 then pop the min 1 → `{5,9}`; push 3, pop 3 → `{5,9}`; push 7, pop 5 → `{7,9}`. Top 2 = 9, 7.
- **Why a *min*-heap for the *largest*:** the item you'd evict is the smallest of your current top k, and a min-heap exposes exactly that one in O(1).
- **Mirror image:** for the k smallest, use a max-heap of size k.
- **Why not just sort?** Sorting is O(n log n); a size-k heap is O(n log k), and it works on a stream you can't hold in memory.
- **Top k frequent:** count first with a [[Hash Map]], then run the heap over `(count, item)` pairs.
- **Alternatives:** quickselect finds the k-th element in O(n) average (O(n²) worst). Bucket-by-count gives top-k frequent in O(n) (see [[Frequency Counting]]).

## Complexity
| Approach                    | Time               | Space |
|-----------------------------|--------------------|-------|
| size-k heap                 | O(n log k)         | O(k)  |
| sort everything             | O(n log n)         | O(n)  |
| heapify all + pop k         | O(n + k log n)     | O(n)  |
| quickselect                 | O(n) avg, O(n²) worst | O(1) |

## In each language
- **Java:**
  ```java
  PriorityQueue<Integer> pq = new PriorityQueue<>();      // min-heap
  for (int x : nums) { pq.offer(x); if (pq.size() > k) pq.poll(); }
  int kthLargest = pq.peek();
  ```
- **Python:** `heapq` has this built in: `heapq.nlargest(k, nums)`, `heapq.nsmallest(k, nums, key=…)`, and `Counter(nums).most_common(k)` for frequencies. Gotchas: when tuples tie on count, Python compares the items next, so make sure they're comparable.
- **Go:** `container/heap`, using the `MinHeap` type from [[Heap]]. Gotchas: call `heap.Push(h, x)`, not `h.Push(x)`.

### Code template: k largest
```python
import heapq

def k_largest(nums: list[int], k: int) -> list[int]:
    heap: list[int] = []
    for x in nums:
        heapq.heappush(heap, x)
        if len(heap) > k:
            heapq.heappop(heap)             # evict the smallest
    return heap                             # heap order, NOT sorted
```
```go
// MinHeap implements heap.Interface — see [[Heap]].
func kLargest(nums []int, k int) []int {
	h := &MinHeap{}
	for _, x := range nums {
		heap.Push(h, x)
		if h.Len() > k {
			heap.Pop(h) // evict the smallest
		}
	}
	return *h // heap order, NOT sorted
}
```

## When to use it / pitfalls
**Signals:** "k largest / smallest", "k-th largest", "k most frequent", "k closest points", "top k in a stream".

**Pitfalls:**
- A max-heap of all n items (O(n) space, O(n log n)) when a size-k min-heap suffices.
- Expecting the result in sorted order; sort the k items at the end if needed.
- k > n.
- Ties in Python tuples hitting non-comparable items.

## Related
[[Heap]] · [[Frequency Counting]] · [[Hash Map]] · [[Sorting]] · [[Binary Search]]

## My notes

