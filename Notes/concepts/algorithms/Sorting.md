---
created: 2026-12-01
---
# Sorting

## In one sentence
Rearranging elements into order. Comparison sorts need O(n log n) in the worst case, and every language's built-in sort is the right default.

## How it works
- **Merge sort:** split in half, sort each half, merge. `[5,2,4,1]` → `[5,2] [4,1]` → `[2,5] [1,4]` → merge by repeatedly taking the smaller front: 1, 2, 4, 5. It's always O(n log n), uses O(n) extra space, and is stable.
- **Quicksort:** pick a pivot and partition into smaller-left / larger-right, then recurse. O(n log n) on average, but O(n²) if the pivots are consistently bad. Sorts in place.
- **Stability** = equal elements keep their original relative order. This matters for multi-key sorts: sort people by name, then *stably* by age, and people of the same age stay in name order.
- **What the built-ins use:** Python `sort` and Java object sorts use Timsort (stable, very fast on partly-sorted data). Java `int[]` uses dual-pivot quicksort. Go's `slices.Sort` uses pdqsort, which is **not stable**.
- **Non-comparison sorts:** counting sort runs in O(n + k) when values are small integers in range k. Example: sorting exam scores 0–100.
- **Sorting is often a preprocessing step** that unlocks [[Two Pointers]], [[Binary Search]] or greedy sweeps (e.g. merge intervals sorted by start).

## Complexity
| Algorithm         | Time (avg / worst)      | Extra space | Stable |
|-------------------|-------------------------|-------------|--------|
| Timsort (built-in)| O(n log n) / O(n log n) | O(n)        | yes    |
| merge sort        | O(n log n) / O(n log n) | O(n)        | yes    |
| quicksort         | O(n log n) / O(n²)      | O(log n)    | no     |
| counting sort     | O(n + k)                | O(k)        | can be |
| insertion sort    | O(n²), O(n) if nearly sorted | O(1)   | yes    |

## In each language
- **Java:**
  ```java
  Arrays.sort(nums);                                        // int[]: ascending only
  people.sort(Comparator.comparingInt(Person::age).thenComparing(Person::name));
  intervals.sort((x, y) -> Integer.compare(x[0], y[0]));    // List<int[]>
  ```
  Gotchas: `(x, y) -> x - y` can overflow. `Arrays.sort(int[])` takes no comparator, so to sort descending, box to `Integer[]` or reverse afterwards.
- **Python:**
  ```python
  nums.sort()                                    # in place, returns None
  by_len = sorted(words, key=len, reverse=True)  # new list
  people.sort(key=lambda p: (-p.age, p.name))    # age desc, then name asc
  ```
  Gotchas: `xs = xs.sort()` sets `xs` to `None`. There's no comparator argument; use `key=` (or `functools.cmp_to_key` as a last resort).
- **Go:**
  ```go
  slices.Sort(nums) // Go 1.21+
  slices.SortFunc(people, func(a, b Person) int {
      return cmp.Or(cmp.Compare(a.Age, b.Age), strings.Compare(a.Name, b.Name)) // cmp.Or: 1.22+
  })
  ```
  Gotchas: not stable, so use `slices.SortStableFunc` when it matters. Older code uses `sort.Slice(s, func(i, j int) bool {…})`.

### Code template: merge sort
```python
def merge_sort(a: list[int]) -> list[int]:
    if len(a) <= 1:
        return a
    mid = len(a) // 2
    left, right = merge_sort(a[:mid]), merge_sort(a[mid:])
    out, i, j = [], 0, 0
    while i < len(left) and j < len(right):
        if left[i] <= right[j]:          # <= keeps it stable
            out.append(left[i])
            i += 1
        else:
            out.append(right[j])
            j += 1
    return out + left[i:] + right[j:]
```
```go
func mergeSort(a []int) []int {
	if len(a) <= 1 {
		return a
	}
	left, right := mergeSort(a[:len(a)/2]), mergeSort(a[len(a)/2:])
	out := make([]int, 0, len(a))
	i, j := 0, 0
	for i < len(left) && j < len(right) {
		if left[i] <= right[j] {
			out = append(out, left[i])
			i++
		} else {
			out = append(out, right[j])
			j++
		}
	}
	out = append(out, left[i:]...)
	return append(out, right[j:]...)
}
```

## When to use it / pitfalls
**Signals:** "merge intervals", "meeting rooms", "closest pair", "group anagrams" (sort characters), greedy by deadline/size, "k-th largest" (or use a [[Heap]]).

**Pitfalls:**
- Sorting when an O(n) hash-map or counting solution exists.
- Losing original indices: sort `(value, index)` pairs.
- Comparator overflow.
- Python's `sort()` returns `None`.
- Assuming Go's sort is stable.

## Related
[[Two Pointers]] · [[Binary Search]] · [[Heap]] · [[Top K with Heap]] · [[Recursion]] · [[Array]]

## My notes

