## Python Primer

### Variables and types

Python is **dynamically typed** — you don't declare a type, and a variable can be reassigned to any other type at any time. The interpreter figures out the type from the value you assign. There's no `int x;` declaration step like in Java; assignment creates the variable.

```python
x = 5              # int, dynamically typed
y: int = 5         # optional type hint
name = "Alice"     # str
pi = 3.14          # float
done = True        # bool (note the capitalization — True/False, not true/false)
nothing = None     # like Java's null
```

About type hints: the `: int` annotation is **purely for humans and tools** (your IDE, linters like `mypy`). Python itself ignores them at runtime — you can pass a string to a function annotated as taking an `int` and Python won't complain until something actually breaks. Use them for clarity, not for safety.

There's also no `final` / `const` keyword. Convention is to use ALL_CAPS names for things you intend to be constants:
```python
MAX_SIZE = 100   # convention says "don't reassign me", but Python won't stop you
```

### Printing and f-strings

`print()` adds a newline by default. F-strings (formatted string literals) are the modern way to interpolate values — prefix the string with `f` and put expressions inside `{}`:

```python
print("Hello")
print(f"x is {x}, name is {name}")     # any expression works inside the braces
print(f"x doubled is {x * 2}")          # arithmetic is fine
print(f"first letter: {name[0]}")       # method calls and indexing work too
```

The trick I used earlier — `f"{x + 1 = }"` — is the **self-documenting f-string** (added in Python 3.8). When you put `=` after an expression inside the braces, Python prints both **the expression as text** and **its evaluated result**:

```python
x = 5
print(f"{x + 1 = }")        # outputs:  x + 1 = 6
print(f"{name.upper() = }") # outputs:  name.upper() = 'ALICE'
```

This is incredibly useful for debugging — instead of writing `print("x + 1 =", x + 1)`, the `=` form does it for you, and the expression text matches what you typed exactly. You'll see this all over Python code from version 3.8 onward.

Format specifiers go after a colon, similar to Java's `String.format`:
```python
print(f"{pi:.2f}")          # 3.14   — 2 decimal places
print(f"{42:>5}")           # "   42" — right-aligned, width 5
print(f"{255:#x}")          # 0xff   — hex with prefix
```

### Conditionals

Python uses indentation (4 spaces by convention) to define blocks — there are no curly braces. The colon at the end of the `if` line means "block follows":

```python
if x > 10:
    print("big")
elif x > 5:    # short for "else if"
    print("medium")
else:
    print("small")
```

There's no traditional ternary. Instead, Python has a "conditional expression" that reads in English order — `value_if_true if condition else value_if_false`:

```python
label = "even" if x % 2 == 0 else "odd"
# Java equivalent: String label = (x % 2 == 0) ? "even" : "odd";
```

Truthiness: empty collections (`[]`, `{}`, `""`), `0`, and `None` are all falsy. So `if arr:` is the idiomatic way to check "is this list non-empty", rather than `if len(arr) > 0:`.

### Loops

Python has two loop types: `for` (iterates over a sequence) and `while`. There is **no C-style `for (i = 0; i < n; i++)`** — you use `range()` instead.

`range()` produces a sequence of integers. It takes 1, 2, or 3 arguments:
- `range(stop)` → 0, 1, ..., stop-1
- `range(start, stop)` → start, start+1, ..., stop-1
- `range(start, stop, step)` → start, start+step, ... (excluding stop)

The end is always **exclusive**, like Java's loop conditions but unlike `0..=5` in Rust.

```python
for i in range(5):           # 0, 1, 2, 3, 4
    print(i)
for i in range(2, 8):        # 2, 3, 4, 5, 6, 7
    print(i)
for i in range(0, 10, 2):    # 0, 2, 4, 6, 8
    print(i)
for i in range(10, 0, -1):   # 10, 9, 8, ..., 1   — counting down with negative step
    print(i)
```

To iterate the **values** of a list, just write `for v in arr:` — no indexing needed:
```python
arr = [10, 20, 30]
for v in arr:
    print(v)                 # prints 10, then 20, then 30
```

