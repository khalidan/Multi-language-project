# Weeks 1-2: Arrays — Study Plan & Language Primers

## Setup

**With JetBrains All Products Pack:** Install IntelliJ IDEA (Java), PyCharm (Python), GoLand (Go), and RustRover (Rust). Each gives full debugging, refactoring, and inspections out of the box.

**Toolchains** (still needed even with JetBrains — the IDE auto-detects them):
- **Python:** install via [pyenv](https://github.com/pyenv/pyenv) so you can manage versions cleanly. Aim for 3.11+.
- **Go:** download from [go.dev](https://go.dev/dl/). 1.21+ is fine.
- **Rust:** install [rustup](https://rustup.rs/) (`curl https://sh.rustup.rs -sSf | sh`). Use stable.
- **Java:** you already have this.

**Project layout suggestion:** one repo per language (or one monorepo with `python/`, `go/`, `rust/`, `java/` subdirs), with a folder per problem inside. JetBrains opens each as its own project for the dedicated IDE flow.

---

## Problem List (3 per day, all 4 languages)

3 problems × 4 languages = 12 implementations per day. Each day has a **concept** — the day's first problem teaches it, the second reinforces it, the third stretches it slightly.

### Week 1 — Foundational patterns

**Day 1 — Hash maps for arrays** *(trade space for time; the most common array tool)*
- Two Sum (1) — Easy
- Contains Duplicate (217) — Easy
- Single Number (136) — Easy *(stretch: solve in O(1) space using XOR)*

**Day 2 — Single-pass state tracking** *(maintain running state in one iteration)*
- Best Time to Buy and Sell Stock (121) — Easy
- Maximum Subarray (53) — Medium *(this is Kadane's algorithm)*
- Best Time to Buy and Sell Stock II (122) — Medium

**Day 3 — Prefix sums** *(precompute cumulative sums to answer range queries in O(1))*
- Running Sum of 1d Array (1480) — Easy
- Find Pivot Index (724) — Easy
- Subarray Sum Equals K (560) — Medium *(prefix sums + hash map)*

**Day 4 — Two pointers, same direction** *(read pointer + write pointer for in-place edits)*
- Move Zeroes (283) — Easy
- Remove Element (27) — Easy
- Remove Duplicates from Sorted Array (26) — Easy

**Day 5 — Two pointers, converging from ends** *(start at both ends, move inward)*
- Squares of a Sorted Array (977) — Easy
- Two Sum II - Input Array Is Sorted (167) — Medium
- Valid Palindrome (125) — Easy *(string but pure two-pointer logic)*

**Day 6 — Sliding window** *(maintain a moving range with running aggregate)*
- Maximum Average Subarray I (643) — Easy *(fixed window)*
- Contains Duplicate II (219) — Easy *(window + hash set)*
- Subarray Product Less Than K (713) — Medium *(variable window)*

**Day 7 — Consolidation** *(recognize which pattern fits unfamiliar problems)*
- Plus One (66) — Easy
- Merge Sorted Array (88) — Easy *(two pointers from end)*
- Maximum Product Subarray (152) — Medium *(track min and max — variant of Kadane)*

### Week 2 — Harder patterns & synthesis

**Day 8 — Binary search basics** *(O(log n) on sorted; nail the boundary conditions)*
- Binary Search (704) — Easy
- Search Insert Position (35) — Easy
- Find First and Last Position of Element in Sorted Array (34) — Medium

**Day 9 — Binary search on rotated arrays** *(modified BS; reason about which half is sorted)*
- Find Minimum in Rotated Sorted Array (153) — Medium
- Search in Rotated Sorted Array (33) — Medium
- Find Peak Element (162) — Medium

**Day 10 — Sort + two pointers** *(sorting unlocks two-pointer technique)*
- Sort Colors (75) — Medium *(Dutch national flag — three pointers)*
- 3Sum (15) — Medium *(canonical pattern)*
- 3Sum Closest (16) — Medium

**Day 11 — Greedy two pointers / max area** *(opposite-end pointers with greedy decisions)*
- Container With Most Water (11) — Medium
- Rotate Array (189) — Medium *(reversal trick)*
- Trapping Rain Water (42) — Hard

**Day 12 — Multi-pass with auxiliary arrays** *(more than one pass, tracking different state)*
- Product of Array Except Self (238) — Medium *(prefix/suffix products)*
- Next Permutation (31) — Medium *(scan-from-right pattern)*
- H-Index (274) — Medium

**Day 13 — Intervals** *(sort by start, then merge/compare)*
- Merge Intervals (56) — Medium
- Insert Interval (57) — Medium
- Non-overlapping Intervals (435) — Medium *(greedy)*

**Day 14 — Synthesis / hard** *(combine multiple techniques)*
- Spiral Matrix (54) — Medium *(2D index manipulation)*
- First Missing Positive (41) — Hard *(in-place hashing — clever)*
- Largest Rectangle in Histogram (84) — Hard *(monotonic stack — stretch, skip if pressed)*

---

## Python Primer

### Variables and types
```python
x = 5              # int, dynamically typed
y: int = 5         # optional type hint (no enforcement at runtime)
name = "Alice"     # str
pi = 3.14          # float
done = True        # bool (note capitalization)
nothing = None     # like Java's null
```

### Printing and f-strings
```python
print("Hello")
print(f"x is {x}, name is {name}")
print(f"{x + 1 = }")  # prints "x + 1 = 6", handy for debugging
```

### Conditionals
```python
if x > 10:
    print("big")
elif x > 5:
    print("medium")
else:
    print("small")

# Ternary
label = "even" if x % 2 == 0 else "odd"
```

### Loops
```python
# Range-based
for i in range(5):           # 0, 1, 2, 3, 4
    print(i)
for i in range(2, 8):        # 2..7
    print(i)
for i in range(0, 10, 2):    # 0, 2, 4, 6, 8
    print(i)

# Iterate values
arr = [10, 20, 30]
for v in arr:
    print(v)

# Iterate index + value
for i, v in enumerate(arr):
    print(i, v)

# While
i = 0
while i < 5:
    i += 1

# break / continue work as expected
```

### Functions
```python
def two_sum(nums: list[int], target: int) -> list[int]:
    seen = {}
    for i, n in enumerate(nums):
        if target - n in seen:
            return [seen[target - n], i]
        seen[n] = i
    return []
```

### Lists (the array equivalent)
```python
arr = [1, 2, 3]
arr.append(4)            # [1, 2, 3, 4]
arr.pop()                # removes and returns last → 4
arr.pop(0)               # removes and returns first → 1
len(arr)                 # length
arr[0]                   # first
arr[-1]                  # last (negative indexing!)
arr[1:3]                 # slice (end-exclusive) → [2, 3]
arr[::-1]                # reversed copy
arr.sort()               # in-place
sorted(arr)              # returns new sorted list
arr.reverse()            # in-place reverse

# Initialize
zeros = [0] * 10                     # [0, 0, 0, ...]
grid = [[0] * 3 for _ in range(4)]   # 2D — DO NOT use [[0]*3]*4 (shared rows)

# List comprehensions — idiomatic Python
squares = [x * x for x in range(10)]
evens   = [x for x in arr if x % 2 == 0]
```

### Useful built-ins for array problems
```python
sum(arr)            # sum of elements
max(arr), min(arr)
arr.count(5)        # occurrences of 5
5 in arr            # membership (O(n) on a list)

# Hash map / set
seen = {}           # dict
seen["key"] = 1
unique = set(arr)   # O(1) membership
```

### Gotchas coming from Java
- `==` compares values for primitives AND objects. Use `is` only for identity (mostly for `None`).
- Lists are dynamic — no need to pre-size.
- Integer division is `//`. Regular `/` returns float.
- No `++` operator. Use `i += 1`.

---

## Go Primer

### Setup notes
- Each runnable file starts with `package main`.
- Run with `go run file.go`. Build with `go build`.
- Unused imports and unused variables are **compile errors**.

### Variables and types
```go
var x int = 5       // explicit
var y = 5           // type inferred
z := 5              // short form (only inside functions)

const Pi = 3.14

// Common: int, int32, int64, float64, string, bool
// Zero values: 0, "", false
```

### Printing
```go
import "fmt"

fmt.Println("Hello")
fmt.Printf("x is %d, name is %s\n", x, name)
fmt.Printf("%v\n", anyValue)   // %v works for almost anything
```

### Conditionals
```go
if x > 10 {
    fmt.Println("big")
} else if x > 5 {
    fmt.Println("medium")
} else {
    fmt.Println("small")
}

// No ternary in Go.

// Statement-scoped if (common idiom):
if v, ok := m[key]; ok {
    fmt.Println(v)
}
```

### Loops (only `for`, no `while`)
```go
// C-style
for i := 0; i < 5; i++ { ... }

// While-style
for i < 5 { i++ }

// Infinite
for { break }

// Range
arr := []int{10, 20, 30}
for i, v := range arr { ... }     // index + value
for _, v := range arr { ... }     // value only
for i := range arr { ... }        // index only
```

### Functions
```go
func twoSum(nums []int, target int) []int {
    seen := make(map[int]int)
    for i, n := range nums {
        if j, ok := seen[target-n]; ok {
            return []int{j, i}
        }
        seen[n] = i
    }
    return []int{}
}

// Multiple return values
func divmod(a, b int) (int, int) { return a / b, a % b }
q, r := divmod(10, 3)
```

### Slices (use these for "arrays")
```go
arr := []int{1, 2, 3}        // slice literal
arr = append(arr, 4)         // MUST reassign (append may reallocate)
n := len(arr)
arr[0]                       // first
arr[len(arr)-1]              // last (no negative indexing)
arr[1:3]                     // → [2, 3]

// Pre-sized
zeros := make([]int, 10)              // length 10, all zero
buf   := make([]int, 0, 100)          // length 0, capacity 100

// 2D
grid := make([][]int, 4)
for i := range grid {
    grid[i] = make([]int, 3)
}

// Sort
import "sort"
sort.Ints(arr)
sort.Slice(arr, func(i, j int) bool { return arr[i] > arr[j] }) // descending
```

### Maps and sets
```go
m := make(map[string]int)
m["a"] = 1
v, ok := m["b"]      // ok is false if missing
delete(m, "a")

// No built-in set — use map[T]struct{}
seen := make(map[int]struct{})
seen[5] = struct{}{}
_, exists := seen[5]
```

### Gotchas coming from Java
- No `while`, no `do-while`, no ternary, no `++` as expression.
- `append` returns a new slice header — always reassign: `arr = append(arr, x)`.
- A slice shares its backing array with whatever it was sliced from.
- Capital first letter = exported (public). Lowercase = package-private.
- Errors are values: `result, err := doThing()`.

---

## Rust Primer

The borrow checker will frustrate you for the first week — push through. For these problems you can write 90% of solutions without deep ownership knowledge if you stick to the patterns shown here.

### Setup notes
- `cargo new myproj` creates a project; `cargo run` runs it; `cargo test` runs tests.
- For LeetCode scratch work: a single `src/main.rs` is fine.

### Variables and types
```rust
let x = 5;            // immutable by default!
let mut y = 5;        // mutable
y = 6;

let z: i32 = 5;
const PI: f64 = 3.14;

// Common: i32, i64, u32, u64, usize (for indexing/length), f64, bool
// String (owned, growable), &str (borrowed string slice)
```

### Printing
```rust
println!("Hello");
println!("x is {}, name is {}", x, name);
println!("x is {x}");                    // captures from scope (Rust 2021+)
println!("{:?}", vec);                   // debug format
println!("{:#?}", vec);                  // pretty debug
```

### Conditionals (expressions, not statements)
```rust
if x > 10 { println!("big"); }
else if x > 5 { println!("medium"); }
else { println!("small"); }

// if returns a value — no ternary needed
let label = if x % 2 == 0 { "even" } else { "odd" };
```

### Loops
```rust
// Range
for i in 0..5 { ... }      // 0..4 (end-exclusive)
for i in 0..=5 { ... }     // 0..5 inclusive

// Iterate values (borrow with &)
let arr = vec![10, 20, 30];
for v in &arr { ... }      // v is &i32

// Index + value
for (i, v) in arr.iter().enumerate() { ... }

// While
let mut i = 0;
while i < 5 { i += 1; }

// loop (infinite, can break with a value)
let result = loop { break 42; };
```

### Functions
```rust
fn two_sum(nums: Vec<i32>, target: i32) -> Vec<i32> {
    use std::collections::HashMap;
    let mut seen: HashMap<i32, i32> = HashMap::new();
    for (i, &n) in nums.iter().enumerate() {
        if let Some(&j) = seen.get(&(target - n)) {
            return vec![j, i as i32];
        }
        seen.insert(n, i as i32);
    }
    vec![]
}
// Last expression (no semicolon) is the return value.
```

### Vec<T> (the array equivalent)
```rust
let mut v = vec![1, 2, 3];
v.push(4);                    // [1, 2, 3, 4]
v.pop();                      // returns Option<T> → Some(4)
v.len();
v[0];                         // panics if out of bounds
v.get(0);                     // returns Option<&T>, safe
let last = v[v.len() - 1];    // no negative indexing

// Slicing — gives you a &[T]
let s = &v[1..3];

// Initialize
let zeros = vec![0; 10];
let mut buf: Vec<i32> = Vec::with_capacity(100);

// Sort
let mut v = vec![3, 1, 2];
v.sort();
v.sort_by(|a, b| b.cmp(a));   // descending
```

### HashMap and HashSet
```rust
use std::collections::{HashMap, HashSet};

let mut m: HashMap<String, i32> = HashMap::new();
m.insert("a".to_string(), 1);
if let Some(&v) = m.get("a") { println!("{v}"); }

let mut seen: HashSet<i32> = HashSet::new();
seen.insert(5);
seen.contains(&5);
```

### The 5-minute version of ownership
Three rules:
1. Each value has one owner.
2. When the owner goes out of scope, the value is dropped.
3. You can borrow a value (`&T` immutable, `&mut T` mutable), but you can't have a `&mut T` simultaneously with any other reference.

For LeetCode-style problems:
- `Vec<i32>` consumes the vec. Caller can't use it after.
- `&Vec<i32>` or `&[i32]` borrows. `&[i32]` (a slice) is more idiomatic.
- `&mut Vec<i32>` borrows mutably for in-place modification.

```rust
fn sum(nums: &[i32]) -> i32 { nums.iter().sum() }

fn double_in_place(nums: &mut Vec<i32>) {
    for n in nums.iter_mut() {
        *n *= 2;                     // dereference to assign
    }
}
```

### Gotchas coming from Java
- Variables are immutable unless `mut`. The compiler tells you.
- Array indices must be `usize`, not `i32`. Cast a lot: `i as usize`, `len as i32`.
- LeetCode signatures use `Vec<i32>` and consume it.
- `Option<T>` replaces `null`. `.unwrap()` panics on `None` — only when sure.
- `if let Some(x) = ...` is the lighter version of `match` for pulling values out of `Option`.

---

## Test Runner Templates

Drop these in for any problem — replace the function signature, body, and test cases. Each prints `✓` or `✗` per case and a summary line. They aren't fancy testing-framework code on purpose: the goal is fast iteration, not test infrastructure. (Once comfortable, graduate to `pytest`, `go test`, `cargo test`.)

### Python (`solution.py`)
```python
from typing import List

def two_sum(nums: List[int], target: int) -> List[int]:
    # ---- your solution ----
    seen = {}
    for i, n in enumerate(nums):
        if target - n in seen:
            return [seen[target - n], i]
        seen[n] = i
    return []

# ---- test runner ----
def run_tests():
    cases = [
        # (args_tuple, expected)
        (([2, 7, 11, 15], 9), [0, 1]),
        (([3, 2, 4],      6), [1, 2]),
        (([3, 3],         6), [0, 1]),
    ]
    passed = 0
    for i, (args, expected) in enumerate(cases, 1):
        got = two_sum(*args)
        ok = got == expected
        passed += ok
        mark = "✓" if ok else "✗"
        print(f"{mark} Case {i}: got={got}, expected={expected}")
    print(f"\n{passed}/{len(cases)} passed")

if __name__ == "__main__":
    run_tests()
```
Run: `python3 solution.py`

### Go (`solution.go`)
```go
package main

import (
    "fmt"
    "reflect"
)

func twoSum(nums []int, target int) []int {
    // ---- your solution ----
    seen := make(map[int]int)
    for i, n := range nums {
        if j, ok := seen[target-n]; ok {
            return []int{j, i}
        }
        seen[n] = i
    }
    return []int{}
}

// ---- test runner ----
func main() {
    cases := []struct {
        nums     []int
        target   int
        expected []int
    }{
        {[]int{2, 7, 11, 15}, 9, []int{0, 1}},
        {[]int{3, 2, 4},      6, []int{1, 2}},
        {[]int{3, 3},         6, []int{0, 1}},
    }
    passed := 0
    for i, c := range cases {
        got := twoSum(c.nums, c.target)
        ok := reflect.DeepEqual(got, c.expected)
        if ok {
            passed++
        }
        mark := "✓"
        if !ok {
            mark = "✗"
        }
        fmt.Printf("%s Case %d: got=%v, expected=%v\n", mark, i+1, got, c.expected)
    }
    fmt.Printf("\n%d/%d passed\n", passed, len(cases))
}
```
Run: `go run solution.go`

### Rust (`src/main.rs`)
```rust
fn two_sum(nums: Vec<i32>, target: i32) -> Vec<i32> {
    // ---- your solution ----
    use std::collections::HashMap;
    let mut seen: HashMap<i32, i32> = HashMap::new();
    for (i, &n) in nums.iter().enumerate() {
        if let Some(&j) = seen.get(&(target - n)) {
            return vec![j, i as i32];
        }
        seen.insert(n, i as i32);
    }
    vec![]
}

// ---- test runner ----
fn main() {
    let cases: Vec<(Vec<i32>, i32, Vec<i32>)> = vec![
        (vec![2, 7, 11, 15], 9, vec![0, 1]),
        (vec![3, 2, 4],      6, vec![1, 2]),
        (vec![3, 3],         6, vec![0, 1]),
    ];
    let total = cases.len();
    let mut passed = 0;
    for (i, (nums, target, expected)) in cases.into_iter().enumerate() {
        let got = two_sum(nums, target);
        let ok = got == expected;
        if ok { passed += 1; }
        let mark = if ok { "✓" } else { "✗" };
        println!("{} Case {}: got={:?}, expected={:?}", mark, i + 1, got, expected);
    }
    println!("\n{}/{} passed", passed, total);
}
```
Run: `cargo run`

### Java (`Solution.java`)
```java
import java.util.*;

public class Solution {
    public int[] twoSum(int[] nums, int target) {
        // ---- your solution ----
        Map<Integer, Integer> seen = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
            Integer j = seen.get(target - nums[i]);
            if (j != null) return new int[]{j, i};
            seen.put(nums[i], i);
        }
        return new int[]{};
    }

    // ---- test runner ----
    public static void main(String[] args) {
        Solution sol = new Solution();
        Object[][] cases = {
            {new int[]{2, 7, 11, 15}, 9, new int[]{0, 1}},
            {new int[]{3, 2, 4},      6, new int[]{1, 2}},
            {new int[]{3, 3},         6, new int[]{0, 1}},
        };
        int passed = 0;
        for (int i = 0; i < cases.length; i++) {
            int[] nums = (int[]) cases[i][0];
            int target = (int) cases[i][1];
            int[] expected = (int[]) cases[i][2];
            int[] got = sol.twoSum(nums, target);
            boolean ok = Arrays.equals(got, expected);
            if (ok) passed++;
            System.out.printf("%s Case %d: got=%s, expected=%s%n",
                ok ? "✓" : "✗", i + 1,
                Arrays.toString(got), Arrays.toString(expected));
        }
        System.out.printf("%n%d/%d passed%n", passed, cases.length);
    }
}
```
Run: `javac Solution.java && java Solution`

---

## Suggested daily flow

3 problems × 4 languages is roughly 12 implementations per day. Realistic estimate: 2-3 hours for an experienced coder learning new language idioms.

1. **First problem of the day**: solve in Java first (your anchor) until correctness is confirmed, then translate to Python → Go → Rust. This builds the translation muscle.
2. **Second & third problems**: pick whichever language order feels right. By problem 2 you'll likely be working language-by-language across all 3 problems (do all 3 in Python, then all 3 in Go, etc.) — this is fine and often faster because you stay in one language's headspace.
3. **End of day**: glance at one LeetCode discussion solution in each new language. Note one idiom you wouldn't have invented. Don't read too long — comparing your code to others is most useful in small doses.
4. **Friday/end-of-week**: redo any problem that fought you in the language that fought you. The repetition is where the gain is.

If 3/day starts feeling too much by day 3-4, drop to 2 the next day rather than skipping a language. Consistency across all 4 languages is more valuable than completing the problem count.

---

## Open questions

- After this 2-week sprint, the natural week 3-4 topic is **hash maps** (since you'll already have intuition for them from arrays) or **strings** (which uses everything you've learned). My vote: hash maps next, strings after. Thoughts?
- The Rust primer is roughly 1.5x the length of the others. Want me to trim ownership to a one-liner and let you discover it by hitting compile errors, or keep it as-is?
