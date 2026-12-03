---
created: 2026-12-01
---
# Memoization and DP

## In one sentence
Dynamic programming solves a problem by combining answers to smaller overlapping subproblems, computing each one only once: either top-down with a cache (memoization) or bottom-up with a table (tabulation).

## How it works
- **When it applies:** *overlapping subproblems* (the same smaller question is asked repeatedly) and *optimal substructure* (the best answer is built from the best answers to smaller ones).
- **The recipe:** (1) the state: what `dp[i]` means, in words; (2) the transition (recurrence); (3) base cases; (4) where the final answer lives; (5) an evaluation order in which dependencies are computed first.
- **Example, climbing stairs (1 or 2 steps):** `ways(n) = ways(n−1) + ways(n−2)`, `ways(0) = ways(1) = 1` → 1, 1, 2, 3, 5, 8. Plain recursion makes ~2ⁿ calls; with memoization it's n.
- **Example, fewest coins,** `coins = [1,3,4]`, amount 6: `dp[x] = 1 + min(dp[x − c])` →
  `dp = [0,1,2,1,1,2,2]`, so 6 = 3 + 3 (2 coins). Greedy (take the biggest coin first) picks 4 + 1 + 1 = 3 coins, which is why DP is needed here.
- **Top-down vs bottom-up:** top-down is the recursion plus a cache, easy to derive and it only computes the states you need. Bottom-up fills a table in order, with no recursion limit, and makes space-saving easy (often you keep only the last row or the last two values).
- **Cost = number of states × work per state.**

## Complexity
| Shape                           | Time    | Space (table → optimized) |
|---------------------------------|---------|---------------------------|
| 1D, O(1) transition (stairs)    | O(n)    | O(n) → O(1)               |
| 1D, O(m) transition (coins)     | O(n·m)  | O(n)                      |
| 2D (two strings, grid paths)    | O(n·m)  | O(n·m) → O(m)             |
| 0/1 knapsack                    | O(n·W)  | O(n·W) → O(W)             |

## In each language
- **Java:**
  ```java
  long[] memo = new long[n + 1];                        // 0 = "not computed"
  long ways(int n) {
      if (n <= 1) return 1;
      if (memo[n] != 0) return memo[n];
      return memo[n] = ways(n - 1) + ways(n - 2);
  }
  ```
  Gotchas: recursive `memo.computeIfAbsent(...)` on a `HashMap` throws `ConcurrentModificationException` (Java 9+).
- **Python:** `functools.cache`.
  ```python
  from functools import cache
  @cache
  def ways(n: int) -> int:
      return 1 if n <= 1 else ways(n - 1) + ways(n - 2)
  ```
  Gotchas: arguments must be hashable (tuples, not lists). A module-level cache persists between calls with different inputs, so call `ways.cache_clear()` or define the function inside the solver. The recursion limit is 1000, so use bottom-up for large n.
- **Go:** a map or slice memo plus a recursive closure.
  ```go
  memo := map[int]int{}
  var ways func(n int) int
  ways = func(n int) int {
      if n <= 1 { return 1 }
      if v, ok := memo[n]; ok { return v }
      memo[n] = ways(n-1) + ways(n-2)
      return memo[n]
  }
  ```

### Code template: bottom-up (fewest coins)
```python
def min_coins(coins: list[int], amount: int) -> int:
    INF = amount + 1                          # more coins than could ever be needed
    dp = [0] + [INF] * amount                 # dp[x] = fewest coins to make x
    for x in range(1, amount + 1):
        for c in coins:
            if c <= x:
                dp[x] = min(dp[x], dp[x - c] + 1)
    return -1 if dp[amount] == INF else dp[amount]
```
```go
func minCoins(coins []int, amount int) int {
	dp := make([]int, amount+1) // dp[x] = fewest coins to make x
	for x := 1; x <= amount; x++ {
		dp[x] = amount + 1 // "infinity"
		for _, c := range coins {
			if c <= x {
				dp[x] = min(dp[x], dp[x-c]+1)
			}
		}
	}
	if dp[amount] > amount {
		return -1
	}
	return dp[amount]
}
```

## When to use it / pitfalls
**Signals:** "number of ways", "minimum / maximum cost", "can you reach / make / partition", "longest common / increasing subsequence", choices at each step where greedy fails, constraints like n ≤ 1000 (O(n²)) or n·W ≤ 10⁷.

**Pitfalls:**
- A vague state definition.
- An evaluation order that reads cells not yet computed.
- Using `Integer.MAX_VALUE` as infinity, then adding 1 (it overflows).
- A memo key that omits a parameter affecting the answer.
- In 0/1 knapsack with a 1D table, iterating capacity *upward* reuses the same item; iterate downward.

## Related
[[Recursion]] · [[DFS]] · [[Hash Map]] · [[Prefix Sum]] · [[Grid]] · [[Binary Search]]

## My notes

