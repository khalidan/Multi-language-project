---
created: 2026-12-01
---
# Frequency Counting

## In one sentence
Count how often each element occurs in one pass, then answer the question from the counts instead of comparing elements pairwise.

## How it works
- **Anagram example:** `"listen"` and `"silent"` both count to `{l:1, i:1, s:1, t:1, e:1, n:1}`, so they're anagrams. That's O(n), versus O(n log n) for sorting both strings.
- **Pick the container by key space:**
  - arbitrary keys → [[Hash Map]] / `Counter`
  - lowercase letters → `int[26]`, index `c - 'a'` (`'d' → 3`)
  - ASCII → `int[128]`
- **+1 / −1 in one pass:** increment for each char in `s` and decrement for each char in `t`. If every count ends at 0, they're anagrams. No second map needed.
- **Bucket by frequency:** a count can't exceed n, so `buckets[f]` = the elements seen exactly f times. Reading buckets from high to low gives the top-k frequent in O(n).
- **Combines with other patterns:** counts of the current window ([[Sliding Window]]); counts of prefix sums ([[Prefix Sum]]); counts → heap ([[Top K with Heap]]).
- **Majority element** (> n/2): any counting approach works. Boyer–Moore voting does it in O(1) space.

## Complexity
| Operation                      | Time | Space |
|--------------------------------|------|-------|
| build counts                   | O(n) | O(k) distinct keys; O(1) for a fixed alphabet |
| look up one count              | O(1) | |
| compare two count tables       | O(k) | |

## In each language
- **Java:**
  ```java
  int[] freq = new int[26];
  for (char c : s.toCharArray()) freq[c - 'a']++;
  Map<String, Integer> m = new HashMap<>();
  for (String w : words) m.merge(w, 1, Integer::sum);
  ```
- **Python:** `collections.Counter`.
  ```python
  from collections import Counter
  c = Counter("banana")            # Counter({'a': 3, 'n': 2, 'b': 1})
  c.most_common(2)                 # [('a', 3), ('n', 2)]
  is_anagram = Counter(s) == Counter(t)
  ```
  Gotchas: reading a missing key returns 0 and does *not* insert it. `c1 - c2` drops zero and negative counts, while `c1.subtract(c2)` keeps them.
- **Go:** `map[K]int` (missing keys read as 0, so `m[k]++` just works) or a fixed array.
  ```go
  counts := make(map[string]int)
  for _, w := range words { counts[w]++ }
  var fs, ft [26]int
  same := fs == ft // arrays are comparable with ==; slices and maps are not
  ```
  Gotchas: compare maps with `maps.Equal` (Go 1.21+), not `==`.
- **Java habits to drop:** `if (!m.containsKey(k)) m.put(k, 0); m.put(k, m.get(k)+1)` becomes `counts[k] += 1` with a `Counter` in Python, and `m[k]++` in Go.

### Code template: anagram check with one count table
```python
def is_anagram(s: str, t: str) -> bool:
    if len(s) != len(t):
        return False
    count = [0] * 26                       # assumes lowercase a–z
    for a, b in zip(s, t):
        count[ord(a) - ord("a")] += 1
        count[ord(b) - ord("a")] -= 1
    return all(x == 0 for x in count)
```
```go
func isAnagram(s, t string) bool {
	if len(s) != len(t) {
		return false
	}
	var count [26]int // assumes lowercase a–z
	for i := range len(s) { // range over int: Go 1.22+
		count[s[i]-'a']++
		count[t[i]-'a']--
	}
	return count == [26]int{}
}
```

## When to use it / pitfalls
**Signals:** "anagram", "permutation of", "most / least frequent", "appears more than n/2 times", "first unique character", "can construct X from Y", "same multiset".

**Pitfalls:**
- Assuming lowercase a–z when the input has uppercase, digits or Unicode.
- Sorting when counting is linear.
- In Java, comparing `Integer` counts with `==`.

## Related
[[Hash Map]] · [[Hash Set]] · [[Sliding Window]] · [[Top K with Heap]] · [[Prefix Sum]] · [[String]] · [[Sorting]]

## My notes

