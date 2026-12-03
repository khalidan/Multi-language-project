---
created: 2026-12-01
---
# Recursion

## In one sentence
A function solves a problem by calling itself on smaller inputs until it reaches a base case it can answer directly.

## How it works
- **Two parts:** a base case (stop) and a recursive case (shrink the input and combine the results).
- **The call stack, step by step:** `fact(3)` → `3 * fact(2)` → `2 * fact(1)` → base case returns 1 → `2 * 1 = 2` → `3 * 2 = 6`. Each pending call holds a stack frame, so space = max depth.
- **Design it with a "leap of faith":** (1) state in words what `f(x)` returns; (2) *assume* it works for smaller inputs; (3) combine; (4) add base cases. Don't trace every level in your head.
- **Repeated work.** `fib(5)` calls `fib(4)` and `fib(3)`, and `fib(4)` calls `fib(3)` again, so the call count grows ~2ⁿ. Caching results (see [[Memoization and DP]]) cuts it to n calls.
- **Cost:** time ≈ number of calls × work per call; space ≈ max depth (+ anything you copy along the way).
- **Backtracking** is recursion that makes a choice, recurses, then undoes the choice (see [[DFS]]).
- **No tail-call optimisation** in Java, Python or Go, so a depth of ~10⁵ calls usually means you should rewrite it as a loop or an explicit [[Stack]].

## Complexity
| Shape                          | Time       | Space (depth) |
|--------------------------------|------------|---------------|
| linear: f(n) → f(n−1)          | O(n)       | O(n)          |
| halving: f(n) → f(n/2)         | O(log n)   | O(log n)      |
| two branches, no memo (fib)    | O(2ⁿ)      | O(n)          |
| divide & conquer (merge sort)  | O(n log n) | O(n)          |

## In each language
- **Java:**
  ```java
  int sum(int[] a, int i) {
      if (i == a.length) return 0;      // base case
      return a[i] + sum(a, i + 1);      // shrink + combine
  }
  ```
  Gotchas: `StackOverflowError`; the depth limit depends on thread stack size (`-Xss`).
- **Python:**
  ```python
  def total(a: list[int], i: int = 0) -> int:
      return 0 if i == len(a) else a[i] + total(a, i + 1)
  # def walk(node, path=[]):  ← BUG: one list shared by every call; use path=None
  ```
  Gotchas: the default limit is 1000 frames (`RecursionError`). `sys.setrecursionlimit` raises it, but very deep recursion can still crash the interpreter.
- **Go:**
  ```go
  var total func(i int) int // declare first so the closure can call itself
  total = func(i int) int {
      if i == len(a) { return 0 }
      return a[i] + total(i+1)
  }
  ```
  Gotchas: goroutine stacks grow on demand (default max 1 GB on 64-bit), so depth is rarely the problem, but a loop is still faster.

### Code template: backtracking (choose → explore → un-choose)
```python
def subsets(nums: list[int]) -> list[list[int]]:
    res: list[list[int]] = []
    path: list[int] = []

    def backtrack(i: int) -> None:
        if i == len(nums):              # base case: one decision per element
            res.append(path.copy())     # copy! path keeps changing
            return
        path.append(nums[i])            # choose: take nums[i]
        backtrack(i + 1)
        path.pop()                      # un-choose
        backtrack(i + 1)                # skip nums[i]

    backtrack(0)
    return res
```
```go
func subsets(nums []int) [][]int {
	var res [][]int
	var path []int
	var backtrack func(i int)
	backtrack = func(i int) {
		if i == len(nums) {
			res = append(res, slices.Clone(path)) // copy! path shares memory
			return
		}
		path = append(path, nums[i])
		backtrack(i + 1)
		path = path[:len(path)-1]
		backtrack(i + 1)
	}
	backtrack(0)
	return res
}
```

## When to use it / pitfalls
**Signals:** self-similar structure (trees, nested lists), "all combinations / permutations / subsets", divide and conquer, a natural recurrence like `f(n) = f(n-1) + …`.

**Pitfalls:**
- A missing or unreachable base case.
- The input doesn't actually shrink.
- Exponential blow-up from repeated subproblems (memoize).
- Storing references to mutable state instead of copies.

## Related
[[DFS]] · [[Memoization and DP]] · [[Tree Traversals]] · [[Stack]] · [[Tree]] · [[Sorting]]

## My notes

