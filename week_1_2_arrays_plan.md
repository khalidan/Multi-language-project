# Weeks 1-2: Arrays — Study Plan & Language Primers

## Problem List (one per day, all 4 languages)

Pace assumption: one LeetCode problem per day, implemented in Java (your anchor), then Python, Go, and Rust. Roughly 30-90 minutes total depending on the day.

### Week 1 — Easy (build fundamentals & comfort with each language's array idioms)

| Day | Problem | # | Pattern |
|---|---|---|---|
| 1 | Two Sum | 1 | Hash map / brute force baseline |
| 2 | Best Time to Buy and Sell Stock | 121 | Single pass, track min |
| 3 | Contains Duplicate | 217 | Set membership |
| 4 | Move Zeroes | 283 | Two pointers (in-place) |
| 5 | Remove Duplicates from Sorted Array | 26 | Two pointers (in-place) |
| 6 | Maximum Subarray | 53 | Kadane's algorithm |
| 7 | Plus One | 66 | Array as digits, carry logic |

### Week 2 — Easy/Medium (more patterns, mild difficulty bump)

| Day | Problem | # | Pattern |
|---|---|---|---|
| 8 | Merge Sorted Array | 88 | Two pointers from end |
| 9 | Rotate Array | 189 | Reversal trick / cyclic |
| 10 | Container With Most Water | 11 | Two pointers (converging) |
| 11 | Product of Array Except Self | 238 | Prefix/suffix products |
| 12 | 3Sum | 15 | Sort + two pointers |
| 13 | Find Minimum in Rotated Sorted Array | 153 | Modified binary search |
| 14 | Trapping Rain Water | 42 | Two pointers / stack (stretch) |

If a day's problem clicks fast, try doing it once more from scratch in the language that fought you most that day — repetition in the weak spot is where the gains are.

---

## Python Primer

### Setup
- Python 3.10+. Run with `python3 file.py`.
- No compilation step. Indentation (4 spaces) defines blocks — there are no braces.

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
# Range-based for loop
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
    seen = {}                       # dict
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
sorted(arr)              # returns a new sorted list
arr.reverse()            # in-place reverse

# Initialize a list of zeros
zeros = [0] * 10         # [0, 0, 0, 0, 0, 0, 0, 0, 0, 0]

# 2D array (be careful — [[0]*n]*m gives shared rows!)
grid = [[0] * 3 for _ in range(4)]   # 4 rows, 3 cols

# List comprehensions — very common in idiomatic Python
squares = [x * x for x in range(10)]
evens   = [x for x in arr if x % 2 == 0]
```

### Other useful built-ins for array problems
```python
sum(arr)            # sum of elements
max(arr), min(arr)
arr.count(5)        # occurrences of 5
5 in arr            # membership check (O(n) on a list)

# Hash map / set
seen = {}           # dict
seen["key"] = 1
unique = set(arr)   # O(1) membership
```

### Gotchas coming from Java
- `==` compares values for primitives AND objects (no `.equals()` distinction). Use `is` only for identity (mostly for `None`).
- Lists are dynamic — no need to pre-size.
- Integer division is `//`, regular `/` returns float.
- No `++` operator. Use `i += 1`.

---

## Go Primer

### Setup
- Install Go 1.21+. Each file starts with `package main` for executables.
- Run with `go run file.go`. Build with `go build`.
- Go is opinionated: unused imports and variables are compile errors.

### Variables and types
```go
var x int = 5       // explicit
var y = 5           // type inferred
z := 5              // short form (only inside functions)

const Pi = 3.14

// Types: int, int32, int64, float64, string, bool
// Zero values: 0, "", false (no nil for primitives)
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

// No ternary in Go — use a full if/else.

// Statement-scoped if (common idiom):
if v, ok := m[key]; ok {
    fmt.Println(v)
}
```

### Loops (only `for`, no `while`)
```go
// C-style
for i := 0; i < 5; i++ {
    fmt.Println(i)
}

// While-style
i := 0
for i < 5 {
    i++
}

// Infinite
for {
    break
}

// Range over slice (i = index, v = value)
arr := []int{10, 20, 30}
for i, v := range arr {
    fmt.Println(i, v)
}

// Just the value
for _, v := range arr {
    fmt.Println(v)
}

// Just the index
for i := range arr {
    fmt.Println(i)
}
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

// Multiple return values are idiomatic
func divmod(a, b int) (int, int) {
    return a / b, a % b
}
q, r := divmod(10, 3)
```

### Slices (this is what you'll use for "arrays")
Go has both arrays (fixed size) and slices (dynamic). For LeetCode you almost always want slices.

```go
arr := []int{1, 2, 3}        // slice literal
arr = append(arr, 4)         // MUST reassign (append may reallocate)
n := len(arr)
arr[0]                       // first
arr[len(arr)-1]              // last (no negative indexing in Go)
arr[1:3]                     // slice → [2, 3]

// Pre-sized
zeros := make([]int, 10)              // length 10, all zero
buf   := make([]int, 0, 100)          // length 0, capacity 100 (avoids reallocs)

// 2D
grid := make([][]int, 4)
for i := range grid {
    grid[i] = make([]int, 3)
}

// Sort
import "sort"
sort.Ints(arr)                        // ascending
sort.Slice(arr, func(i, j int) bool { // custom
    return arr[i] > arr[j]            // descending
})
```

