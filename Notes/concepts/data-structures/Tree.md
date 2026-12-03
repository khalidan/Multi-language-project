---
created: 2026-12-01
---
# Tree

## In one sentence
A connected, acyclic hierarchy of nodes with one root, where every other node has exactly one parent.

## How it works
- **Vocabulary**, using this tree:
  ```
          1
         / \
        2   3
       / \
      4   5
  ```
  Root = 1. Leaves = 3, 4, 5. Parent of 4 = 2. Depth of 4 = 2 (edges from the root). Height of the tree = 2. A tree with n nodes has n − 1 edges.
- **Binary tree:** each node has at most two children (`left`, `right`). This is *not* automatically a [[Binary Search Tree]].
- **Shape decides cost.** A balanced tree has height ≈ log₂ n (1M nodes → ~20 levels). A skewed tree (every node has one child) has height n − 1 and is effectively a linked list.
- **Think recursively:** answer = combine(answer(left), answer(right)). Example: `maxDepth(node) = 0 if node is null else 1 + max(maxDepth(left), maxDepth(right))`. For the tree above: leaves give 1, node 2 gives 2, root gives 3 (counting nodes).
- **Representations:** node objects with child pointers (most problems), an array with children of `i` at `2i+1` and `2i+2` (heaps), or a parent array.

## Complexity
| Operation                     | Time  | Space          |
|-------------------------------|-------|----------------|
| visit every node              | O(n)  | O(h) recursion |
| search (arbitrary binary tree)| O(n)  | O(h)           |
| compute height                | O(n)  | O(h)           |

h = height: between log n (balanced) and n (skewed).

## In each language
- **Java:**
  ```java
  class TreeNode { int val; TreeNode left, right; TreeNode(int v) { val = v; } }
  int maxDepth(TreeNode n) {
      return n == null ? 0 : 1 + Math.max(maxDepth(n.left), maxDepth(n.right));
  }
  ```
- **Python:**
  ```python
  class TreeNode:
      def __init__(self, val=0, left=None, right=None):
          self.val, self.left, self.right = val, left, right
  def max_depth(n: TreeNode | None) -> int:
      return 0 if n is None else 1 + max(max_depth(n.left), max_depth(n.right))
  ```
  Gotchas: the default recursion limit is 1000, so a skewed tree with 10⁴ nodes raises `RecursionError`. Go iterative or raise the limit (`sys.setrecursionlimit`) with care.
- **Go:**
  ```go
  type TreeNode struct { Val int; Left, Right *TreeNode }
  func maxDepth(n *TreeNode) int {
      if n == nil { return 0 }
      return 1 + max(maxDepth(n.Left), maxDepth(n.Right)) // built-in max: Go 1.21+
  }
  ```
  Gotchas: check for `nil` before touching fields. Goroutine stacks grow dynamically, so deep recursion is less of a problem than in Python.

## When to use it / pitfalls
**Signals:** input is a `TreeNode`; hierarchy, "depth", "path from root", "ancestor", "subtree", "serialize".

**Pitfalls:**
- Mixing up depth vs height, and counting nodes vs edges. Decide which one you mean and stick to it.
- A missing `null` base case.
- Assuming balance (O(log n)) when the tree may be skewed (O(n)).
- Assuming a binary tree is a BST.

## Related
[[Binary Search Tree]] · [[Heap]] · [[Tree Traversals]] · [[DFS]] · [[BFS]] · [[Recursion]] · [[Graph]]

## My notes

