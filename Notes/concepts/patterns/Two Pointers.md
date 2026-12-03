---
created: 2026-12-01
---
# Two Pointers

## In one sentence
Move two indices through the data, each step advancing one of them based on a comparison, to replace an O(n²) pair search with a single O(n) pass.

## How it works
- **Opposite ends (sorted input).** Find a pair summing to 9 in `[1,2,4,7,11]`:
  `l=1, r=11` → 12 > 9 → `r--`; `1+7=8` < 9 → `l++`; `2+7=9` → found.
  Why moving `r` is safe: when the sum is too big and `a[l]` is already the smallest remaining value, `a[r]` can't be in any answer.
- **Same direction (read/write).** Compact a sorted array in place, e.g. remove duplicates from `[1,1,2,3,3]`. `write` marks the end of the kept prefix, and `read` scans ahead copying each new value to `write`. Result: `[1,2,3 | …]`, length 3.
- **One pointer per sequence.** Merge two sorted arrays, or check whether `s` is a subsequence of `t`: advance in `t` every step, and in `s` only on a match.
- **Palindrome check:** `l` and `r` walk toward the middle comparing characters. `"racecar"` → r/r, a/a, c/c → meet → palindrome.
- **Each pointer only moves forward (or only backward),** so total moves ≤ 2n.

## Complexity
| Variant                    | Time                     | Space |
|----------------------------|--------------------------|-------|
| single pass                | O(n)                     | O(1)  |
| with an initial sort       | O(n log n)               | O(1)–O(n) |
| 3Sum (fix one + two-pointer) | O(n²)                  | O(1)  |

## In each language
- **Java:** plain `int` indices.
  ```java
  int l = 0, r = a.length - 1;
  while (l < r) { int s = a[l] + a[r];
      if (s == target) return new int[]{l, r}; else if (s < target) l++; else r--; }
  ```
- **Python:** `while l < r:` with tuple swaps (`a[l], a[r] = a[r], a[l]`) and no temp variable. Gotchas: reach for this only after checking a `set`/`dict` isn't simpler for unsorted input.
- **Go:** there's no `while`; write `for l < r { … }`, and swap with `a[l], a[r] = a[r], a[l]`. Return `(i, j int, ok bool)` instead of a sentinel array.
- **Java habits to drop:** returning `new int[]{-1, -1}` for "not found". Python returns `None` (typed `tuple[int, int] | None`); Go returns an `ok` bool.

### Code template: pair with target sum in a sorted array
```python
def pair_with_sum(a: list[int], target: int) -> tuple[int, int] | None:
    l, r = 0, len(a) - 1              # a must be sorted
    while l < r:
        s = a[l] + a[r]
        if s == target:
            return l, r
        if s < target:
            l += 1                    # need bigger: move the small end up
        else:
            r -= 1                    # need smaller: move the big end down
    return None
```
```go
func pairWithSum(a []int, target int) (int, int, bool) {
	l, r := 0, len(a)-1 // a must be sorted
	for l < r {
		switch s := a[l] + a[r]; {
		case s == target:
			return l, r, true
		case s < target:
			l++
		default:
			r--
		}
	}
	return 0, 0, false
}
```

## When to use it / pitfalls
**Signals:** "sorted array", "pair / triplet that sums to", "in place", "O(1) extra space", "palindrome", "reverse", "merge two sorted", "container with most water".

**Pitfalls:**
- Using opposite-ends on unsorted input.
- `l <= r` when an element can't pair with itself.
- Not skipping duplicates in 3Sum.
- Sorting destroys original indices; if the answer needs them, sort `(value, index)` pairs or use a [[Hash Map]].

## Related
[[Sliding Window]] · [[Fast and Slow Pointers]] · [[Binary Search]] · [[Sorting]] · [[Array]] · [[String]] · [[Linked List]]

## My notes

