---
created: 2026-12-01
---
# Sliding Window

## In one sentence
Maintain a contiguous range `[left, right]` over an array or string, updating a running summary as the window slides instead of recomputing each subarray from scratch.

## How it works
- **Fixed size k.** Max sum of 3 consecutive values in `[2,1,5,1,3,2]`:
  first window `2+1+5 = 8`; slide: `8 − 2 + 1 = 7`, `7 − 1 + 3 = 9`, `9 − 5 + 2 = 6` → max 9. Each slide is O(1): add the new right element, drop the old left one.
- **Variable size:** expand `right` every step. *While* the window is invalid, shrink from `left`. Then record the answer.
  Longest substring without repeats, `"abcabcbb"`: grow to `"abc"` (3); adding `a` makes it invalid → drop the left `a` → `"bca"` (3); … best = 3.
- **Why O(n) despite the nested loop:** each index enters the window once and leaves at most once, so there are ≤ 2n pointer moves in total.
- **It needs monotonicity:** shrinking a valid window must keep it valid. With negative numbers, "sum ≤ k" breaks this (removing an element can *raise* the sum), so use [[Prefix Sum]] + [[Hash Map]] instead.
- **"Exactly k" trick:** `exactly(k) = atMost(k) − atMost(k − 1)`.
- **Window maximum:** keep a decreasing deque of indices (see [[Monotonic Stack]]).

## Complexity
| Variant              | Time | Space |
|----------------------|------|-------|
| fixed window, sum    | O(n) | O(1)  |
| variable, with counts| O(n) | O(alphabet) or O(k) |

## In each language
- **Java:**
  ```java
  Map<Character, Integer> cnt = new HashMap<>();
  for (int l = 0, r = 0; r < s.length(); r++) {
      cnt.merge(s.charAt(r), 1, Integer::sum);
      // while (invalid) cnt.merge(s.charAt(l++), -1, Integer::sum);
  }
  ```
- **Python:** a `dict` or `Counter` for window contents. Gotchas: if you use `len(counter)` as "distinct in window", `del` keys whose count drops to 0, because zero entries still count.
- **Go:** `map[byte]int`, or `[128]int` for ASCII (faster, and the zero value means no `make` is needed). Gotchas: indexing a string gives bytes, which is fine for ASCII and wrong for Unicode.

### Code template: longest window that stays valid
```python
def longest_unique(s: str) -> int:
    count: dict[str, int] = {}
    best = left = 0
    for right, ch in enumerate(s):
        count[ch] = count.get(ch, 0) + 1      # expand
        while count[ch] > 1:                  # invalid → shrink
            count[s[left]] -= 1
            left += 1
        best = max(best, right - left + 1)    # window is valid here
    return best
```
```go
func longestUnique(s string) int {
	var count [128]int // assumes ASCII
	best, left := 0, 0
	for right := 0; right < len(s); right++ {
		count[s[right]]++
		for count[s[right]] > 1 {
			count[s[left]]--
			left++
		}
		best = max(best, right-left+1)
	}
	return best
}
```

## When to use it / pitfalls
**Signals:** "longest / shortest / max / min **contiguous** subarray or substring", "at most k", "window of size k", "contains all characters of", "no repeats".

**Pitfalls:**
- `if` instead of `while` when shrinking.
- Off-by-one in window length: it's `right − left + 1`.
- Recording the answer while the window is still invalid.
- Using a window on data with negative numbers.
- Applying it to *subsequences*, which aren't contiguous.

## Related
[[Two Pointers]] · [[Frequency Counting]] · [[Hash Map]] · [[Prefix Sum]] · [[Monotonic Stack]] · [[Queue and Deque]] · [[String]]

## My notes

