# Rust Primer (Revised)

Rust is the steepest of the three new languages. The compiler will refuse to build code that other languages would happily run, and the error messages will be unfamiliar at first. Push through the first week — by week two it stops fighting you and starts feeling like a careful colleague who catches bugs before you ship them.

## Setup and project structure

### Cargo: the build tool you'll always use

Cargo is Rust's build tool, package manager, and test runner all in one. Unlike Go where you can `go run` a single file, Rust really wants you to work inside a Cargo project. Trying to invoke `rustc` directly is possible but nobody does it.

A new project:

```bash
cargo new arrays
cd arrays
cargo run
```

This creates a folder `arrays/` with:

```
arrays/
├── Cargo.toml          # project metadata, dependencies, etc.
└── src/
    └── main.rs         # your code starts here
```

`cargo run` compiles and runs in one step (like `go run`). `cargo build` just compiles. `cargo test` runs tests. `cargo check` type-checks without producing a binary — useful for fast feedback while you're iterating.

### Organizing many problems in one project

For LeetCode practice across multiple data structures, you have a few sensible options. I'd suggest **one Cargo project per data structure category**, with each problem as a separate binary inside it.

Set up:

```bash
cargo new leetcode-arrays
cd leetcode-arrays
```

Then in `Cargo.toml`, add a `[[bin]]` entry per problem:

```toml
[package]
name = "leetcode-arrays"
version = "0.1.0"
edition = "2021"

[[bin]]
name = "two_sum"
path = "src/bin/two_sum.rs"

[[bin]]
name = "contains_duplicate"
path = "src/bin/contains_duplicate.rs"
```

Actually there's an even simpler convention: **anything in `src/bin/` automatically becomes a binary**, no `Cargo.toml` entry needed. So you can just do:

```
leetcode-arrays/
├── Cargo.toml
└── src/
    └── bin/
        ├── two_sum.rs
        ├── contains_duplicate.rs
        ├── move_zeroes.rs
        └── ...
```

Each file has its own `fn main()`. Run a specific one with:

```bash
cargo run --bin two_sum
```

When you start the next data structure, make a new project (`cargo new leetcode-hashmaps`). Or, if you'd rather have everything in one place, use a **workspace** — a top-level `Cargo.toml` that lists multiple sub-projects:

```
leetcode/
├── Cargo.toml          # workspace definition
├── arrays/
│   ├── Cargo.toml
│   └── src/bin/...
├── hashmaps/
│   ├── Cargo.toml
│   └── src/bin/...
└── stacks/
    └── ...
```

The top-level `Cargo.toml`:

```toml
[workspace]
members = ["arrays", "hashmaps", "stacks"]
resolver = "2"
```

For the first week or two, pick whichever feels lighter — separate projects per topic is the simpler default. Workspaces are nice once you have 4+ topics and want one place to `cargo build` everything.

RustRover handles all of this through its UI; you can right-click and add new binaries without editing `Cargo.toml` by hand.

---

## Variables and types

Variables are declared with `let`, and they're **immutable by default** — once assigned, you can't change them. To make a variable mutable, you add `mut`:

```rust
let x = 5;            // immutable — cannot be reassigned
let mut y = 5;        // mutable
y = 6;                // OK because mut

x = 10;               // ERROR: cannot assign twice to immutable variable
```

This default-immutable design is intentional. Most variables don't actually need to change — making mutability opt-in surfaces the ones that do, which makes code easier to reason about.

Type inference works most of the time, but you can specify types explicitly with a colon:

```rust
let z: i32 = 5;
let pi: f64 = 3.14;
```

`const` exists too, for true compile-time constants — these always require an explicit type:

```rust
const PI: f64 = 3.14159;
const MAX_SIZE: usize = 100;
```

### Primitive numeric types — what to use where

Rust has a lot of numeric types because it's deliberately precise about size and signedness. They're all **primitives** (stack-allocated, fixed size, copied on assignment) — not objects in the Java heap-allocated sense.

**Signed integers** (can be negative):

| Type   | Size    | Range                                              |
|--------|---------|----------------------------------------------------|
| `i8`   | 8 bits  | -128 to 127                                        |
| `i16`  | 16 bits | -32,768 to 32,767                                  |
| `i32`  | 32 bits | -2.1 billion to 2.1 billion *(default integer)*    |
| `i64`  | 64 bits | ±9.2 quintillion                                   |
| `i128` | 128 bits| very large                                         |
| `isize`| pointer size | 32 or 64 bits depending on the machine        |

**Unsigned integers** (zero or positive only):

| Type    | Size    | Range                              |
|---------|---------|------------------------------------|
| `u8`    | 8 bits  | 0 to 255                           |
| `u16`   | 16 bits | 0 to 65,535                        |
| `u32`   | 32 bits | 0 to ~4.2 billion                  |
| `u64`   | 64 bits | 0 to ~18 quintillion               |
| `u128`  | 128 bits| very large                         |
| `usize` | pointer size | used for indexing and lengths |

**Floating-point**: `f32` and `f64`. Use `f64` unless you have a specific reason not to.

