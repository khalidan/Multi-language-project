---
created: 2026-12-01
---
# Fast and Slow Pointers

## In one sentence
Two pointers move through a linked list (or any "next" function) at different speeds, usually 1 and 2 steps, to find cycles and midpoints in O(1) extra space.

## How it works
- **Cycle detection (Floyd).** If there's a cycle, fast eventually laps slow and they meet. If fast reaches `null`, there's no cycle.
  Example `1→2→3→4→5→(back to 3)`: step 1 slow=2, fast=3; step 2 slow=3, fast=5; step 3 slow=4, fast=4 → they meet.
- **Finding the cycle's start:** after they meet, reset one pointer to `head` and move both one step at a time. They meet at the entry.
  Same example: from 1 and from 4 → (2, 5) → (3, 3) → the entry is 3.
- **Middle of a list:** when fast hits the end, slow is in the middle. With `while fast and fast.next`, an even-length list gives the *second* middle: `1→2→3→4` → slow ends at 3.
- **Implicit sequences work too:** "happy number" (x → sum of squares of its digits) either reaches 1 or loops. "Find the duplicate" in an array of `1..n` treats `a[i]` as a next pointer, so the duplicate is the cycle entry.
- **Why bother:** the alternative is a [[Hash Set]] of visited nodes, which costs O(n) space.

## Complexity
| Task               | Time | Space |
|--------------------|------|-------|
| detect cycle       | O(n) | O(1)  |
| find cycle start   | O(n) | O(1)  |
| find middle        | O(n) | O(1)  |

## In each language
- **Java:**
  ```java
  ListNode slow = head, fast = head;
  while (fast != null && fast.next != null) {
      slow = slow.next; fast = fast.next.next;
      if (slow == fast) return true;   // reference equality is exactly right here
  }
  ```
- **Python:** compare nodes with `is` (identity). `==` could call a custom `__eq__`. `while fast and fast.next:` covers both `None` checks.
- **Go:** pointer `==` compares addresses, which is exactly right. Check `fast != nil && fast.Next != nil` before `fast.Next.Next`, or you'll get a nil-pointer panic.

### Code template: cycle start and middle
```python
def cycle_start(head: ListNode | None) -> ListNode | None:
    slow = fast = head
    while fast and fast.next:
        slow, fast = slow.next, fast.next.next
        if slow is fast:                     # met inside the cycle
            slow = head
            while slow is not fast:
                slow, fast = slow.next, fast.next
            return slow
    return None

def middle(head: ListNode | None) -> ListNode | None:
    slow = fast = head
    while fast and fast.next:
        slow, fast = slow.next, fast.next.next
    return slow                              # second middle if even length
```
```go
func cycleStart(head *ListNode) *ListNode {
	slow, fast := head, head
	for fast != nil && fast.Next != nil {
		slow, fast = slow.Next, fast.Next.Next
		if slow == fast {
			slow = head
			for slow != fast {
				slow, fast = slow.Next, fast.Next
			}
			return slow
		}
	}
	return nil
}
```

## When to use it / pitfalls
**Signals:** "linked list cycle", "middle of the list", "palindrome linked list" (find the middle, reverse the second half), "O(1) extra space", a process that repeats a function and may loop.

**Pitfalls:**
- Accessing `fast.next.next` without checking `fast.next`.
- Comparing node *values* instead of node identity.
- Getting the first middle when you needed the second (or vice versa).
- Starting `fast = head.next` shifts both the meeting point and the middle.

## Related
[[Linked List]] · [[Two Pointers]] · [[Hash Set]] · [[Array]]

## My notes

