---
created: 2026-12-01
---
# Queue and Deque

## In one sentence
A queue is first-in, first-out (FIFO); a deque ("deck", double-ended queue) lets you add and remove at both ends in O(1).

## How it works
- **FIFO.** Enqueue A, B, C → dequeue returns A, then B, then C. This arrival order is exactly what [[BFS]] needs.
- **Why not a plain array/list?** Removing from the front of an array shifts every element, so it's O(n). A queue avoids that.
- **Circular buffer** (Java `ArrayDeque`): an array plus `head` and `tail` indices that wrap around with modulo. Example with capacity 4: after enqueue A, B, C and one dequeue, `head = 1, tail = 3`. The next enqueue writes at index 3, and the one after that wraps to index 0. The buffer only grows when it's completely full.
- **Linked blocks** (CPython `deque`): a doubly linked list of fixed-size blocks, giving O(1) at both ends.
- **Deque = stack + queue.** Push and pop at either end. This enables the monotonic deque used for sliding-window maximum.
- A **priority queue** is *not* FIFO; it pops by priority (see [[Heap]]).

## Complexity
| Operation                 | Time                         | Space |
|---------------------------|------------------------------|-------|
| add / remove at either end| O(1) (amortized if array-backed) | O(1) |
| peek front / back         | O(1)                         | O(1)  |
| access middle element     | O(n) Python `deque`; no index access in `ArrayDeque` | |
| total                     |                              | O(n)  |

## In each language
- **Java:** `ArrayDeque` through the `Deque` / `Queue` interfaces.
  ```java
  Deque<Integer> q = new ArrayDeque<>();
  q.offer(1);              // add to back
  int x = q.poll();        // remove from front (null if empty)
  q.offerFirst(0); q.pollLast();
  ```
  Gotchas: `push`/`pop` work on the **front**, so mixing `push` with `offer` gives confusing order. `poll` returns `null` on empty, while `remove` throws. `null` elements aren't allowed. `new LinkedList<>()` works but is slower.
- **Python:** `collections.deque`.
  ```python
  from collections import deque
  q = deque([1, 2])
  q.append(3)
  x = q.popleft()
  q.appendleft(0)
  ```
  Gotchas: `list.pop(0)` is O(n), the classic slow BFS. `deque(maxlen=k)` silently drops items from the opposite end when full. `queue.Queue` is for threads, not algorithms.
- **Go:** a slice as a queue; `container/list` if you need a true deque.
  ```go
  q := []int{start}
  for len(q) > 0 {
      x := q[0]
      q = q[1:] // dequeue
      _ = x
  }
  ```
  Gotchas: `q = q[1:]` doesn't free the front of the backing array until a later `append` reallocates. That's fine for algorithm problems, but watch out in long-lived services.

## When to use it / pitfalls
**Signals:** BFS, "level order", "process in arrival order", "nearest/minimum steps", sliding window maximum (deque), task scheduling.

**Pitfalls:**
- O(n) dequeues from a list or array front.
- Polling an empty queue, which gives `null` in Java and an `IndexError` or panic elsewhere.
- Confusing which end a Java `Deque` method touches.

## Related
[[Stack]] · [[BFS]] · [[Sliding Window]] · [[Monotonic Stack]] · [[Heap]] · [[Linked List]]

## My notes