To iterate **index and value together**, use `enumerate()`. It wraps any iterable and yields `(index, value)` pairs:
```python
for i, v in enumerate(arr):
    print(i, v)              # 0 10 / 1 20 / 2 30
```
This `(i, v)` syntax is **tuple unpacking** — `enumerate` returns a tuple `(0, 10)` and Python automatically binds `i = 0, v = 10`. Same trick works in many places:
```python
a, b = 1, 2                 # parallel assignment
a, b = b, a                 # swap! no temp variable needed
```

`while` works as you'd expect:
```python
i = 0
while i < 5:
    i += 1                   # no ++ operator in Python
```

`break` and `continue` work the same as Java.

### Functions

Define a function with `def`. Indentation defines the body. The `return` statement returns a value — if you don't return anything, the function returns `None`:

```python
def add(a, b):
    return a + b

result = add(3, 4)           # 7
```

You can add **type hints** to make intent clear (still ignored at runtime):
```python
def add(a: int, b: int) -> int:
    return a + b
```
The `->` denotes the return type. For collections: `list[int]`, `dict[str, int]`, `set[str]`, etc. (Python 3.9+).

Functions are **first-class values** — you can pass them around, store them in variables, and return them from other functions:
```python
def double(x): return x * 2
f = double
print(f(5))                  # 10
```

Default arguments and keyword arguments are common:
```python
def greet(name, greeting="Hello"):
    return f"{greeting}, {name}!"

greet("Alice")                       # "Hello, Alice!"
greet("Bob", greeting="Hi")          # "Hi, Bob!" — argument by name
```

**Important gotcha:** never use a mutable default argument like `def f(arr=[])`. The default list is created once and shared across all calls — almost certainly not what you want. Use `def f(arr=None)` and check inside the function.

Putting it together — the canonical Two Sum:
```python
def two_sum(nums: list[int], target: int) -> list[int]:
    seen = {}                                    # empty dict
    for i, n in enumerate(nums):                 # index + value
        if target - n in seen:                   # have we seen the complement?
            return [seen[target - n], i]
        seen[n] = i                              # remember this number's index
    return []
```

### Lists (the array equivalent)

