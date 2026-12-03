---
created: 2026-12-01
---
# Hash Set

## In one sentence
An unordered collection of unique elements with average O(1) add, remove and membership test, built like a [[Hash Map]] that stores keys only.

## How it works
- **Same mechanics as a hash map:** hash → bucket → equality check, with no value attached.
- **Duplicates are ignored.** Dedupe `[3, 1, 3, 2]`: add 3 (new), 1 (new), 3 (already present, ignored), 2 (new) → `{1, 2, 3}` (order not guaranteed).
- **Detect duplicates in one call.** Java's `add` returns `false` if the element was already present, so `if (!seen.add(x)) return true;`.
- **Set algebra:** `{1,2,3} ∩ {2,3,4} = {2,3}`, `{1,2,3} ∪ {2,3,4} = {1,2,3,4}`, `{1,2,3} − {2,3,4} = {1}`.
- **Membership is the point.** `x in some_list` scans every element (O(n)), while `x in some_set` is O(1) average. Example: checking 10⁵ queries against 10⁵ items takes ~10¹⁰ steps with a list and ~10⁵ with a set.
- Elements must be hashable and must not change while in the set.

## Complexity
| Operation                 | Average        | Worst |
|---------------------------|----------------|-------|
| add / remove / contains   | O(1)           | O(n)  |
| union                     | O(n + m)       |       |
| intersection (Python)     | O(min(n, m))   |       |
| iterate                   | O(n)           |       |
| space                     | O(n)           |       |

## In each language
- **Java:** `HashSet<E>`; `LinkedHashSet` (insertion order), `TreeSet` (sorted).
  ```java
  Set<Integer> seen = new HashSet<>();
  if (!seen.add(x)) { /* x was a duplicate */ }
  boolean has = seen.contains(y);
  a.retainAll(b);              // a becomes a ∩ b (mutates a!)
  ```
- **Python:** `set`, plus `frozenset` (immutable, hashable, so it can go inside another set).
  ```python
  seen: set[int] = set()       # {} is an empty DICT, not a set
  seen.add(x)
  if y in seen: ...
  common, only_a = a & b, a - b
  ```
  Gotchas: elements must be hashable, so store a `tuple` instead of a `list`. Sets are unordered; don't index them.
- **Go:** there is no set type; use `map[T]struct{}` (values take zero bytes) or `map[T]bool` (more readable).
  ```go
  seen := make(map[int]struct{})
  seen[x] = struct{}{}
  if _, ok := seen[y]; ok { /* present */ }
  delete(seen, x)
  ```
  Gotchas: writes to a nil map panic, the same as any map. There's no built-in union or intersection, so loop over the smaller set.
- **Java habits to drop:** in Python, use the operators `&`, `|`, `-` instead of `retainAll` / `addAll` / `removeAll` style loops.

## When to use it / pitfalls
**Signals:** "contains duplicate", "unique", "visited / seen", "intersection of two arrays", "longest consecutive sequence", fast membership checks.

**Pitfalls:**
- Using a list for membership tests.
- Needing counts (use a [[Hash Map]] / `Counter`) or order (use a sorted structure).
- In BFS/DFS, forgetting to add the start node to `visited`.

## Related
[[Hash Map]] · [[Frequency Counting]] · [[BFS]] · [[DFS]] · [[Graph]] · [[Array]]

## My notes

