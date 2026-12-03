---
created: 2026-12-01
---
# Monotonic Stack

## In one sentence
A stack kept in increasing or decreasing order; each new element pops everything that breaks the order, and those popped elements have just found their "next greater/smaller" answer.

## How it works
- **Next greater element** of `[2,1,5,3,4]`, keeping a stack of indices whose values decrease:
  - i0 (2): push → `[2]`
  - i1 (1): 1 < 2, push → `[2,1]`
  - i2 (5): pop 1 (its answer is 5), pop 2 (answer 5), push → `[5]`
  - i3 (3): push → `[5,3]`
  - i4 (4): pop 3 (answer 4); 5 > 4 stops → push → `[5,4]`
  - end: 5 and 4 have no answer → result `[5,5,-1,4,-1]`
- **Store indices, not values.** You can look up the value, and you also get distances, e.g. "days until a warmer temperature" = `i − popped_index`.
- **Which order?** A decreasing stack finds the *next greater* element; an increasing stack finds the *next smaller*. After popping, the element left on top is the *previous* greater (or smaller) for the current index.
- **Why O(n):** every index is pushed once and popped at most once.
- **Circular arrays:** loop `i` from 0 to 2n−1 and use `i % n`.
- **Deque variant:** for a sliding-window max, also pop expired indices from the *front*.

## Complexity
| Operation             | Time | Space |
|-----------------------|------|-------|
| full pass             | O(n) | O(n)  |
| per element (amortized) | O(1) |     |

## In each language
- **Java:**
  ```java
  int[] res = new int[n]; Arrays.fill(res, -1);
  Deque<Integer> st = new ArrayDeque<>();
  for (int i = 0; i < n; i++) {
      while (!st.isEmpty() && a[st.peek()] < a[i]) res[st.pop()] = a[i];
      st.push(i);
  }
  ```
- **Python:** a `list` as the stack; `stack[-1]` is the top. Gotchas: `while stack and …` guards against `IndexError`.
- **Go:** a slice as the stack; `st[len(st)-1]` is the top, and pop with `st = st[:len(st)-1]`. Gotchas: check `len(st) > 0` first.

### Code template: next greater element
```python
def next_greater(a: list[int]) -> list[int]:
    res = [-1] * len(a)
    stack: list[int] = []                 # indices; their values are decreasing
    for i, x in enumerate(a):
        while stack and a[stack[-1]] < x:
            res[stack.pop()] = x          # x is the answer for the popped index
        stack.append(i)
    return res
```
```go
func nextGreater(a []int) []int {
	res := make([]int, len(a))
	for i := range res {
		res[i] = -1
	}
	var stack []int // indices; their values are decreasing
	for i, x := range a {
		for len(stack) > 0 && a[stack[len(stack)-1]] < x {
			res[stack[len(stack)-1]] = x
			stack = stack[:len(stack)-1]
		}
		stack = append(stack, i)
	}
	return res
}
```

## When to use it / pitfalls
**Signals:** "next greater / smaller", "previous greater / smaller", "days until", "stock span", "largest rectangle in histogram", "trapping rain water", "remove k digits to make the smallest number".

**Pitfalls:**
- `<` vs `<=` changes how duplicates behave (strictly greater vs greater-or-equal). Decide deliberately.
- Pushing values when you need indices.
- Forgetting the elements left on the stack at the end; they have no answer.

## Related
[[Stack]] · [[Queue and Deque]] · [[Sliding Window]] · [[Array]]

## My notes

