---
created: 2026-12-01
---
# Binary Search Tree

## In one sentence
A binary tree where every node's left subtree holds only smaller keys and its right subtree only larger keys, so each comparison discards one side.

## How it works
- **Search walk-through:** find 6 in
  ```
          8
         / \
        3   10
       / \    \
      1   6    14
  ```
  6 < 8 → go left to 3; 6 > 3 → go right to 6 → found. Each step discards a whole subtree.
- **Insert:** search for the key; when you fall off at `null`, attach the new node there. Inserting 7: 8 → 3 → 6 → right of 6.
- **In-order traversal gives sorted order:** 1, 3, 6, 8, 10, 14.
- **Delete:** a leaf is simply removed. A node with one child is replaced by that child. A node with two children takes the value of its in-order successor (the minimum of its right subtree), and then that successor is deleted.
- **Shape depends on insertion order.** Inserting 1, 2, 3, 4 in order builds a right-leaning chain, so operations become O(n). Self-balancing trees (red-black, AVL) rotate to keep height O(log n); Java's `TreeMap` is a red-black tree.

## Complexity
| Operation               | Balanced  | Unbalanced worst |
|-------------------------|-----------|------------------|
| search / insert / delete| O(log n)  | O(n)             |
| min / max, floor / ceiling | O(log n) | O(n)          |
| in-order traversal      | O(n)      | O(n)             |
| space                   | O(n)      | O(n)             |

## In each language
- **Java:** `TreeMap<K,V>` / `TreeSet<E>` (red-black, sorted).
  ```java
  TreeSet<Integer> ts = new TreeSet<>(List.of(1, 3, 6, 8));
  Integer f = ts.floor(5);     // 3: largest ≤ 5
  Integer c = ts.ceiling(5);   // 6: smallest ≥ 5
  ```
  Gotchas: `floor` / `ceiling` return `null` when nothing qualifies, and unboxing that into an `int` throws an NPE.
- **Python:** no balanced BST in the standard library. Use `bisect` on a sorted list (O(log n) search, O(n) insert) or the third-party `sortedcontainers.SortedList`.
  ```python
  import bisect
  xs = [1, 3, 6, 8]
  bisect.insort(xs, 5)                 # keeps xs sorted; O(n) shift
  i = bisect.bisect_right(xs, 5) - 1   # index of floor(5), or -1 if none
  ```
- **Go:** no sorted tree in the standard library. Use a sorted slice or write your own.
  ```go
  xs := []int{1, 3, 6, 8}
  i, found := slices.BinarySearch(xs, 5) // i = 2 (insertion point), found = false
  xs = slices.Insert(xs, i, 5)           // O(n) shift
  ```

## When to use it / pitfalls
**Signals:** "BST" in the input, "k-th smallest", "sorted order", "floor / ceiling / closest value", range queries, an ordered map with frequent inserts.

**Pitfalls:**
- **Validating a BST by comparing only parent and child is wrong.** Example: root 5, left child 3, and 3's right child 6. Locally 6 > 3 is fine, but 6 sits in 5's left subtree. Pass `(low, high)` bounds down the recursion instead.
- Using `Integer.MIN_VALUE`/`MAX_VALUE` as bounds breaks when node values equal them. Use `null`/`None` or `long`.
- Not deciding how duplicates are handled.

## Related
[[Tree]] · [[Tree Traversals]] · [[Binary Search]] · [[Heap]] · [[Recursion]] · [[Sorting]]

## My notes

