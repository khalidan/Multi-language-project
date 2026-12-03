---
created: 2026-12-01
---
# Hash Map

## In one sentence
A collection of key → value pairs that uses a hash of the key to find its slot, so lookup, insert and delete take constant time on average.

## How it works
- **Hash → bucket.** The key's hash code, reduced modulo the number of buckets, picks a slot. Example: with 16 buckets, suppose `"cat"` hashes to 98262 → bucket `98262 % 16 = 6`. `get("cat")` repeats the same calculation and jumps straight to bucket 6 without scanning. (Real implementations mix the hash bits first, but the idea is the same.)
- **Collisions.** Two keys can land in the same bucket, e.g. `"cat"` and `"dog"` both → 6. Java keeps a small chain in the bucket and compares keys with `equals()`. CPython instead probes other slots until it finds the key or an empty slot. Lookups stay fast as long as buckets are mostly sparse.
- **Hash and equality both matter.** The hash narrows the search, then equality confirms the match. Example: a Java class that overrides `equals` but not `hashCode` puts two "equal" objects in different buckets, so `map.get(copy)` returns `null`.
- **Resizing.** Java's `HashMap` starts with 16 buckets and a load factor of 0.75. Once it holds more than 12 entries, it doubles to 32 buckets and rehashes everything. That one insert costs O(n), but doubling makes it rare, so inserts average O(1).
- **Don't mutate keys.** Example: `List<Integer> k = new ArrayList<>(List.of(1)); map.put(k, "x"); k.add(2);` Now `k`'s hash has changed, but the entry still sits in the old bucket, so `map.get(k)` won't find it. Python prevents this by refusing mutable types like `list` as keys.

## Complexity
| Operation            | Average | Worst |
|----------------------|---------|-------|
| get / put / delete   | O(1)    | O(n)  |
| contains key         | O(1)    | O(n)  |
| iterate all entries  | O(n)    | O(n)  |
| space                | O(n)    |       |

Worst case happens when many keys collide. Since Java 8, `HashMap` turns crowded buckets into trees, which improves that worst case.

## In each language
- **Java:** `HashMap<K,V>`; `LinkedHashMap` keeps insertion order, `TreeMap` keeps keys sorted.
  ```java
  Map<String, Integer> counts = new HashMap<>();
  counts.merge(word, 1, Integer::sum);
  int n = counts.getOrDefault("x", 0);
  for (var e : counts.entrySet()) { /* e.getKey(), e.getValue() */ }
  ```
  Gotchas: iteration order isn't guaranteed. Comparing `Integer` values with `==` only works for small cached values, so use `.equals`. A key object changed after insertion can't be found again.
- **Python:** `dict` (keeps insertion order since 3.7). Also `collections.defaultdict` and `collections.Counter`.
  ```python
  counts: dict[str, int] = {}
  counts[word] = counts.get(word, 0) + 1
  if "x" in counts: ...
  for k, v in counts.items(): ...
  ```
  Gotchas: `d[k]` on a missing key raises `KeyError`. Keys must be hashable, so a `list` can't be a key but a `tuple` can. Adding or removing keys while iterating raises `RuntimeError`. A dict used as a default argument (`def f(memo={})`) is created once and shared by every call.
- **Go:** built-in `map[K]V`.
  ```go
  counts := make(map[string]int)
  counts[word]++ // a missing key reads as the zero value, so this is safe
  if v, ok := counts["x"]; ok { _ = v }
  delete(counts, "x")
  ```
  Gotchas: `var m map[string]int` gives a nil map, where reads work but **writes panic**. Iteration order is deliberately random. Writing from several goroutines at once is a fatal runtime error, so guard with `sync.Mutex` or use `sync.Map`. Keys must be comparable (no slices, maps or funcs). `m[k].Field = 1` doesn't compile when the value is a struct; store a pointer or copy, modify and reassign. Go has no set type, so use `map[T]struct{}`.
- **Java habits to drop:** in Python, write `k in d`, not `k in d.keys()`, and don't check for a key before incrementing; use `get` or `defaultdict`. In Go, `m[k]++` already works on a missing key, so there's no need for a `containsKey`-style check first.

## When to use it / pitfalls
**Signals:** "count occurrences", "seen before / duplicate", "find a pair that sums to…", "group by", "first unique", or any time you'd like to turn an O(n²) nested-loop search into O(n) by spending memory.

**Pitfalls:**
- In Two Sum, look up the complement *before* inserting the current element, or you may pair an element with itself.
- If keys are a small fixed range (e.g. `a`–`z`), an `int[26]` array is simpler and faster.
- For grouping anagrams, use an immutable key such as a sorted string or a tuple of counts, not a mutable list.
- Don't rely on iteration order unless the type guarantees it.

## Related
[[Hash Set]] · [[Frequency Counting]] · [[Prefix Sum]] · [[Memoization and DP]] · [[Array]] · [[Two Pointers]] · [[Top K with Heap]]

## My notes