Python lists are dynamic, ordered, heterogeneous (can hold mixed types, though for LeetCode you typically won't), and indexed from 0.

```python
arr = [1, 2, 3]
arr.append(4)            # [1, 2, 3, 4] — adds to end, in-place
arr.pop()                # removes and returns last → 4
arr.pop(0)               # removes and returns at index 0 → 1 (slow, O(n))
len(arr)                 # length
```

**Indexing supports negative numbers**, which count from the end. `arr[-1]` is the last element, `arr[-2]` is second-to-last. This eliminates a lot of `arr[len(arr) - 1]` clutter:
```python
arr[0]                   # first
arr[-1]                  # last
```

**Slicing** is `arr[start:stop:step]`. Start is inclusive, stop is exclusive (same convention as `range`). Any of the three can be omitted:
```python
arr = [10, 20, 30, 40, 50]
arr[1:3]                 # [20, 30]      — indices 1 and 2
arr[:3]                  # [10, 20, 30]  — from start
arr[2:]                  # [30, 40, 50]  — to end
arr[::2]                 # [10, 30, 50]  — every other element
arr[::-1]                # [50, 40, 30, 20, 10] — reversed (step of -1)
```
Slicing returns a **new list** (a shallow copy of the slice).

Sorting:
```python
arr.sort()               # sorts in-place, returns None
sorted(arr)              # returns a new sorted list, doesn't modify original
arr.sort(reverse=True)   # descending
arr.sort(key=lambda x: -x)   # custom key — sort by negation = descending
```

#### Initializing lists

```python
zeros = [0] * 10                     # [0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
```
The `*` operator on a list **repeats** the elements `n` times. This is fine for primitives (ints, strings) because they're immutable — copying the value 10 times gives 10 separate values.

**But this technique fails for nested lists**, and it's a famous Python footgun:
```python
grid = [[0] * 3] * 4         # WRONG — looks like a 4×3 grid of zeros
grid[0][0] = 1
print(grid)
# [[1, 0, 0], [1, 0, 0], [1, 0, 0], [1, 0, 0]]   ← all rows changed!
```
The outer `* 4` doesn't make 4 separate inner lists — it makes 4 references to the **same** inner list. Modifying one row modifies all of them.

The correct way to make a 2D grid uses a list comprehension (next section), which evaluates `[0] * 3` fresh on each iteration, producing 4 independent rows:
```python
grid = [[0] * 3 for _ in range(4)]   # 4 rows × 3 cols, properly independent

grid[0][0] = 1
print(grid)
# [[1, 0, 0], [0, 0, 0], [0, 0, 0], [0, 0, 0]]   ← only first row changed
```
The `_` is just a conventional name meaning "I don't care about this loop variable."

For higher dimensions, nest further:
```python
cube = [[[0] * 3 for _ in range(4)] for _ in range(5)]   # 5 × 4 × 3
```

### List comprehensions

A list comprehension is a compact way to build a new list by transforming and/or filtering an existing iterable. It's idiomatic Python — you'll see it everywhere.

The general shape is:
```
[ <expression>  for <var> in <iterable>  if <condition> ]
```

The `if` clause is optional. Read it left-to-right as: "the expression, for each var in iterable, when the condition holds."

Mental model: it's exactly equivalent to a for-loop that appends to a new list. These two are identical:
```python
# Comprehension form
squares = [x * x for x in range(10)]

# Equivalent loop form
squares = []
for x in range(10):
    squares.append(x * x)
```

With a filter:
```python
evens = [x for x in arr if x % 2 == 0]   # only keeps even values
```
Equivalent loop:
```python
evens = []
for x in arr:
    if x % 2 == 0:
        evens.append(x)
```

You can transform values too — the expression on the left is whatever you want produced:
```python
doubled = [x * 2 for x in arr]                  # values, doubled
lengths = [len(s) for s in ["hi", "world"]]     # [2, 5]
pairs   = [(i, v) for i, v in enumerate(arr)]   # list of (index, value) tuples
```

Multiple `for` clauses nest. This flattens a 2D grid:
```python
flat = [val for row in grid for val in row]
# Equivalent:
# for row in grid:
#     for val in row:
#         ...
```

Read nested comprehensions left-to-right and they read like the equivalent nested loops top-to-bottom. If you find yourself writing a 3-level comprehension, switch to a regular loop — it's more readable.

There are also **dict comprehensions** and **set comprehensions** with the same shape but different brackets:
```python
square_map = {x: x * x for x in range(5)}        # {0: 0, 1: 1, 2: 4, 3: 9, 4: 16}
unique = {x % 3 for x in range(10)}              # {0, 1, 2}
```

### Dicts (hash maps)

A `dict` is Python's hash map. Keys must be hashable (immutable types like int, str, tuple — not list). Lookup, insert, and delete are O(1) on average.

Creating dicts:
```python
empty = {}                                       # empty dict
seen  = {"a": 1, "b": 2}                         # literal
also  = dict(a=1, b=2)                           # equivalent, keyword form
```

Note: `{}` is an **empty dict, not an empty set**. For an empty set you must write `set()`. (The literal `{1, 2, 3}` is a set because it has no key-value pairs, but plain `{}` is ambiguous and Python defaults it to dict.)

Basic operations:
```python
seen["a"] = 1                # set / overwrite
seen["a"]                    # get → 1; KeyError if not present
seen.get("c")                # safe get → None if missing
seen.get("c", 0)             # safe get with default → 0
"a" in seen                  # membership check, O(1) → True
del seen["a"]                # delete a key
seen.pop("a", None)          # delete and return value; default if missing
len(seen)                    # number of entries
```

Iteration:
```python
for key in seen:                      # iterates over keys by default
    print(key)

for key, value in seen.items():       # iterates over (key, value) pairs
    print(key, value)

for value in seen.values():           # iterates over values only
    print(value)
```

Counting occurrences is so common Python has a built-in:
```python
from collections import Counter
counts = Counter("mississippi")       # Counter({'i': 4, 's': 4, 'p': 2, 'm': 1})
counts["i"]                            # 4
counts.most_common(2)                  # [('i', 4), ('s', 4)]
```

`Counter` is a `dict` subclass — everything that works on dicts works on it, plus convenient counting methods. You'll reach for this constantly in array/string problems.

### Sets

A `set` is an unordered collection of unique, hashable values. O(1) membership, insert, delete.

```python
empty = set()                # NOT {} — that's a dict
nums  = {1, 2, 3}            # set literal
unique_in_arr = set(arr)     # convert a list to a set, drops duplicates
```

Operations:
```python
nums.add(4)                  # add an element
nums.remove(2)               # raises KeyError if missing
nums.discard(2)              # silently does nothing if missing
5 in nums                    # membership check, O(1)
len(nums)
```

Sets support mathematical operations:
```python
a = {1, 2, 3}
b = {2, 3, 4}
a | b                        # union → {1, 2, 3, 4}
a & b                        # intersection → {2, 3}
a - b                        # difference → {1}
a ^ b                        # symmetric difference → {1, 4}
```

Common pattern — deduplicate while preserving order isn't built in, but a dict (which preserves insertion order since 3.7) does it:
```python
unique_ordered = list(dict.fromkeys(arr))
```

### Useful built-ins for array problems

```python
sum(arr)            # sum of elements
max(arr)            # largest element; max(a, b) also works for two args
min(arr)            # smallest
abs(-5)             # 5
arr.count(5)        # how many times 5 appears in arr (O(n))
5 in arr            # membership in a list (O(n) — slow! use a set if querying often)
sorted(arr)         # returns new sorted list (sort with key= for custom order)
reversed(arr)       # returns reversed iterator (wrap in list() to materialize)
zip(a, b)           # pairs up elements: zip([1,2], ['a','b']) → [(1,'a'), (2,'b')]
```

`zip` is especially handy for iterating two arrays in parallel:
```python
for x, y in zip(xs, ys):
    print(x, y)
```
## Python Lambda Expressions: A Comprehensive Guide

Lambda expressions (also known as "anonymous functions") are small, one-line functions that don't require a name. They are particularly useful for quick operations where defining a full function with `def` would be overkill.

### 1. The Core Syntax
The structure of a lambda is always the same:
`lambda arguments: expression`

- **lambda**: The keyword that starts the expression.
- **arguments**: The input variables (like `x`, or `a, b`).
- **expression**: A single piece of logic that is automatically returned.

---

### 2. Categorized Examples

#### A. Mathematical Operations
These are the most common uses for lambdas, especially in data science and competitive programming.

| Operation | Lambda Expression | Equivalent Function |
| :--- | :--- | :--- |
| **Power** | `lambda x: x**3` | `def cube(x): return x**3` |
| **Percentage** | `lambda total, part: (part/total)*100` | `def get_pct(t, p): return (p/t)*100` |
| **Absolute** | `lambda x: abs(x)` | `def get_abs(x): return abs(x)` |

### B. Sorting and Transformation
Lambdas are most powerful when passed as arguments to built-in functions like `sort()`, `map()`, or `filter()`.

#### Custom Sorting (Tuples)
If you have a list of tuples representing items and prices:
```python
items = [("Apple", 1.5), ("Banana", 0.5), ("Cherry", 2.0)]
# Sort by price (the second element in the tuple)
items.sort(key=lambda x: x[1]) 
# Result: [('Banana', 0.5), ('Apple', 1.5), ('Cherry', 2.0)]
```

### Gotchas coming from Java

- `==` compares **values** for both primitives and objects. Use `is` only for identity checks (almost always with `None`: `if x is None:`).
- Lists are dynamic — no need to pre-size. `arr.append(x)` is amortized O(1).
- Integer division is `//`. Regular `/` returns a float, even if both operands are ints (`5 / 2 == 2.5`).
- No `++` or `--` operators. Use `i += 1` and `i -= 1`.
- Variables don't have block scope — they have function scope. A variable defined inside an `if` block is visible outside it (as long as that branch ran).
- There's no `null` — it's `None`. There's no `void` — functions that don't return anything implicitly return `None`.
- Indentation matters semantically. Mixing tabs and spaces is a syntax error in Python 3.

---
