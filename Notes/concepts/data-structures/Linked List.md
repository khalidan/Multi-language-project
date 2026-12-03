---
created: 2026-12-01
---
# Linked List

## In one sentence
A chain of nodes where each node holds a value and a pointer to the next node (and, in a doubly linked list, the previous one).

## How it works
- **The list is just a head pointer.** `1 → 2 → 3 → null`; to reach the k-th node you walk k steps, because there's no index arithmetic.
- **O(1) splice once you're there.** To insert `9` after node `1`: `nine.next = one.next; one.next = nine` → `1 → 9 → 2 → 3`. Order matters: overwrite `one.next` first and you lose the rest of the list.
- **Delete** node `2` given its predecessor: `one.next = one.next.next`. In a singly list you need the *predecessor*, so finding it may cost O(n).
- **Dummy (sentinel) head.** Create `dummy → head` so deleting or inserting at the front needs no special case; return `dummy.next` at the end.
- **Reversal walk-through** for `1 → 2 → 3`: keep `prev = null, cur = 1`. Each step: save `nxt = cur.next`, point `cur.next = prev`, advance `prev = cur, cur = nxt`. After 3 steps: `3 → 2 → 1`, and `prev` is the new head.

## Complexity
| Operation                         | Time | Space |
|-----------------------------------|------|-------|
| access k-th / search              | O(n) | O(1)  |
| insert / delete at head           | O(1) | O(1)  |
| insert / delete after known node  | O(1) | O(1)  |
| append at tail (with tail ptr)    | O(1) | O(1)  |
| reverse in place                  | O(n) | O(1)  |

## In each language
- **Java:** `LinkedList<E>` is doubly linked and also a `Deque`, but `ArrayList`/`ArrayDeque` are usually faster. In problems you'll use a node class:
  ```java
  class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
  ListNode dummy = new ListNode(0);
  dummy.next = head;
  ```
- **Python:** no built-in linked list (`collections.deque` covers queue/deque needs).
  ```python
  class ListNode:
      def __init__(self, val=0, next=None):
          self.val, self.next = val, next
  dummy = ListNode(0, head)
  ```
  Gotchas: compare nodes with `is` (identity), not `==`. The `next` parameter shadows the built-in `next()` inside `__init__`; that's harmless, and LeetCode does it.
- **Go:** `container/list` exists (doubly linked, values are `any`, so you need type assertions), but problems use a struct:
  ```go
  type ListNode struct { Val int; Next *ListNode }
  dummy := &ListNode{Next: head}
  for n := head; n != nil; n = n.Next { fmt.Println(n.Val) }
  ```
  Gotchas: dereferencing a nil pointer panics, so check `n != nil` (and `n.Next != nil`) before `n.Next.Val`.

## When to use it / pitfalls
**Signals:** input is a `ListNode`; "in place, O(1) extra space"; reverse / merge / reorder; middle node; cycle; k-th from end.

**Pitfalls:**
- Losing the rest of the list by overwriting `next` before saving it.
- Forgetting the empty-list and single-node cases.
- Leaving an old `next` pointer in place after rearranging, which creates an accidental cycle.
- Reaching for a linked list in real code when a dynamic array would do; arrays win on cache locality.

## Related
[[Fast and Slow Pointers]] · [[Two Pointers]] · [[Stack]] · [[Queue and Deque]] · [[Recursion]] · [[Array]]

## My notes

