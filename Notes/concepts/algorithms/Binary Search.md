---
created: 2026-12-01
---
# Binary Search

## In one sentence
Repeatedly halve a sorted (or monotonic) search space by checking the middle, finding a target or boundary in O(log n).

## How it works
- **Walk-through:** find 7 in `[1,3,5,7,9,11]`. `lo=0, hi=5, mid=2` → 5 < 7 → `lo=3`; `mid=4` → 9 > 7 → `hi=3`; `mid=3` → 7, found. That's 3 steps for 6 items; ~20 steps for 1,000,000.
- **Think "first true", not "find x".** Most problems are: over indices, a condition goes `false false … true true`; find the first `true`. Lower bound = first index with `a[i] >= target`. If the target is absent, that's where it *would* be inserted.
- **Half-open `[lo, hi)`** template: `hi = mid` when `ok(mid)` (mid might be the answer), `lo = mid + 1` otherwise. The loop ends when `lo == hi`, and that's the answer.
- **Binary search on the answer.** Example: "smallest ship capacity that ships all packages within D days." `ok(cap)` = "can ship within D days with this capacity" is monotonic (bigger capacity never hurts), so binary-search `cap` over `[max(weights), sum(weights)]`.
- **Overflow:** `mid = lo + (hi - lo) / 2` in Java/Go, because `(lo + hi)` can overflow `int`. Python ints don't overflow.

## Complexity
| Operation                  | Time                       | Space |
|----------------------------|----------------------------|-------|
| search sorted array        | O(log n)                   | O(1) iterative |
| search on answer           | O(log(range) × cost of ok) | O(1)  |

## In each language
- **Java:** `Arrays.binarySearch` / `Collections.binarySearch` return the index if found, else `-(insertionPoint) - 1`. With duplicates, there's no guarantee *which* match you get.
  ```java
  int i = Arrays.binarySearch(a, 7);
  int insertAt = i >= 0 ? i : -i - 1;
  ```
- **Python:** `bisect_left` = first index with `a[i] >= x`; `bisect_right` = first with `a[i] > x`. Both take `key=` (3.10+).
  ```python
  from bisect import bisect_left, bisect_right
  i = bisect_left(a, 7)
  found = i < len(a) and a[i] == 7
  count_of_7 = bisect_right(a, 7) - bisect_left(a, 7)
  ```
- **Go:** `slices.BinarySearch` returns `(pos, found)`; `sort.Search(n, pred)` returns the smallest `i` in `[0, n)` where `pred(i)` is true (`n` if none).
  ```go
  i, found := slices.BinarySearch(a, 7)
  j := sort.Search(len(a), func(k int) bool { return a[k] >= 7 }) // lower bound
  ```

### Code template: first index where `ok` is true
```python
def first_true(lo: int, hi: int, ok) -> int:
    """Smallest x in [lo, hi) with ok(x) True; returns hi if none."""
    while lo < hi:
        mid = (lo + hi) // 2
        if ok(mid):
            hi = mid
        else:
            lo = mid + 1
    return lo
```
```go
func firstTrue(lo, hi int, ok func(int) bool) int {
	for lo < hi {
		mid := lo + (hi-lo)/2
		if ok(mid) {
			hi = mid
		} else {
			lo = mid + 1
		}
	}
	return lo
}
```

## When to use it / pitfalls
**Signals:** "sorted", "O(log n)", "first/last occurrence", "minimum X such that…" / "maximum X such that…", rotated sorted array, integer square root, huge answer ranges (10⁹).

**Pitfalls:**
- Infinite loops: `lo = mid` with `mid` rounding down never moves when `hi = lo + 1`.
- Mixing inclusive `[lo, hi]` and half-open `[lo, hi)` styles in one loop.
- A non-monotonic predicate.
- Not checking that the returned index is `< len(a)` and actually equals the target.

## Related
[[Array]] · [[Binary Search Tree]] · [[Sorting]] · [[Two Pointers]] · [[Prefix Sum]]

## My notes

