---
created: 2026-12-01
---
# Stack

## In one sentence
A last-in, first-out (LIFO) collection: you push onto the top and pop from the top.

## How it works
- **LIFO.** Push 1, 2, 3 → pop returns 3, then 2, then 1.
- **Backed by a dynamic array:** push = append at the end, pop = remove the last element. Both are O(1) amortized, with no shifting.
- **"Most recent unmatched thing."** Example, valid brackets `"([])"`:
  `(` push → `[(]`; `[` push → `[(, []`; `]` matches top `[` → pop → `[(]`; `)` matches top `(` → pop → empty ⇒ valid. For `"(]"`, the top `(` doesn't match `]` ⇒ invalid.
- **Recursion is a stack.** Every call pushes a frame. Any recursive DFS can be rewritten with an explicit stack to avoid recursion limits.
- **Evaluate postfix:** `3 4 + 2 *` → push 3, push 4, `+` pops 4 and 3 → push 7, push 2, `*` → 14.

## Complexity
| Operation   | Time           | Space |
|-------------|----------------|-------|
| push        | O(1) amortized | O(1)  |
| pop / peek  | O(1)           | O(1)  |
| search      | O(n)           | O(1)  |
| total       |                | O(n)  |

## In each language
- **Java:** `Deque<E>` via `ArrayDeque`.
  ```java
  Deque<Integer> st = new ArrayDeque<>();
  st.push(1);
  int top = st.peek();
  st.pop();
  ```
  Gotchas: avoid legacy `Stack` (it extends synchronized `Vector`). `pop()` on an empty deque throws `NoSuchElementException`. `peek()` returns `null`, which throws a `NullPointerException` when unboxed into an `int`. `ArrayDeque` rejects `null` elements.
- **Python:** a plain `list`.
  ```python
  st: list[int] = []
  st.append(1)
  top = st[-1]
  st.pop()
  ```
  Gotchas: `st[-1]` / `pop()` on an empty list raise `IndexError`, so guard with `if st:`. Don't use `queue.LifoQueue` for algorithms; it's a thread-safe class with locking overhead.
- **Go:** a slice; there is no stack type.
  ```go
  st := []int{}
  st = append(st, 1)
  top := st[len(st)-1]
  st = st[:len(st)-1] // pop
  ```
  Gotchas: indexing an empty slice panics, so check `len(st) > 0` first.
- **Java habits to drop:** Python and Go don't need a wrapper class; the list or slice *is* the stack. In Python, `if st:` is the idiomatic emptiness check (not `len(st) == 0`).

## When to use it / pitfalls
**Signals:** "valid parentheses", nested structures, "evaluate expression", "undo", "simplify path", "next greater element" (see [[Monotonic Stack]]), iterative DFS.

**Pitfalls:**
- Popping an empty stack.
- Forgetting the final emptiness check: leftover open brackets mean the input is invalid.
- Pushing values when you'll later need positions; push indices instead.

## Related
[[Queue and Deque]] · [[Monotonic Stack]] · [[DFS]] · [[Recursion]] · [[Linked List]] · [[Array]]

## My notes

