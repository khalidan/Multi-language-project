# Go Primer (Revised)

## Setup and project structure

Go has a few concepts that look similar to Java but work differently. Let's clear those up first.

### `package` is not a folder

In Java, `package com.example.foo` requires a folder structure `com/example/foo/`. **In Go, the package declaration just labels the file** — it's a name that ties together all files in the same directory. You can put your file anywhere; you don't need a `main/` folder.

The rule is simpler than Java's:
- **All `.go` files in the same directory must share the same package name.**
- The directory name is conventional but not enforced (your folder can be `arrays/` and the package can be `main` — Go won't care).

### `package main` is special

Go has two kinds of packages:
- **`package main`** — this produces an **executable** program. It must contain a `func main()` which is the entry point, exactly like Java's `public static void main`.
- **Any other package name** (like `package utils` or `package mathx`) — this is a **library**. It cannot be run on its own; it can only be imported by other code.

So when I said "each runnable file starts with `package main`", I meant: any file you want to actually execute needs that declaration. For LeetCode-style scratch work where you're running solutions directly, every file gets `package main` and a `func main()`.

```go
// solution.go — sitting in any folder you want
package main

import "fmt"

func main() {
	fmt.Println("hello")
}
```

### `go run` vs `go build`

You do **not** have to build before running. Two options:

- **`go run solution.go`** — compiles to a temporary binary, runs it immediately, then deletes the binary. This is what you'll use 99% of the time during practice. It feels like running a script even though Go is compiled.
- **`go build solution.go`** — compiles to a binary file (`solution` or `solution.exe`) sitting in the current directory, but doesn't run it. You'd then run `./solution` separately.

For LeetCode work, `go run solution.go` is all you need. Use `go build` later when you ship something real.

If your folder has multiple `.go` files that all belong to `package main`, use `go run .` (the dot means "everything in the current directory") so Go compiles them together.

### Why are unused imports and variables compile errors?

This is a deliberate language design decision, not a bug. The Go team's reasoning is twofold:

1. **Unused imports slow down compilation** in large codebases. Go is obsessive about fast compile times.
2. **Unused code is usually a mistake** — either you forgot to use it, or you forgot to remove it after refactoring. Other languages emit warnings, but warnings get ignored. Go's view: turn the warning into an error and the problem goes away.

In practice this trips you up exactly once when you're commenting out code to debug something:

```go
import "fmt"
import "strings"   // unused → compile error

func main() {
x := 5         // declared but not used → compile error
// fmt.Println(x)
}
```

Your IDE (GoLand) automatically strips unused imports on save, which makes this a non-issue. For unused variables during debugging, the workaround is the **blank identifier** `_`:

```go
_ = x  // tells Go "yes I know x is unused, shut up"
```

You'll also see `_` used to discard return values you don't care about, which we'll see in functions below.

---

## Variables and types

Go is **statically typed** like Java — every variable has a fixed type known at compile time. But Go has **type inference**, so you usually don't have to write the type out.

There are three ways to declare a variable, and the difference matters:

```go
var x int = 5    // explicit type and value — verbose, rarely used
var y = 5        // type inferred from value (int) — works at any scope
z := 5           // short form — only works inside functions
```

The `:=` operator is **declaration plus assignment**. It can only be used inside functions because at the package level (outside any function), Go needs the explicit `var` keyword to distinguish declarations from accidental statements. For LeetCode-style code, you'll use `:=` almost exclusively.

Reassignment uses plain `=` (no `:`):

```go
z := 5
z = 6     // reassign — fine
z := 7    // error: z is already declared
```

Common types:

```go
// Integers: int, int8, int16, int32, int64, uint, uint8, uint16, uint32, uint64
// Floats:   float32, float64
// Other:    string, bool, byte (alias for uint8), rune (alias for int32, used for chars)

// `int` is platform-dependent (64 bits on modern machines). Use it unless you need a specific size.
```

**Zero values:** Every type has a default "zero value." Declared but unassigned variables get this value automatically — there is no `null`/`undefined` for primitives.

```go
var a int       // a == 0
var b string    // b == ""
var c bool      // c == false
var d []int     // d == nil (slices, maps, pointers, and interfaces zero to nil)
```

Constants use `const`:

```go
const Pi = 3.14
const MaxSize = 100
```

---

## Printing

The `fmt` package handles formatted I/O. The two functions you'll use most:

```go
import "fmt"

fmt.Println("Hello", x)              // prints arguments separated by spaces, adds newline
fmt.Printf("x is %d, name is %s\n", x, name)   // C-style format string, no automatic newline
```

Common format verbs:

```go
%d   // decimal integer
%s   // string
%f   // float (use %.2f for 2 decimal places)
%t   // bool
%v   // "default" format — works for ANY type, including slices and maps
%+v  // like %v but includes struct field names
%T   // prints the type itself, useful for debugging
```

`%v` is the workhorse. When in doubt, use it:

```go
arr := []int{1, 2, 3}
fmt.Printf("%v\n", arr)    // [1 2 3]
fmt.Printf("%T\n", arr)    // []int
```

---

## Conditionals

Standard if/else, with one quirk: **no parentheses around the condition, but braces are mandatory** (even for single-line bodies).

```go
if x > 10 {
fmt.Println("big")
} else if x > 5 {
fmt.Println("medium")
} else {
fmt.Println("small")
}
```

There is **no ternary operator** in Go. The team intentionally left it out — they argue if/else is clear enough. So you write the full thing:

```go
var label string
if x % 2 == 0 {
label = "even"
} else {
label = "odd"
}
```

### Statement-scoped if

This is the idiom you asked about. Go lets you put a **short statement before the condition**, separated by a semicolon. Variables declared in that statement are scoped to the entire if/else chain — they exist inside the if and else blocks but not after.

The general shape:

```go
if <statement>; <condition> {
// ...
}
```

The most common use is checking map lookups. Map access in Go can return two values: the value, and a boolean saying "was this key actually present?" That second return is essential because Go gives you the zero value for missing keys, so you can't tell "key missing" from "key present with zero value" by the value alone.

```go
m := map[string]int{"alice": 30, "bob": 25}

// Without statement-scoped if (verbose):
v, ok := m["alice"]
if ok {
fmt.Println("found:", v)
}
// v and ok are still in scope here, polluting the rest of the function

// With statement-scoped if (idiomatic):
if v, ok := m["alice"]; ok {
fmt.Println("found:", v)
}
// v and ok are gone — they only existed inside the if block
```

Read it as: "**run this statement, then** if the condition is true, enter the block." The `v, ok := m["alice"]` runs first, and `ok` is the condition being tested.

You'll see this pattern constantly in Go code, especially with errors:

```go
if err := doSomething(); err != nil {
return err
}
// err is out of scope here — clean
```

The point is to keep the variable's lifetime tight — exactly as long as you need it.

---

## Loops

Go has **only one loop keyword: `for`**. There is no `while`, no `do-while`, no `foreach`. The `for` keyword shape-shifts to cover all of those.

### C-style for loop (init; condition; post)

Same as Java:

```go
for i := 0; i < 5; i++ {
fmt.Println(i)
}
```

### While-style: drop the init and post

```go
i := 0
for i < 5 {       // looks like `while (i < 5)` in Java
i++
}
```

### Infinite loop: drop the condition entirely

```go
for {             // looks like `while (true)` in Java
if done {
break
}
}
```

### Range loop (the foreach equivalent)

`range` walks over a slice, array, map, string, or channel. It returns **two values per iteration**, and what those mean depends on the thing you're ranging over:

```go
arr := []int{10, 20, 30}

// Slice/array: range returns (index, value)
for i, v := range arr {
fmt.Println(i, v)        // 0 10 / 1 20 / 2 30
}

// Just want the value? Use _ to discard the index:
for _, v := range arr {
fmt.Println(v)
}

// Just want the index? Drop the second variable entirely:
for i := range arr {
fmt.Println(i)
}
```

For a map, range returns `(key, value)`:

```go
m := map[string]int{"a": 1, "b": 2}
for key, value := range m {
fmt.Println(key, value)
}
```

`break` and `continue` work as you'd expect.

---

## Functions

Function definition order is: `func name(parameters) returnType`. Parameter and return types come **after** the names, which feels backwards from Java at first.

```go
// func <name>(<param> <type>, <param> <type>) <returnType> { ... }
func add(a int, b int) int {
return a + b
}
```

When consecutive parameters share a type, you can declare the type once at the end:

```go
func add(a, b int) int {     // both a and b are int
return a + b
}
```

A function with no return value omits the return type entirely:

```go
func greet(name string) {
fmt.Println("Hello,", name)
}
```

### Multiple return values

This is where Go diverges most from Java. Functions can return more than one value, and this is genuinely common — not a workaround for missing tuples but the standard way Go handles errors and "lookup with absence."

To return multiple values, wrap the return types in parentheses:

```go
func divmod(a, b int) (int, int) {
return a / b, a % b
}
```

To call and capture both:

```go
q, r := divmod(10, 3)
fmt.Println(q, r)             // 3 1
```

If you only want one of them, use the blank identifier `_` to discard the rest:

```go
q, _ := divmod(10, 3)         // I don't care about the remainder
```

The most important convention: **the last return value is conventionally an error** (or an "ok" boolean). Go has no exceptions — functions that can fail return the failure as a value, and the caller is expected to check it.

```go
func parsePositive(s string) (int, error) {
n, err := strconv.Atoi(s)
if err != nil {
return 0, err           // propagate the error
}
if n < 0 {
return 0, fmt.Errorf("negative: %d", n)
}
return n, nil               // nil error means success
}

// Caller:
n, err := parsePositive("42")
if err != nil {
// handle error
}
// use n
```

You'll see `if err != nil { return err }` so often that it becomes background music.

### Two Sum in Go, fully annotated

```go
func twoSum(nums []int, target int) []int {
seen := make(map[int]int)            // map from value → index

for i, n := range nums {             // for each (index, value)
if j, ok := seen[target-n]; ok { // statement-scoped if + map lookup
return []int{j, i}           // found a pair
}
seen[n] = i                      // remember this number's index
}
return []int{}                       // nothing found
}
```

---

## Slices (the "array" you'll use)

Go has two related concepts that confuse newcomers: **arrays** and **slices**. Quick distinction:

- **Array** (`[5]int`) — fixed size, size is part of the type. Rare in practice.
- **Slice** (`[]int`) — dynamic, growable, the everyday tool. **Use this.**

For LeetCode work, treat "array" and "slice" as the same thing and always use slices.

### Creating slices

```go
arr := []int{1, 2, 3}                 // slice literal

zeros := make([]int, 10)              // length 10, all zero
buf   := make([]int, 0, 100)          // length 0, capacity 100 (preallocated)
```

`make([]int, length, capacity)` lets you preallocate underlying space. If you know you'll grow a slice to ~100 elements, `make([]int, 0, 100)` avoids repeated reallocations as you append.

### Indexing and length

```go
arr[0]            // first
arr[len(arr)-1]   // last (no negative indexing — `arr[-1]` is a compile error)
len(arr)          // length
cap(arr)          // capacity (length of underlying array)
```

### Slicing

`arr[low:high]` produces a new slice header pointing into the same underlying array, covering elements at indices `low` to `high-1`:

```go
arr := []int{10, 20, 30, 40, 50}
arr[1:3]          // [20, 30]
arr[:3]           // [10, 20, 30]    — from start
arr[2:]           // [30, 40, 50]    — to end
```

**Important:** the slice you get **shares memory** with the original. If you write to `arr[1:3]`, you're writing to the original `arr`. This is fast (no copy) but a footgun if you don't expect it. To get an independent copy:

```go
copied := make([]int, len(arr))
copy(copied, arr)
```

### Append (and why you must reassign)

```go
arr = append(arr, 4)            // append element
arr = append(arr, 5, 6, 7)      // append multiple
arr = append(arr, other...)     // append another slice (note the ...)
```

`append` may return a slice with a different underlying array than what you passed in (if it had to grow). So **you must always reassign the result**. This trips up everyone:

```go
append(arr, 4)        // looks fine, but arr is unchanged if no reallocation needed
arr = append(arr, 4)  // correct
```

### 2D slices

Go has no built-in 2D type. Build a slice of slices:

```go
grid := make([][]int, 4)              // 4 rows
for i := range grid {
grid[i] = make([]int, 3)          // each row is 3 wide
}
// Now grid is 4×3, all zeros
```

### Sorting

```go
import "sort"

sort.Ints(arr)                                       // ascending
sort.Sort(sort.Reverse(sort.IntSlice(arr)))          // descending — verbose
sort.Slice(arr, func(i, j int) bool {                // custom — descending
return arr[i] > arr[j]
})
```

`sort.Slice` is the general-purpose tool: pass a less-than function that takes two indices and returns whether the element at `i` should come before the one at `j`.

---

## Maps

`map[KeyType]ValueType`. Hash-based, O(1) average lookup/insert/delete.

```go
m := make(map[string]int)              // empty map
m := map[string]int{"a": 1, "b": 2}    // map literal

m["a"] = 1                             // set / overwrite
v := m["a"]                            // get → 1
v := m["missing"]                      // get → 0 (the zero value of int!)
```

### Detecting missing keys

The plain lookup form returns the zero value if the key is missing, so you can't distinguish "key not there" from "key present, value is 0." Use the **two-value form** (which we already saw with statement-scoped if):

```go
v, ok := m["alice"]
// ok is true if the key was present, false otherwise
```

### Other operations

```go
delete(m, "alice")                     // remove a key (no-op if not present)
len(m)                                 // number of entries

for key, value := range m {            // iteration order is randomized!
fmt.Println(key, value)
}
```

Map iteration order is **deliberately randomized** between runs to prevent code from accidentally depending on it. If you need ordered iteration, collect the keys into a slice and sort it.

### Sets

Go has no built-in set type. Convention is to use a map with empty struct values:

```go
seen := make(map[int]struct{})         // empty struct uses zero memory
seen[5] = struct{}{}                   // "add 5"
_, exists := seen[5]                   // membership check

// Many people use map[int]bool instead — slightly less memory-efficient
// but more readable. Either is fine.
seen2 := make(map[int]bool)
seen2[5] = true
if seen2[5] { /* ... */ }
```

For LeetCode work I'd say go with `map[int]bool` — clearer, and the memory difference is irrelevant at LeetCode scale. The `struct{}` form is explained in detail in the next section.

---

## Structs, methods, and interfaces

This section covers Go's type system: how you define data shapes, attach behavior to them, and express abstractions over types. The model is different enough from Java that it's worth a dedicated walkthrough.

### Structs — composite data

A **struct** is what you'd call a class-without-methods in Java — a composite type with named fields. It's pure data.

```go
type Point struct {
    X, Y int
}

p := Point{X: 3, Y: 4}
fmt.Println(p.X)              // 3
```

Note the field declaration uses the same `name type` ordering as variables, and consecutive same-typed fields can share the type name (`X, Y int`).

A few struct creation patterns:

```go
p := Point{X: 3, Y: 4}        // named fields — preferred, order-independent
p := Point{3, 4}              // positional — fragile if you ever add a field
p := Point{}                  // all zero values: Point{X: 0, Y: 0}
p := &Point{X: 3, Y: 4}       // pointer to a heap-allocated Point
```

Anonymous structs exist too — useful for one-off groupings (you'll see them in the test runner template):

```go
cases := []struct {
    input    int
    expected int
}{
    {input: 1, expected: 2},
    {input: 5, expected: 10},
}
```

### Methods — defined outside the struct

Here's where Go diverges sharply from Java. **Methods are not defined inside the struct body.** The struct only contains fields. Methods are separate top-level declarations attached to a type via something called a **receiver**.

```go
type Point struct {
    X, Y int
}

// This is a method on Point — note it's outside the struct definition.
func (p Point) String() string {
    return fmt.Sprintf("(%d, %d)", p.X, p.Y)
}
```

Break apart the syntax:

- `func` — defining a function
- `(p Point)` — **the receiver.** This is what makes the function a method on `Point`. Inside the body, the receiver instance is referred to as `p`. It's like Java's implicit `this`, except you name it explicitly and choose the variable name.
- `String()` — the method name
- `string` — the return type
- `{ ... }` — body. `p` refers to the Point instance the method was called on.

Calling looks exactly like Java:

```go
pt := Point{X: 3, Y: 4}
fmt.Println(pt.String())      // "(3, 4)"
```

Go matches `pt.String()` to the function whose receiver type is `Point`. The receiver is what binds the method to the type. As far as Go's type system is concerned, `String()` **is** a method of `Point` — the syntactic separation is just a different way of writing it down.

The only rule: **methods must be defined in the same package as the type.** You can't add methods to types from other packages — Go forbids that to keep type ownership clear.

### Why methods live outside structs

Two reasons:

**1. It separates data from behavior.** Struct definitions stay small and just describe data shape. Methods can be spread across whatever files in the package make organizational sense (e.g., all formatting methods in `format.go`, all comparison methods in `compare.go`). In Java, everything has to live in one class file.

**2. It works uniformly for any type, not just structs.** You can attach methods to *any* type you define, including aliases for primitives:

```go
type Celsius float64

func (c Celsius) Fahrenheit() Celsius {
    return c*9/5 + 32
}

t := Celsius(100)
fmt.Println(t.Fahrenheit())   // 212
```

You couldn't do that in Java — primitives can't have methods, and you'd need a wrapper class. Go's receiver model treats every type uniformly.

### Pointer receivers vs value receivers

The receiver can be a value or a pointer, and the difference matters when you want to **modify** the receiver:

```go
type Counter struct{ n int }

func (c Counter)  IncBroken() { c.n++ }    // c is a COPY — original unchanged
func (c *Counter) Inc()       { c.n++ }    // c points to the original — modifies it

cnt := Counter{n: 0}
cnt.IncBroken()
fmt.Println(cnt.n)            // 0 — bug!
cnt.Inc()
fmt.Println(cnt.n)            // 1
```

The convention:
- Use a **pointer receiver** if the method modifies the receiver, or if the struct is large (avoiding the copy).
- Use a **value receiver** for small immutable types like `Point`.
- For consistency, if any method on a type uses a pointer receiver, all of them usually should.

You don't need to call differently — `cnt.Inc()` works whether the receiver is `Counter` or `*Counter`. Go inserts the `&` automatically when needed.

### Interfaces — structural typing

An **interface** in Go is a set of method signatures that a type must implement. Same idea as Java interfaces, with one critical difference: **implementation is implicit**. A type satisfies an interface just by having the right methods — there's no `implements` keyword.

```go
type Stringer interface {
    String() string         // any type with a String() string method satisfies me
}
```

Given this interface and our `Point` from earlier:

```go
type Point struct{ X, Y int }

func (p Point) String() string {
    return fmt.Sprintf("(%d, %d)", p.X, p.Y)
}
```

`Point` automatically satisfies `Stringer`. Go just checks: "Does `Point` have a method `String()` returning `string`?" Yes → `Point` satisfies `Stringer`. No declaration of intent, no `implements` keyword.

This is called **structural typing** (or "duck typing for types" — if it has the methods, it is the interface). Java uses **nominal typing** — you must explicitly write `class Point implements Stringer` for the relationship to hold, even if `Point` already has the right methods.

In practice this means:

```go
func printIt(s Stringer) {
    fmt.Println(s.String())
}

printIt(Point{X: 1, Y: 2})    // works — Point satisfies Stringer
```

Anything passing through a `Stringer` parameter just needs the method. The author of `Point` doesn't have to know about `Stringer` for this to work — and the author of `Stringer` doesn't have to know about `Point`. Interfaces are typically defined where they're consumed, not where the satisfying types are defined.

### `struct{}` — the empty struct

Go lets you have a struct with **zero fields**:

```go
type Empty struct{}     // a named empty struct
var e struct{}          // an anonymous empty struct value
```

`struct{}` literally means "a struct type with no fields." And `struct{}{}` (note the second pair of braces) means "a value of that type" — it's the standard struct instantiation syntax, applied to the empty struct definition. The first `{}` is the type, the second `{}` is the empty initializer:

```go
var e struct{} = struct{}{}    // declare a variable of type struct{}, assign empty value
```

The double-brace `struct{}{}` shape looks like a typo the first time. It isn't.

**Why does this exist?** An empty struct uses **zero bytes of memory**. Not "almost zero" — literally zero. The Go compiler knows there's nothing to store, so it allocates nothing. This makes it the canonical way to express "I need a value here, but I don't care what it is."

The two main uses:

**1. Sets via maps.** As shown in the Maps section — when faking a set with a map, the keys carry the meaning and the values are dead weight. `map[int]struct{}` wastes nothing per entry; `map[int]bool` wastes a byte. For LeetCode scale this doesn't matter, but in idiomatic Go libraries the `struct{}` form is common.

```go
seen := make(map[int]struct{})
seen[5] = struct{}{}                  // add 5 to the set
if _, ok := seen[5]; ok { /* ... */ } // membership check
```

**2. Signals on channels** (you won't use this for arrays, but worth knowing it exists). When goroutines need to signal "I'm done" without sending data, a `chan struct{}` is idiomatic — the only message is the act of sending.

When you see `struct{}{}` in code, parse it as `<type>{<initializer>}`, where both happen to be empty.

### `interface{}` — Go's `Object`

Recall that an interface is a set of method requirements. Now consider: what about the **empty** set of method requirements?

```go
interface{}    // requires zero methods
```

Since this interface requires no methods, **every type satisfies it**. Every type — `int`, `string`, your custom structs, slices, maps — all of them trivially have "at least zero methods." So `interface{}` is Go's universal type, roughly equivalent to Java's `Object`:

```go
var x interface{} = 42         // an int, held as interface{}
x = "hello"                    // now a string
x = []int{1, 2, 3}             // now a slice
```

Since Go 1.18, there's an alias called `any` that means exactly the same thing. New code uses `any`; older code uses `interface{}`. They're interchangeable:

```go
var x any = 42                  // identical to var x interface{} = 42
```

**What can you do with an `any` value?** Almost nothing directly — that's the catch. The compiler only knows it satisfies the empty interface, so you can't call methods on it or do arithmetic with it:

```go
var x any = 42
y := x + 1                      // compile error — Go doesn't know x is an int
```

To use the underlying value, you need to **assert its type**:

```go
n := x.(int)                    // type assertion — "trust me, x is an int"
fmt.Println(n + 1)              // 43 — but PANICS if x isn't actually an int

// Safer two-value form (same shape as map lookups):
if n, ok := x.(int); ok {
    fmt.Println(n + 1)
} else {
    fmt.Println("x wasn't an int")
}
```

Use the two-value form unless you're 100% sure of the type.

For checking against multiple possible types, there's a **type switch**:

```go
switch v := x.(type) {
case int:
    fmt.Println("int:", v + 1)
case string:
    fmt.Println("string:", len(v))
case []int:
    fmt.Println("slice of length", len(v))
default:
    fmt.Println("something else")
}
```

The `.(type)` syntax only works inside a `switch`. Inside each case, `v` automatically has the matched type — no further assertion needed.

**When do you actually use `any`?** In modern Go, less than you'd think. Before generics (pre-1.18), `any` was the only way to write "container of unknown type" — that's why old code is full of it. Now you'd use generics for that.

You'll still encounter `any` in three places:
- **`fmt.Println` and friends** — they take `...any` because they accept anything printable.
- **JSON decoding** into unknown shapes — `json.Unmarshal` into `map[string]any` when you don't know the schema.
- **Older Go libraries** that predate generics.

For LeetCode array problems, you basically won't need `any`. Use concrete types — `[]int`, `map[int]int`, etc.

### Summary: `struct{}` vs `interface{}`

The names look similar but they solve different problems:

- **`struct{}`** is a type with **no fields and zero size**. It's a placeholder value — "I need a value here but it has no content." You see it as the value type in `map[T]struct{}` for sets.
- **`interface{}` (or `any`)** is a type with **no method requirements**. It's a universal box — "I need a value here and it could be any type." You see it in functions like `fmt.Println` that accept anything.

One is "value with no content," the other is "container that fits any value."

---

## Gotchas coming from Java (expanded)

### No while, no do-while, no ternary

Go has only `for` for looping (which covers all forms — see Loops above) and only if/else for branching. It's a small adjustment after Java; the language is intentionally minimal here.

### `++` is a statement, not an expression

In Java you can write `arr[i++] = x`. In Go, `i++` is a complete statement on its own line — it doesn't produce a value:

```go
i++                  // OK
arr[i++] = x         // compile error
i = i + 1            // also OK
```

You also cannot use `++i` (pre-increment). Only `i++` and `i--` exist, and only as standalone statements.

### `append` may return a different slice — always reassign

This is worth repeating because it's the #1 source of "why is my slice empty" bugs:

```go
arr = append(arr, x)      // always assign the result back
```

If the underlying array has capacity, `append` reuses it and returns a slice with the same backing storage. If not, it allocates a new larger array, copies the data, and returns a slice pointing to that new array — leaving the original `arr` pointing to the old, smaller array. Always reassigning makes both cases safe.

### Slices share their backing array

Slicing doesn't copy. `b := a[1:3]` gives you a window into `a`, and writes through `b` change `a`. This is fast but surprising:

```go
a := []int{1, 2, 3, 4, 5}
b := a[1:3]              // b is [2, 3], pointing into a
b[0] = 99
fmt.Println(a)           // [1, 99, 3, 4, 5] — a was modified
```

If you need independence, `copy()` into a new slice (see Slices above).

### Capitalization controls visibility

In Go, the **first letter of a name** determines whether it's exported (visible outside the package):

```go
func MyFunction() {}    // exported (capital M) — callable from other packages
func myFunction() {}    // unexported (lowercase m) — only callable from within this package
```

This applies to function names, type names, struct field names, variable names, and constants. It replaces Java's `public`/`private` keywords with a naming convention. It won't matter in single-file scratch work, but the moment you split code across files or packages, lowercase = "package private."

### Errors are values, not exceptions

Go has no `try`/`catch`. Functions that can fail return an `error` as their last return value, and the caller checks it:

```go
result, err := doThing()
if err != nil {
    return err          // propagate up
}
// use result
```

It feels verbose at first, but it forces you to think about every failure point exactly where it happens — which is the entire point.

### No generics in old Go, basic generics in modern Go

Go 1.18 (March 2022) added generics. Before that, you'd see a lot of `interface{}` and type assertions (see the Structs/Interfaces section above for what those are and why). Modern Go has type parameters that look like `func Map[T, U any](s []T, f func(T) U) []U`. For LeetCode-style work you almost never need them — just use concrete types like `[]int`.
