---
created: 2026-12-01
---
# Array

## In one sentence
A contiguous block of memory holding elements of one type, accessed by integer index in constant time.

## How it works
- **Index → address.** Elements sit side by side, so `a[i]` lives at `base + i × elementSize`. That's why `a[7]` is as fast as `a[0]`: one multiplication, no walking.
- **Fixed vs dynamic.** Java `int[]` and Go `[5]int` can't grow. Dynamic arrays (Java `ArrayList`, Python `list`, Go slices) keep spare capacity. Example: capacity 4 holding `[1,2,3,4]`; appending `5` allocates a bigger block, copies the 4 elements, then writes `5`. Most appends land in spare capacity, so append is amortized O(1). The growth factor varies by language.
- **Middle edits shift.** Removing index 1 from `[a,b,c,d]` moves `c` and `d` one slot left → O(n). Inserting at the front shifts *everything*.
- **Cache-friendly.** Scanning contiguous memory is much faster in practice than following pointers (see [[Linked List]]).
- **Arrays as counters.** If values fall in a small range, e.g. lowercase letters, `count[c - 'a']++` replaces a hash map.

## Complexity
| Operation                       | Time           | Space |
|---------------------------------|----------------|-------|
| access / update by index        | O(1)           | O(1)  |
| search (unsorted)               | O(n)           | O(1)  |
| append / remove at end          | O(1) amortized | O(1)  |
| insert / remove at index i      | O(n)           | O(1)  |
| copy / slice of length k        | O(k)           | O(k)  |

## In each language
- **Java:** `int[]` (fixed, zero-initialised primitives); `ArrayList<Integer>` (dynamic, boxed).
  ```java
  int[] a = new int[5];                                   // [0,0,0,0,0]
  List<Integer> xs = new ArrayList<>(List.of(3, 1, 2));
  xs.add(4);
  int last = xs.get(xs.size() - 1);
  ```
  Gotchas: `Arrays.asList(...)` is fixed-size (`add` throws); `List.of(...)` is immutable. On a `List<Integer>`, `remove(1)` removes *index* 1, not the value 1. Arrays need `Arrays.equals` / `Arrays.toString`.
- **Python:** `list` (dynamic array of references).
  ```python
  xs = [3, 1, 2]
  xs.append(4)
  last = xs[-1]      # negative index counts from the end
  sub = xs[1:3]      # slicing makes a new list (a copy)
  ```
  Gotchas: `pop(0)` / `insert(0, x)` are O(n), so use `collections.deque` for queues. `b = a` aliases the same list; copy with `a.copy()`.
- **Go:** arrays `[5]int` are values (assignment copies them). Slices `[]int` are the everyday type: a header of (pointer, len, cap) over a backing array.
  ```go
  xs := []int{3, 1, 2}
  xs = append(xs, 4) // always reassign: append may return a new backing array
  last := xs[len(xs)-1]
  sub := xs[1:3] // shares memory with xs, no copy
  ```
  Gotchas: writing `sub[0] = 9` changes `xs[1]`, and `append(sub, x)` can overwrite `xs[3]` when capacity allows. Use `slices.Clone` for an independent copy. No negative indices; out-of-range indexing panics.
- **Java habits to drop:** in Python, write `for x in xs` / `for i, x in enumerate(xs)` instead of `for i in range(len(xs))`. In Go, write `for i, x := range xs`.

## When to use it / pitfalls
**Signals:** "given an array", "in place", "contiguous subarray", index-based answers, values in a small known range.

**Pitfalls:**
- Off-by-one at the boundaries. Test the empty and single-element cases.
- Modifying a list while iterating over it: Python silently skips elements, and Java's for-each throws `ConcurrentModificationException`.
- Repeated insert/remove at the front costs O(n) each, so O(n²) overall.

## Related
[[String]] · [[Hash Map]] · [[Two Pointers]] · [[Sliding Window]] · [[Prefix Sum]] · [[Binary Search]] · [[Sorting]] · [[Grid]]

## My notes