**Other**: `bool`, `char` (a Unicode scalar value, 4 bytes — not a single byte like Java's `char`), `&str` and `String` for text.

### Which one do I actually use?

For LeetCode and almost all general code:
- **`i32`** for normal integer math. It's also Rust's default — `let x = 5` infers as `i32`.
- **`usize`** for anything that's an index into a collection, or a length, or a count of elements.
- **`f64`** for floating point.
- **`u32`/`u64`** if you have a value that genuinely can't be negative (a hash, a byte count) and want the type to enforce that.
- **`i64`** if your numbers might exceed ~2 billion. LeetCode occasionally has problems where intermediate sums overflow `i32`.
- **`u8`** if you're working with raw bytes.

You almost never need `i8`, `i16`, `u16`, or the 128-bit variants in practice.

### Why is `usize` separate?

`usize` is "unsigned, the size of a pointer on this machine" — 64 bits on modern 64-bit machines, 32 bits on a 32-bit machine. It's the type Rust uses for **anything that represents a position or count in memory**: array indices, slice lengths, vector capacity.

Why a dedicated type? Because indexing memory is fundamentally tied to pointer width, and Rust wants the type system to reflect that. An `i32` index would be wrong on a 64-bit machine where collections can have more than 2 billion elements.

The practical consequence: when you index a vector, the index must be `usize`, not `i32`:

```rust
let v = vec![10, 20, 30];
let i: i32 = 1;
let x = v[i];          // ERROR: expected usize, got i32
let x = v[i as usize]; // OK
```

`i as usize` is Rust's syntax for type casting (similar to Java's `(int) someLong`). You'll do this conversion frequently because:
- LeetCode problem signatures often hand you `i32` parameters.
- But indexing requires `usize`.
- And `Vec::len()` returns `usize`, so if you compare an `i32` to a length, you'll often need to cast one or the other.

It feels noisy at first. It is. But it catches a class of bugs (integer overflow when computing indices, signed/unsigned confusion) that other languages let through.

A typical example:

```rust
fn last_element(nums: Vec<i32>) -> i32 {
    let len = nums.len();         // len is usize
    nums[len - 1]                 // OK — usize - usize = usize
}

fn last_index_as_i32(nums: Vec<i32>) -> i32 {
    (nums.len() - 1) as i32       // cast usize → i32 to return it
}
```
---

## Declaring and initializing collections

Rust gives you several ways to create each collection. This section covers the common forms for `Vec`, `String`, `HashMap`, and `HashSet`, with notes on when to use which.

### `Vec<T>` (the array)

The most common is the `vec!` macro:

```rust
let v: Vec<i32> = vec![1, 2, 3];        // with values
let v = vec![1, 2, 3];                  // type inferred from contents → Vec<i32>
let v = vec![0; 10];                    // ten zeros: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
let v: Vec<i32> = vec![];               // empty — type annotation needed since no values
```

The `vec![value; count]` form is the equivalent of Python's `[0] * 10` or Java's `new int[10]`.

For an empty vec where you'll push later, you have two equivalent forms:

```rust
let mut v: Vec<i32> = Vec::new();                 // empty, no preallocation
let mut v: Vec<i32> = vec![];                     // same thing, macro form
let mut v: Vec<i32> = Vec::with_capacity(100);    // empty, but room for 100 without reallocating
```

`Vec::with_capacity` is the Rust equivalent of Java's `new ArrayList<>(100)` — it preallocates the underlying buffer so the first 100 pushes don't trigger reallocations.

You can also build a vec from an iterator:

```rust
let v: Vec<i32> = (1..=5).collect();                  // [1, 2, 3, 4, 5]
let v: Vec<i32> = (0..10).map(|x| x * x).collect();   // squares: [0, 1, 4, 9, ..., 81]
```

`.collect()` consumes any iterator and packs it into a collection. The type annotation tells `collect` *which* collection to produce.

### `String` (the owned string)

Two main ways:

```rust
let s = String::new();                  // empty
let s = String::from("hello");          // from a string literal
let s = "hello".to_string();            // alternative — works because str has to_string()
let s = "hello".to_owned();             // also works — slightly preferred in style guides
```

`String::from`, `.to_string()`, and `.to_owned()` are functionally identical for string literals. Pick one style and stick with it. Rust style tends to use `String::from()` when you have a literal and `.to_string()` when you're converting from something that already implements `Display`.

For a `String` you'll grow:

```rust
let mut s = String::new();
s.push('h');                    // single char
s.push_str("ello");             // a string slice
s.push_str(" world");
// s is now "hello world"
```

`String` is to `&str` what `Vec<T>` is to `&[T]` — owned, growable version vs. borrowed view. They're closely related types.

For formatted construction, use the `format!` macro (works exactly like `println!` but returns a `String` instead of printing):

```rust
let name = "Alice";
let greeting = format!("Hello, {name}!");   // greeting: String
```

This is what you'd reach for instead of Java's `String.format()` or string concatenation.

### `HashMap<K, V>`

`HashMap` lives in `std::collections`, so you need to bring it into scope first:

```rust
use std::collections::HashMap;

let mut m: HashMap<String, i32> = HashMap::new();
m.insert(String::from("alice"), 30);
m.insert(String::from("bob"), 25);
```

You can let type inference figure out the types if you insert at least one entry up front:

```rust
let mut m = HashMap::new();
m.insert(String::from("alice"), 30);     // now m is HashMap<String, i32>
```

Rust doesn't have a literal syntax for hashmaps the way Python has `{"key": "value"}`. The closest you'll get is `HashMap::from`, which takes an array of tuples:

```rust
let m = HashMap::from([
    (String::from("alice"), 30),
    (String::from("bob"), 25),
]);
```

For LeetCode where keys are often `i32`, this gets less verbose:

```rust
let m: HashMap<i32, i32> = HashMap::from([
    (1, 100),
    (2, 200),
]);
```

You can also build from an iterator of tuples via `.collect()`:

```rust
let m: HashMap<i32, i32> = (0..5).map(|x| (x, x * x)).collect();
// {0: 0, 1: 1, 2: 4, 3: 9, 4: 16}
```

Common operations:

