---
created: 2026-12-01
---
# String

## In one sentence
An immutable sequence of characters (or bytes), indexed like an array.

## How it works
- **Immutable everywhere.** In Java, Python and Go, "changing" a string builds a new one. Example: `s += "x"` inside a loop of n iterations copies the growing string each time, which is O(n²) in general. Use a builder or join instead.
- **What one "character" is differs:**
  - Java `String`: UTF-16 `char`s. An emoji takes two `char`s, so `"😀".length() == 2`.
  - Python `str`: Unicode code points. `s[i]` is a 1-character `str`; there is no char type.
  - Go `string`: read-only **bytes**, usually UTF-8. `len("héllo") == 6` because `é` is 2 bytes. `s[i]` is a `byte`; `for i, r := range s` decodes runes (code points).
- **Character arithmetic.** For lowercase ASCII, `c - 'a'` maps `'a'..'z'` to `0..25`. Example: `'d' - 'a' == 3`. Python needs `ord(c) - ord("a")`.
- **Equality.** Java `==` compares references, so always use `.equals`. Python and Go `==` compare contents.
- **Slices are end-exclusive** in all three: `"hello"[1:3]` / `substring(1, 3)` → `"el"`.

## Complexity
| Operation                  | Time                       | Space |
|----------------------------|----------------------------|-------|
| index / length             | O(1)                       | O(1)  |
| concatenate a + b          | O(len a + len b)           | new string |
| substring of length k      | O(k) Java/Python; O(1) Go (shares bytes) | O(k) / O(1) |
| build with builder / join  | O(total length)            | O(total) |

## In each language
- **Java:** `String`, `StringBuilder`, `char`.
  ```java
  StringBuilder sb = new StringBuilder();
  for (char c : s.toCharArray()) if (Character.isLetter(c)) sb.append(Character.toLowerCase(c));
  String clean = sb.toString();
  boolean same = a.equals(b);          // never a == b
  ```
  Gotchas: `split` takes a **regex**, so `s.split(".")` matches everything; use `"\\."`.
- **Python:** `str`; build with `"".join(...)`.
  ```python
  clean = "".join(c.lower() for c in s if c.isalpha())
  words = line.split()        # any whitespace, drops empties; split(" ") does not
  rev = s[::-1]
  idx = ord(c) - ord("a")
  ```
  Gotchas: `isalpha()` / `isdigit()` are Unicode-aware, so they're true for non-ASCII letters and digits too.
- **Go:** `string`, `strings.Builder`, `[]byte`, `[]rune`; packages `strings`, `strconv`, `unicode`.
  ```go
  var sb strings.Builder
  for _, r := range s { if unicode.IsLetter(r) { sb.WriteRune(unicode.ToLower(r)) } }
  clean := sb.String()
  b := []byte(s) // mutable copy; string(b) converts back (also a copy)
  ```
  Gotchas: indexing gives bytes, so for non-ASCII text convert to `[]rune` first. `strconv.Itoa(65)` gives `"65"`, but `string(rune(65))` gives `"A"`.
- **Java habits to drop:** Python has no `charAt` or `StringBuilder`; iterate directly and use `join`. In Go, `range` over a string gives runes, not bytes.

## When to use it / pitfalls
**Signals:** palindromes, anagrams, parsing, "substring", "subsequence", character counts.

**Pitfalls:**
- Building strings with `+=` in a loop.
- Forgetting case-folding or non-alphanumeric filtering when the problem says to "ignore" them.
- Assuming ASCII when the input may be Unicode, or the reverse (a rune conversion you don't need).

## Related
[[Array]] · [[Hash Map]] · [[Frequency Counting]] · [[Two Pointers]] · [[Sliding Window]] · [[Stack]]

## My notes