### Maps and sets
```go
m := make(map[string]int)
m["a"] = 1
v, ok := m["b"]      // ok is false if missing
delete(m, "a")

// Go has no built-in set — use map[T]bool or map[T]struct{}
seen := make(map[int]struct{})
seen[5] = struct{}{}
_, exists := seen[5]
```

### Gotchas coming from Java
- No `while`, no `do-while`, no ternary, no `++` as expression (only as statement).
- `append` returns a new slice header — always reassign: `arr = append(arr, x)`.
- A slice shares its backing array with whatever it was sliced from. Modifying `arr[1:3]` modifies the original.
- Capital first letter = exported (public). Lowercase = package-private. This matters once you write multi-file code.
- Errors are values, not exceptions: `result, err := doThing()`.

---

## Rust Primer

Rust is the steepest of the three. The borrow checker will frustrate you for the first week — push through, it pays off. For the array problems below, you can write 90% of solutions without deep ownership knowledge if you stick to a few patterns shown here.

### Setup
- Install via `rustup`. Use Cargo: `cargo new myproj`, then `cargo run`.
- For LeetCode-style scratch work: a single `src/main.rs` is fine.

### Variables and types
```rust
let x = 5;            // immutable by default!
let mut y = 5;        // mutable
y = 6;                // OK because mut

let z: i32 = 5;       // explicit type
const PI: f64 = 3.14; // const requires type

// Common types:
// i32, i64, u32, u64, usize (used for indexing/length), f64, bool
// String (owned, growable), &str (borrowed string slice)
```

### Printing
```rust
println!("Hello");
println!("x is {}, name is {}", x, name);
println!("x is {x}");                    // captures from scope (Rust 2021+)
println!("{:?}", vec);                   // debug format for collections
println!("{:#?}", vec);                  // pretty debug
```

### Conditionals (expressions, not statements)
```rust
if x > 10 {
    println!("big");
} else if x > 5 {
    println!("medium");
} else {
    println!("small");
}

// if is an expression — it returns a value
let label = if x % 2 == 0 { "even" } else { "odd" };
```

### Loops
```rust
// Range
for i in 0..5 {        // 0, 1, 2, 3, 4 (end-exclusive)
    println!("{i}");
}
for i in 0..=5 {       // 0..5 inclusive
    println!("{i}");
}

// Iterate values (borrow with &)
let arr = vec![10, 20, 30];
for v in &arr {
    println!("{v}");   // v is &i32
}

// Index + value
for (i, v) in arr.iter().enumerate() {
    println!("{i} {v}");
}

// While
let mut i = 0;
while i < 5 {
    i += 1;
}

// loop (infinite, can return a value via break)
let result = loop {
    break 42;
};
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
// Note: the last expression (no semicolon) is the return value.
// `return x;` also works but isn't idiomatic for the last expression.
```

### Vec<T> (the array equivalent)
```rust
let v = vec![1, 2, 3];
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
let zeros = vec![0; 10];      // ten zeros
let mut buf: Vec<i32> = Vec::with_capacity(100);

// Sort
let mut v = vec![3, 1, 2];
v.sort();                     // ascending, in-place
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
seen.contains(&5);            // note the &
```

### The 5-minute version of ownership
You will hit these. Three rules to memorize:
1. Each value has one owner.
2. When the owner goes out of scope, the value is dropped.
3. You can borrow a value (`&T` immutable, `&mut T` mutable), but you can't have a `&mut T` at the same time as any other reference.

In practice, for array problems:
- If a function takes `Vec<i32>`, it consumes the vec. Caller can't use it after.
- If it takes `&Vec<i32>` or `&[i32]`, it borrows. `&[i32]` (a slice) is more idiomatic.
- If it takes `&mut Vec<i32>`, it borrows mutably for in-place modification.

```rust
fn sum(nums: &[i32]) -> i32 {        // borrowed, idiomatic
    nums.iter().sum()
}

fn double_in_place(nums: &mut Vec<i32>) {
    for n in nums.iter_mut() {
        *n *= 2;                     // dereference to assign
    }
}
```

### Gotchas coming from Java
- Variables are immutable unless you say `mut`. The compiler will tell you.
- Array indices must be `usize`, not `i32`. You'll cast a lot: `i as usize`, `len as i32`.
- LeetCode signatures use `Vec<i32>` and consume it. That's why you see `let nums = nums;` (shadowing) or pass by value.
- `Option<T>` replaces `null`. Use `.unwrap()` only when you're sure (it panics on None).
- `match` is your friend for `Option` and pattern matching, but `if let Some(x) = ...` is the lighter version.

---

## Suggested daily flow
1. Read the problem. Sketch the approach in pseudocode or in your head.
2. Solve in **Java first** (your anchor). Confirm correctness with test cases.
3. Translate to **Python** — should feel like writing a slightly looser version of Java.
4. Translate to **Go** — notice where it forces you to be explicit (errors, type conversions).
5. Translate to **Rust** — expect to fight the borrow checker on days 1-3, then it eases.
6. Once a day, look at someone else's idiomatic solution in one of the new languages (LeetCode discussion tab) to pick up patterns you wouldn't have invented yourself.

## Open questions for you to weigh in on
- Pace: 7 problems/week feels right to me, but if you want to go harder (10/week) or lighter (5/week), we adjust.
- Should we add a "concept of the day" alongside each problem (e.g. day 4 = "two pointers explained"), or do you prefer to let patterns emerge from the problems?
- Do you want me to add a tiny test-runner template per language so you can drop in inputs/expected outputs without retyping `main` each time?