```rust
m.insert(key, value);           // insert or overwrite
m.get(&key);                    // returns Option<&V>
m.contains_key(&key);           // bool
m.remove(&key);                 // returns Option<V>, the removed value
m.len();
m.is_empty();

for (k, v) in &m {              // iterate (borrows m)
println!("{k}: {v}");
}
```

Note the `&` in `m.get(&key)` and `m.contains_key(&key)`. These methods take a *reference* to the key, not the key by value, because they don't need to consume it — they just need to look it up. For owned types like `String`, this matters: `m.get("alice")` would also work because `&String` coerces to `&str`, but `m.get(some_owned_string)` without `&` would try to consume `some_owned_string`, which usually isn't what you want.

### `HashSet<T>`

Same package, same shape, just no values:

```rust
use std::collections::HashSet;

let mut s: HashSet<i32> = HashSet::new();
s.insert(5);
s.insert(10);

let s: HashSet<i32> = HashSet::from([1, 2, 3, 4, 5]);     // from array
let s: HashSet<i32> = (1..=5).collect();                  // from iterator
```

Operations:

```rust
s.insert(value);                // returns bool — true if newly inserted
s.contains(&value);             // bool, takes reference
s.remove(&value);               // bool — true if was present
s.len();

for v in &s {
println!("{v}");
}
```

Set algebra works too:

```rust
let a: HashSet<i32> = HashSet::from([1, 2, 3]);
let b: HashSet<i32> = HashSet::from([2, 3, 4]);

let union: HashSet<i32>        = a.union(&b).copied().collect();          // {1, 2, 3, 4}
let intersection: HashSet<i32> = a.intersection(&b).copied().collect();   // {2, 3}
let difference: HashSet<i32>   = a.difference(&b).copied().collect();     // {1}
```

The `.copied()` is needed because `union` returns references; we copy them to get owned values back into the new set. You'll hit this kind of thing a lot when transforming collections.

### Converting between collections

Worth knowing because it comes up:

```rust
let v: Vec<i32> = vec![1, 2, 2, 3, 3, 3];
let s: HashSet<i32> = v.iter().copied().collect();        // dedupes → {1, 2, 3}
let v2: Vec<i32> = s.into_iter().collect();               // back to a vec, order undefined
```

`.collect()` is the universal "into a collection" tool. The type annotation tells it which collection.

---

## `Option<T>` — Rust's "no nulls" approach

`Option` is everywhere in Rust, so it's worth understanding properly rather than treating it as a black box.

### What it actually is

`Option<T>` is an **enum** — a type that can be one of a fixed set of variants. Specifically:

```rust
enum Option<T> {
    Some(T),
    None,
}
```

That's it. An `Option<T>` is either `Some(value)` (containing a value of type `T`) or `None` (containing nothing). The `T` is generic — it works for any type.

So `Option<i32>` is "either an i32, or nothing." `Option<String>` is "either a String, or nothing." Same idea as Java's `Optional<T>` if you've used that, but more deeply integrated into the language.

### Why it exists

In Java, any object reference can be `null`. The compiler doesn't track which references might be null and which can't, so you can write `obj.method()` without checking, and it'll throw `NullPointerException` at runtime if `obj` happens to be null. NPEs are arguably the most common bug in Java codebases.

Rust solves this by **not having `null` at all**. If a value might be absent, its type has to be `Option<T>`. The compiler then forces you to handle both cases — you cannot accidentally treat an `Option<i32>` as if it were definitely a number.

Functions in Rust that "might return a value" return `Option<T>`. Some examples:

```rust
let v = vec![10, 20, 30];

v.first()       // Option<&i32> — Some(&10), or None if empty
v.last()        // Option<&i32>
v.get(5)        // Option<&i32> — None if out of bounds, no panic
v.iter().max()  // Option<&i32> — None if iterator is empty

let m: HashMap<&str, i32> = HashMap::new();
m.get("key")    // Option<&i32> — None if key absent

"42".parse::<i32>()    // Result<i32, _>, but conceptually similar — might fail
```

If you wrote any of these in a language with implicit nulls, the function would return either the value or `null`, and you'd be responsible for remembering to check. In Rust, the type itself reminds you.

### How to use it: `match`

The most general way to handle an `Option` is with `match`, which is Rust's pattern-matching construct:

```rust
let v = vec![10, 20, 30];

match v.first() {
Some(value) => println!("First element is {}", value),
None        => println!("Vector is empty"),
}
```

`match` is **exhaustive** — the compiler forces you to handle every variant of the enum. If you forget the `None` case, it won't compile. This is what closes the null-pointer hole: you literally cannot use the value without first acknowledging that it might be absent.

Inside `Some(value) =>`, the `value` is automatically bound to whatever was inside the `Some`. This is **pattern destructuring** — `Some(value)` is a pattern that says "match a `Some` and bind its inner value to a variable named `value`." If the input is `Some(10)`, then inside that arm `value` is `10`. If it's `None`, that arm doesn't run.

### How to use it: `if let`

`match` is powerful but verbose when you only care about one of the cases. `if let` is the lighter form:

```rust
if let Some(v) = m.get("a") {
    println!("Found: {}", v);
}
```

This is essentially equivalent to:

```rust
match m.get("a") {
    Some(v) => println!("Found: {}", v),
    None    => {},      // do nothing
}
```

### Reading `if let Some(v) = m.get("a")` carefully

The crucial thing is that **`Some(v)` is a pattern, not a constructor**. You're not creating a `Some` here — you're describing a shape that the right-hand side might match.

Read it left-to-right with this mental model:

> "**If** the value `m.get("a")` matches the pattern `Some(v)` — that is, if it's a `Some` with something inside — **let** `v` be that inner value, and run the block."

Step by step:

