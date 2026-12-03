---
created: 2026-12-01
---
# Prefix Sum

## In one sentence
Precompute running totals so the sum of any range is one subtraction: `sum(a[l..r]) = prefix[r+1] − prefix[l]`.

## How it works
- **Build:** `prefix[0] = 0`, `prefix[i+1] = prefix[i] + a[i]`.
  `a = [3,1,4,1,5]` → `prefix = [0,3,4,8,9,14]`.
- **Query:** `sum(a[1..3]) = 1+4+1 = 6 = prefix[4] − prefix[1] = 9 − 3`. ✓
- **The leading 0** means ranges starting at index 0 need no special case.
- **Subarray sum equals k (works with negatives):** a subarray ending at `i` sums to `k` exactly when some earlier prefix equals `running − k`. Count earlier prefixes in a hash map seeded with `{0: 1}` (the empty prefix).
  `a = [1,2,3], k = 3`: running 1 → need −2 (0 found); running 3 → need 0 (1 found: `[1,2]`); running 6 → need 3 (1 found: `[3]`). Total 2.
- **Variants:** prefix XOR, prefix counts (e.g. map 0 → −1 to find "equal 0s and 1s"), prefix/suffix *products*.
- **2D:** `P[r+1][c+1] = a[r][c] + P[r][c+1] + P[r+1][c] − P[r][c]`. Any rectangle sum is then 4 lookups.
- **Difference array (the inverse):** to add v to `[l, r]` many times, do `d[l] += v; d[r+1] −= v` for each update, then prefix-sum `d` once at the end.

## Complexity
| Operation                       | Time    | Space |
|---------------------------------|---------|-------|
| build                           | O(n)    | O(n)  |
| range-sum query                 | O(1)    | O(1)  |
| count subarrays with sum k      | O(n)    | O(n)  |
| 2D build / query                | O(R·C) / O(1) | O(R·C) |

## In each language
- **Java:**
  ```java
  long[] pre = new long[n + 1];                  // long: big sums overflow int
  for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + a[i];
  long rangeSum = pre[r + 1] - pre[l];
  ```
- **Python:** `itertools.accumulate`.
  ```python
  from itertools import accumulate
  pre = list(accumulate(a, initial=0))           # [0, a0, a0+a1, ...]
  range_sum = pre[r + 1] - pre[l]
  ```
  Gotchas: no overflow worries (ints are arbitrary precision).
- **Go:** no helper; write the loop. `int` is 64-bit on 64-bit platforms.
  ```go
  pre := make([]int, len(a)+1)
  for i, x := range a { pre[i+1] = pre[i] + x }
  rangeSum := pre[r+1] - pre[l]
  ```

### Code template: count subarrays summing to k
```python
def count_subarrays_with_sum(a: list[int], k: int) -> int:
    seen: dict[int, int] = {0: 1}        # prefix value → times seen
    total = running = 0
    for x in a:
        running += x
        total += seen.get(running - k, 0)   # query BEFORE recording
        seen[running] = seen.get(running, 0) + 1
    return total
```
```go
func countSubarraysWithSum(a []int, k int) int {
	seen := map[int]int{0: 1}
	total, running := 0, 0
	for _, x := range a {
		running += x
		total += seen[running-k] // missing key reads as 0
		seen[running]++
	}
	return total
}
```

## When to use it / pitfalls
**Signals:** "sum of range / subarray", many range queries on static data, "subarray sum equals k", "count subarrays with …", "equal number of 0s and 1s", "product of array except self", negatives present (where a [[Sliding Window]] fails).

**Pitfalls:**
- Forgetting the `{0: 1}` seed.
- Recording before querying, which counts an empty subarray when k = 0.
- Off-by-one between `prefix[i]` and `a[i]`.
- `int` overflow in Java.

## Related
[[Array]] · [[Hash Map]] · [[Sliding Window]] · [[Frequency Counting]] · [[Memoization and DP]] · [[Grid]]

## My notes