1. `m.get("a")` evaluates to an `Option<&i32>` — either `Some(&30)` or `None`.
2. `if let Some(v) = ...` tries to match that result against the pattern `Some(v)`.
3. **If it matches** (the value is `Some(&30)`), then `v` is bound to `&30` for the duration of the block, and the block runs.
4. **If it doesn't match** (the value is `None`), the block is skipped entirely.

The `=` here is **not assignment**. It's the boundary between the pattern (left side) and the value (right side). It might help to read it almost as a question:

> "Does `m.get("a")` look like `Some(<something>)`? If yes, call that something `v` and run the block."

It's the same syntactic shape as `let x = 5`, but with a more elaborate left-hand side. In `let x = 5`, the pattern is just `x` (which always matches, binding the value to `x`). In `let Some(v) = ...`, the pattern is `Some(v)` (which matches only if the right side is a `Some`).

### Why it's `if let` and not just `let`

You can technically write `let Some(v) = m.get("a")` without `if`, but the compiler will warn you because the pattern is **refutable** — it might fail to match. Plain `let` only accepts patterns that are guaranteed to succeed (called *irrefutable*). `if let` is for refutable patterns; it gives you a way to handle the failure case (by skipping the block, or with an `else`).

You can add an `else` branch:

```rust
if let Some(v) = m.get("a") {
    println!("Found: {}", v);
} else {
    println!("Not found");
}
```

That's now equivalent to a full `match`, just with slightly different syntax.

### Quick convenience methods

For really common cases, `Option` has methods that avoid `match`/`if let` entirely:

```rust
let opt: Option<i32> = Some(5);

opt.is_some();          // true
opt.is_none();          // false
opt.unwrap();           // 5 — but PANICS if opt is None
opt.unwrap_or(0);       // 5; would be 0 if None
opt.unwrap_or_else(|| compute_default());   // lazy default — only called if None
opt.map(|x| x * 2);     // Some(10); maps the inner value if present, stays None otherwise
```

For LeetCode work:
- Use `match` or `if let` when both branches need different logic.
- Use `unwrap()` when you're certain the value is present (e.g., right after a `contains_key` check).
- Use `unwrap_or(default)` when you have a sensible fallback.
- Use `?` (the question-mark operator, more advanced) for propagating `None`/`Err` from inside functions that return `Option`/`Result`.

### A worked example

Here's a complete pattern you'll write often — count occurrences in a hashmap:

```rust
use std::collections::HashMap;

let mut counts: HashMap<i32, i32> = HashMap::new();
let nums = vec![1, 2, 2, 3, 3, 3];

for n in &nums {
  if let Some(c) = counts.get_mut(n) {
    *c += 1;                            // already in map — increment
  } else {
   counts.insert(*n, 1);               // not in map — start at 1
  }
}
```

`counts.get_mut(n)` returns `Option<&mut i32>` — `Some(mut_ref_to_count)` if `n` is a key, `None` otherwise. The `if let Some(c) = ...` matches the `Some` case and binds `c` to the mutable reference, letting us `*c += 1` to increment in place.

(The truly idiomatic way uses `.entry()`, but the above is the version that maps cleanly to the concepts you've learned so far.)

### `Result` is the same idea, with an error

Briefly, while we're here: `Result<T, E>` is `Option`'s cousin for fallible operations:

```rust
enum Result<T, E> {
    Ok(T),
    Err(E),
}
```

It works exactly like `Option`, but instead of "value or nothing," it's "value or error." All the same patterns apply: `match`, `if let Ok(v) = ...`, `unwrap()`, etc.

You'll use `Result` when something can fail with a meaningful reason ("file not found," "parse error"), and `Option` when something can simply be absent ("key not in map," "vector is empty"). The mental model is identical; only the second case carries information.

## Printing

Rust uses **macros** (functions whose names end in `!`) for printing. The `!` is a syntactic marker that tells you "this is a macro, not a regular function call." Macros can do things regular functions can't, like accept a variable number of arguments of different types — which is what makes printing convenient.

```rust
println!("Hello");
println!("x is {}, name is {}", x, name);   // {} is the placeholder
println!("x is {x}");                       // captures x from scope (Rust 2021+)
println!("{:?}", vec);                      // {:?} is "debug" format for collections
println!("{:#?}", vec);                     // {:#?} is "pretty debug" — multi-line
```

Format specifiers (similar to Python's f-strings or Java's `String.format`):

```rust
println!("{:.2}", pi);    // 3.14   — 2 decimal places
println!("{:>5}", 42);    // "   42" — right-aligned, width 5
println!("{:#x}", 255);   // 0xff   — hex with prefix
```

`{}` is for types that implement `Display` (intended for end users — strings, numbers, etc.). `{:?}` is for types that implement `Debug` (intended for developers — almost everything implements this). When in doubt, `{:?}` works for collections and most custom types.

For quick debugging there's `dbg!`:

```rust
let x = 5;
dbg!(x);    // prints: [src/main.rs:42] x = 5
```

`dbg!(expr)` prints both the source location, the expression text, and its value — similar to Python's self-documenting f-string `f"{x = }"`.

---

## Conditionals (and "expressions everywhere")

Standard if/else, no parentheses around the condition:

```rust
if x > 10 {
    println!("big");
} else if x > 5 {
    println!("medium");
} else {
    println!("small");
}
```

Here's the key Rust thing that's different from Java: **`if` is an expression, not a statement.** It produces a value, which means you can use it directly on the right side of `let`:

```rust
let label = if x % 2 == 0 { "even" } else { "odd" };
```

This replaces the ternary operator entirely (Rust doesn't have `? :`). Both branches must produce the same type.

Note the **lack of semicolons** inside `{ "even" }`. That's deliberate — in Rust, a block returns the value of its **last expression** if it has no trailing semicolon. With a semicolon, the block returns `()` (the unit type — Rust's "nothing"). This shows up everywhere:

```rust
let a = { 5 };          // a is 5
let b = { 5; };         // b is () — the trailing ; turned 5 into a statement
let c = {
    let x = 10;
    x + 1               // no semicolon — this is the block's value
};                      // c is 11
```

You'll get used to this. The mental model: **semicolon = "this is a statement, throw away its value"; no semicolon = "this is the value of the block."**

---

## Loops

Rust has three loop forms: `loop`, `while`, and `for`.

### `loop` — the infinite loop

`loop` is just an unconditional loop. It runs forever unless you `break`:

```rust
loop {
    println!("forever");
    break;            // ...unless you stop it
}
```

That alone isn't very interesting. The reason `loop` exists as a separate keyword (instead of just writing `while true`) is that **`loop` is an expression** — it can produce a value via `break`:

```rust
let result = loop {
    let guess = compute_something();
    if guess > 100 {
        break guess;        // exits the loop AND yields `guess` as the loop's value
    }
};
// result now holds whatever guess was when we broke out
```

#### Expressions vs statements — the bigger Rust pattern

Coming from Java, Python, or Go, you'll notice something unusual about Rust: **most things produce values.** `if`, `match`, `loop`, and plain `{}` blocks are all *expressions* — they evaluate to a value you can assign, return, or pass around. In the Java/Python/Go family, these are *statements* — they do something but don't produce a value.

This affects how you structure code. The pattern you're used to in other languages — declare a mutable variable, assign to it inside branches, read it later — is generally a code smell in Rust. The value usually comes straight out of the control flow.

### The `loop` + `break value` pattern

In Java, Python, and Go, `break` is pure control flow — it exits the loop and that's it. To capture a value, you need a mutable variable declared outside the loop:

```java
// Java
int result = -1;                       // sentinel or default
while (true) {
    int guess = computeSomething();
    if (guess > 100) {
        result = guess;                // assign first
        break;                         // then break
    }
}
// use result
```

```python
# Python — same shape
result = None
while True:
    guess = compute_something()
    if guess > 100:
        result = guess
        break
# use result
```

```go
// Go — same shape
var result int
for {
    guess := computeSomething()
    if guess > 100 {
        result = guess
        break
    }
}
// use result
```

In Rust, `break value` simultaneously exits the loop AND carries `value` out as the loop's value. Because `loop` is itself an expression, you assign the result directly:

```rust
let result = loop {
    let guess = compute_something();
    if guess > 100 {
        break guess;
    }
};
// use result
```

No mutable variable, no sentinel, no separate assignment. `result` is bound exactly once, and it's immutable.

### Why this matters beyond "less typing"

The Java/Python/Go pattern requires a sentinel value (`-1`, `null`, `None`, Go's zero value) before the loop runs. That value is meaningless — it's a placeholder until the real one arrives. If you forget to assign before breaking, you're stuck with the sentinel, and the compiler can't catch the bug.

In Rust, `result` doesn't exist until the loop produces it. There's no "before" state to get wrong. If you forget `break someValue` and just write `break`, the loop's type becomes `()` and the compiler will complain that your `let result =` is now bound to `()` — exactly when you want to know.

### `if` as an expression

You've already seen this:

```rust
let label = if x % 2 == 0 { "even" } else { "odd" };
```

`if` produces a value; assign it directly. The Java equivalent uses the ternary `? :`, which is really just "make `if` work as an expression for this one case." Rust skips the ternary entirely — it doesn't need a special syntax because regular `if` already works that way.

### `match` as an expression

`match` follows the same pattern (you'll use this a lot once you hit hashmaps and trees):

```rust
let description = match status {
    0 => "ready",
    1 => "running",
    2 => "done",
    _ => "unknown",
};
```

In Java you'd typically pre-declare a variable and assign in each `case`, or use the newer switch expression (Java 14+ added these specifically because the statement form was awkward). Rust's `match` was an expression from day one.

### Plain blocks are expressions too

Even bare `{}` blocks produce values — useful for scoping intermediate computation:

```rust
let area = {
    let width = 10;
    let height = 20;
    width * height       // no semicolon — this is the block's value
};
// width and height are out of scope here; only `area` survived
```

### How control-flow values get out: tail expression OR break/return

Two distinct mechanisms produce the value of a construct:

- **Blocks, `if`, `match`** → the value is the **tail expression** (last expression with no trailing semicolon).
- **`loop`** → the value is whatever you pass to **`break value`** (loops have no tail expression because they run forever until broken).

The semicolon-as-discard rule only governs the first case. `break value;` and `return value;` carry their values through the keyword itself — the trailing semicolon there is just a statement terminator and has no effect on the value.

```rust
// Tail expression — semicolon matters
let a = { 5 };          // a = 5  (no semicolon, 5 is the tail)
let b = { 5; };         // b = () (semicolon discarded the 5)

// break — semicolon doesn't matter
let c = loop { break 5; };   // c = 5
let d = loop { break 5 };    // c = 5 (semicolon optional after break)
```

### The takeaway

When reading or writing Rust, look for the construct that produces the value directly — usually an `if`, `match`, `loop`, or `{}` block. If you catch yourself reaching for "declare a mutable variable, assign in branches, read it later," pause and ask whether the value can flow straight out of the control flow instead. It usually can, and the result is shorter, immutable, and harder to get wrong.

This pattern feels foreign for the first week and then becomes the thing you miss most when switching back to Java.

This is useful when you have a "keep trying until..." pattern where the value you want is the thing that ended the loop. In other languages you'd hold a mutable variable outside the loop and assign to it before breaking. Rust lets you skip the mutable variable entirely.

For LeetCode array work you'll rarely need this. `loop` mostly appears in code that polls or retries.

### `while` — looping with a condition

Same as Java:

```rust
let mut i = 0;
while i < 5 {
    println!("{i}");
    i += 1;             // no ++ operator — use += 1
}
```

### `for` — iterating over a range or collection

`for` in Rust is **always** range-/iterator-based — there's no C-style `for (init; cond; post)` form.

Range loops:

```rust
for i in 0..5 {        // 0, 1, 2, 3, 4 (end-exclusive)
    println!("{i}");
}
for i in 0..=5 {       // 0, 1, 2, 3, 4, 5 (end-inclusive)
    println!("{i}");
}
```

Iterating over a collection (we'll explain `&` and "borrow" properly in the next section):

```rust
let arr = vec![10, 20, 30];
for v in &arr {                              // iterate values
    println!("{v}");
}
for (i, v) in arr.iter().enumerate() {       // index + value
    println!("{i}: {v}");
}
```

`break` and `continue` work as expected.

---

## Ownership and borrowing — the Rust thing

This is the part that feels alien coming from Java. It will take a couple of days to internalize. Don't skim — the rest of Rust makes much more sense once this clicks.

### The problem Rust is solving

In Java, you don't think about who "owns" an object. The garbage collector tracks references; when nothing points to an object, it gets cleaned up. The cost is runtime overhead and unpredictable pause times.

In C/C++, the programmer manually decides when memory is freed, which is fast but produces use-after-free bugs, double-frees, and data races.

Rust's idea: **enforce memory rules at compile time**, with no garbage collector and no manual `free()`. The compiler tracks, for every value, exactly when it's created and when it's destroyed — and it refuses to compile code that could lead to memory bugs.

### The three rules

1. **Every value has exactly one owner** — a single variable that's responsible for it.
2. **When the owner goes out of scope, the value is dropped** (memory freed automatically).
3. **You can lend out access** by giving someone a *reference* (`&value`), but with restrictions.

### What "owner" means concretely

```rust
let s1 = String::from("hello");    // s1 owns this String
let s2 = s1;                        // ownership MOVES from s1 to s2
println!("{}", s1);                 // ERROR: s1 is no longer valid
```

Unlike Java where `s2 = s1` would just copy a reference, in Rust the assignment **transfers ownership**. After the move, `s1` is no longer usable — the compiler tracks this and refuses to let you use `s1` afterward.

Why? Because if `s1` and `s2` were both owners, and both went out of scope, both would try to free the same memory — a double-free bug. Rust's solution: only one owner at a time.

(Side note: simple types like `i32`, `bool`, `f64`, `char` are different — they implement a trait called `Copy`, so assigning them copies the value rather than moving it. Most LeetCode problems work with `i32` and `Vec<i32>`, and only the `Vec` part has move semantics; the integers inside it copy freely.)

### Why "borrowing"?

Constantly moving ownership around would be exhausting. Most of the time, you just want to **let a function look at your data** without giving it ownership. That's borrowing.

A **reference** is created with `&`. Passing `&value` gives the receiver temporary read access without transferring ownership:

```rust
let s = String::from("hello");
let len = calculate_length(&s);     // pass a REFERENCE — s is still ours after
println!("{}: length {}", s, len);  // OK, s still valid

fn calculate_length(s: &String) -> usize {
    s.len()
    // s goes out of scope here, but it didn't own anything — just a reference
    // The original String back in main() is unaffected
}
```

The function `calculate_length` *borrows* the String. It can read it, but it doesn't own it, so when the function ends nothing gets freed. The original owner is unaffected.

For mutable access, use `&mut`:

```rust
fn add_world(s: &mut String) {
    s.push_str(", world");       // we can modify because we have &mut
}

let mut s = String::from("hello");
add_world(&mut s);               // pass a mutable reference
println!("{}", s);               // "hello, world"
```

### The borrowing rules (now in plain English)

At any point in time, for any value, you can have **either**:
- **Any number of read-only references (`&T`)** — like multiple readers of a shared book, or
- **Exactly one mutable reference (`&mut T`)** — like one writer with the book open and locked

But never both at the same time. You can't have a `&mut T` while any `&T` to the same value also exists.

This rule prevents an entire category of bugs. The classic example: imagine iterating over a list while another reference is mutating it (adding/removing elements). In Java this throws `ConcurrentModificationException` at runtime. In Rust it doesn't compile in the first place.

```rust
let mut v = vec![1, 2, 3];
let first = &v[0];           // immutable borrow
v.push(4);                   // ERROR: can't mutate while `first` borrows v
println!("{}", first);
```

The error you'll see (in friendly Rust compiler English):
> cannot borrow `v` as mutable because it is also borrowed as immutable

Once `first` is no longer used, the borrow ends and you can mutate again. The compiler is smart about this — it doesn't require you to manually drop references; it just tracks where they're last used.

### Why iteration uses `&`

When you write:

```rust
let arr = vec![10, 20, 30];
for v in &arr {
    println!("{v}");
}
```

You're saying "iterate, but **borrow** the vector — don't take ownership." Without the `&`, you'd be doing this:

```rust
let arr = vec![10, 20, 30];
for v in arr {                    // moves ownership of arr INTO the loop
    println!("{v}");
}
println!("{:?}", arr);            // ERROR: arr was moved, can't use it now
```

The `for ... in arr` form *consumes* `arr` — after the loop, `arr` is gone. Adding `&` (`for v in &arr`) borrows instead, leaving `arr` usable afterward. For LeetCode problems where you want to iterate and then keep using the vector, **always use `&`**.

There's also `&mut arr` if you need to modify each element during iteration:

```rust
let mut arr = vec![1, 2, 3];
for v in &mut arr {
    *v *= 2;             // the * dereferences — assign through the reference
}
// arr is now [2, 4, 6]
```

The `*v` is dereferencing — `v` is a `&mut i32`, and `*v` accesses the integer it points to. This is the only place in basic Rust code where you'll explicitly write `*` for dereferencing.

### What "consumes" means

You'll see this word in Rust contexts: a function or operation **consumes** a value when it takes ownership of it (without giving it back). After consumption, the original owner can't use the value anymore.

```rust
fn consume(s: String) {       // takes String by value → consumes it
    println!("{}", s);
}                              // s dropped here

let my_string = String::from("hi");
consume(my_string);
// my_string is now invalid — it was consumed
```

vs.

```rust
fn borrow(s: &String) {        // takes &String → just borrows
    println!("{}", s);
}

let my_string = String::from("hi");
borrow(&my_string);
println!("{}", my_string);     // OK — still ours
```

### The 30-second cheat sheet

| Want to... | Use... |
|---|---|
| Let a function read your data, keep it afterward | `fn f(x: &T)` and call as `f(&value)` |
| Let a function modify your data, keep it afterward | `fn f(x: &mut T)` and call as `f(&mut value)` |
| Give a function ownership (you don't need it back) | `fn f(x: T)` and call as `f(value)` |
| Iterate without consuming | `for v in &collection` |
| Iterate and mutate | `for v in &mut collection` and use `*v` |
| Iterate and consume | `for v in collection` |

For LeetCode you'll mostly use `&[i32]` for read-only access and `&mut Vec<i32>` for in-place modification. The signatures LeetCode gives you take `Vec<i32>` by value (consuming), which is fine because the test harness doesn't reuse the input.

### When the borrow checker fights you

In the first week you'll write code that "obviously works" and the compiler will refuse it. Common patterns and their fixes:

1. **"value used after move"** — you passed something to a function and tried to use it after. Fix: pass `&value` instead of `value`.

2. **"cannot borrow as mutable because also borrowed as immutable"** — you have a read borrow that's still alive when you tried to mutate. Fix: scope the read borrow tighter, or finish using it before the mutation.

3. **"cannot borrow as mutable more than once"** — you tried to take two `&mut` to the same thing. Usually the fix is to restructure so the two mutations don't overlap in time.

The compiler errors are unusually helpful — they often tell you exactly which line caused the problem and suggest the fix. Read them carefully; they're written like a colleague explaining the issue, not like Java's stack-trace dumps.

---

## Vec\<T\> — the array equivalent

`Vec<T>` is Rust's growable array — equivalent to Java's `ArrayList<T>` or Python's list. The `<T>` is a generic parameter (works for any element type).

```rust
let v = vec![1, 2, 3];                  // immutable vec literal
let mut v = vec![1, 2, 3];              // mutable
v.push(4);                              // [1, 2, 3, 4]
v.pop();                                // returns Option<T> → Some(4)
v.len();
v[0];                                   // panics if out of bounds
v.get(0);                               // returns Option<&T>, safe
let last = v[v.len() - 1];              // no negative indexing

let s = &v[1..3];                       // slice — gives you &[T]

// Initialize
let zeros = vec![0; 10];                // ten zeros: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
let mut buf: Vec<i32> = Vec::with_capacity(100);  // preallocate, len=0

// Sort
let mut v = vec![3, 1, 2];
v.sort();                               // ascending
v.sort_by(|a, b| b.cmp(a));             // descending — closure compares b to a
```

`vec![0; 10]` is the macro form of "ten zeros." `vec![0, 1, 2]` is the literal form with specific elements.

`Vec<T>` indexing requires `usize`:

```rust
let v = vec![10, 20, 30];
let i: i32 = 1;
let x = v[i as usize];      // cast required
```

Or, since `usize` is what indices natively are:

```rust
for i in 0..v.len() {       // i is usize because v.len() is usize
    println!("{}", v[i]);   // no cast needed
}
```

### Slices: `&[T]`

A **slice** is a borrowed view into a contiguous sequence — a `&[T]` is "a reference to some run of `T`s in memory." You'll see slices everywhere as function parameters because they're more flexible than `&Vec<T>`:

```rust
fn sum(nums: &[i32]) -> i32 {     // takes any contiguous i32 sequence
    let mut total = 0;
    for n in nums {
        total += n;
    }
    total
}

let v = vec![1, 2, 3];
sum(&v);             // a Vec auto-coerces to a slice
sum(&v[1..]);        // a sub-slice also works
```

Idiomatic Rust prefers `&[T]` parameters over `&Vec<T>` because the former accepts more inputs.

---

## HashMap and HashSet

In `std::collections`. Unlike `Vec`, these aren't in scope by default — you need to `use` them.

```rust
use std::collections::{HashMap, HashSet};

let mut m: HashMap<String, i32> = HashMap::new();
m.insert("a".to_string(), 1);
m.insert("b".to_string(), 2);

if let Some(&v) = m.get("a") {        // get returns Option<&V>
    println!("{v}");
}

m.contains_key("a");                   // true
m.remove("a");                         // returns Option<V>
m.len();

for (k, v) in &m {                     // borrow during iteration
    println!("{k}: {v}");
}

let mut seen: HashSet<i32> = HashSet::new();
seen.insert(5);
seen.contains(&5);                     // note the & — contains takes a reference
```

The `Option<T>` you keep seeing is Rust's replacement for `null`. We'll cover it more in the next section, but for now: `Option<T>` is either `Some(value)` or `None`, and Rust forces you to handle both cases. `m.get("a")` returns `Option<&i32>` because the key might not exist — there's no way to "accidentally null pointer" because the type system requires you to acknowledge the possibility.

---

## Option and Result — Rust's "no nulls" approach

Rust has no `null`. Instead it has two enum types:

```rust
enum Option<T> {
    Some(T),
    None,
}

enum Result<T, E> {
    Ok(T),
    Err(E),
}
```

`Option<T>` represents "a value that might or might not be there." `Result<T, E>` represents "a computation that might succeed with `T` or fail with `E`."

You unwrap them with `match`, `if let`, or convenience methods:

```rust
let m: HashMap<&str, i32> = HashMap::new();

// Verbose form — match
match m.get("a") {
    Some(&v) => println!("found {v}"),
    None => println!("missing"),
}

// Lighter form — if let (matches one case, ignores the other)
if let Some(&v) = m.get("a") {
    println!("found {v}");
}

// Convenience methods
let v = m.get("a").unwrap();           // panics if None — only when sure!
let v = m.get("a").unwrap_or(&0);      // default if None
let v = m.get("a").copied().unwrap_or(0);  // dereference + default
```

`.unwrap()` is fine in LeetCode practice when you know the value is present. In real code, `.unwrap()` is a code smell — it panics if you're wrong, crashing the program.

---

## Functions

Functions use `fn`. Parameter types come **after** the names (like Go), and the return type comes after `->`:

```rust
fn add(a: i32, b: i32) -> i32 {
    a + b           // no semicolon — this is the return value
}
```

The last expression in the body, with no semicolon, is the return value. You *can* write `return a + b;` explicitly, but it's not idiomatic except for early returns:

```rust
fn abs(x: i32) -> i32 {
    if x < 0 {
        return -x;       // early return — explicit `return` needed
    }
    x                    // last expression — no semicolon
}
```

Functions returning nothing have no `->` at all (or you can write `-> ()` explicitly):

```rust
fn greet(name: &str) {
    println!("Hello, {name}");
}
```

### Two Sum, fully annotated

```rust
use std::collections::HashMap;

fn two_sum(nums: Vec<i32>, target: i32) -> Vec<i32> {
    // Map from "value we've seen" → "the index where we saw it"
    let mut seen: HashMap<i32, i32> = HashMap::new();

    // .iter().enumerate() gives us (index, &value) pairs
    // We use `&n` in the pattern to dereference into n: i32
    for (i, &n) in nums.iter().enumerate() {
        let complement = target - n;

        // Look up the complement; if found, we have our pair
        if let Some(&j) = seen.get(&complement) {
            return vec![j, i as i32];     // i is usize; cast to i32 to match return type
        }

        seen.insert(n, i as i32);
    }

    vec![]      // not found — return empty
}
```

Things worth noticing:
- `mut` on `seen` because we'll be inserting into it.
- `&n` in the for-loop pattern dereferences the `&i32` that iteration yields, giving us a plain `i32`.
- `i as i32` because `enumerate()` produces `usize` indices, but we want `i32` in the return.
- `if let Some(&j) = ...` is the lighter version of `match` for Option.
- The function doesn't need a `return` keyword — `vec![]` at the end is the return value.

---

## Strings: `&str` vs `String`

Two string types, and the distinction matters:

- **`&str`** ("string slice") — a borrowed, immutable view of UTF-8 text. String literals like `"hello"` are `&str`.
- **`String`** — an owned, growable, heap-allocated string. Like Java's `StringBuilder` you can grow and mutate.

```rust
let s1: &str = "hello";              // string literal, borrowed
let s2: String = String::from("hi"); // owned
let s3: String = "world".to_string();// also owned, alternative syntax

// Convert String → &str (cheap, no allocation):
fn print(s: &str) { println!("{s}"); }
print(&s2);                           // &String coerces to &str
print(s1);
```

For function parameters, prefer `&str` — it accepts both literals and `&String`. Use `String` when you need to own and mutate.

LeetCode problems usually give you `String` parameters and ask for `String` return values. Convert with `.to_string()` or `String::from()`.

---

## Gotchas coming from Java (expanded)

### Variables are immutable unless `mut`
The compiler tells you exactly where you tried to mutate something you shouldn't have. Add `mut` if the mutation is intentional; otherwise rethink whether you really need to mutate.

### Indices must be `usize`
LeetCode hands you `Vec<i32>` and `i32` parameters, but `len()` returns `usize` and indexing requires `usize`. You'll cast often. After a few problems, `as usize` and `as i32` become muscle memory.

### `Vec<i32>` parameters consume the vec
A function taking `Vec<i32>` takes ownership. The caller can't use it afterward. LeetCode signatures do this because the test harness doesn't reuse inputs, so it's fine — but if you find yourself wanting to pass the same vec to multiple functions, take `&Vec<i32>` or (better) `&[i32]`.

### `Option<T>` replaces null
`Option` is a real type with two cases: `Some(value)` or `None`. The compiler forces you to handle both, which eliminates null-pointer bugs entirely. `.unwrap()` extracts the value but panics on None — only use when you're certain.

### `if let Some(x) = ...` is the lighter pattern match
For pulling values out of `Option` or any other enum, when you only care about one case, `if let` is shorter than `match`.

### Semicolons control whether something is an expression or a statement
The `5` vs `5;` distinction matters at the end of a block — without a semicolon, the value is returned; with one, it's discarded and the block returns `()`. This is where most "expected `i32`, found `()`" errors come from.

### The compiler is your tutor
Rust's error messages are unusually clear. They often tell you exactly which line is wrong, what they expected, what they got, and how to fix it. When something doesn't compile, read the message — don't paste it into an LLM until you've at least tried to follow what it's saying. The compiler is teaching you the language.
