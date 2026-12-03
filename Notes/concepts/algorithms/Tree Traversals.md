---
created: 2026-12-01
---
# Tree Traversals

## In one sentence
The standard orders for visiting every node of a binary tree: pre-order, in-order and post-order (depth-first), plus level-order (breadth-first).

## How it works
- **The three DFS orders differ only in *when* you visit the node:**
  pre-order = node, left, right · in-order = left, node, right · post-order = left, right, node.
- **Example:**
  ```
        1
       / \
      2   3
     / \
    4   5
  ```
  Pre: `1 2 4 5 3` · In: `4 2 5 1 3` · Post: `4 5 2 3 1` · Level: `[1] [2,3] [4,5]`
- **Picking one:**
  - Pre-order: parent before children (copy or serialize a tree, pass info *down*).
  - In-order: sorted order on a [[Binary Search Tree]].
  - Post-order: when a node's answer needs its children's answers first (height, diameter, subtree sums).
  - Level-order: per-depth answers (right-side view, minimum depth, zigzag).
- **Iterative in-order:** push the whole left chain onto a stack, pop and visit, then move to the right child and repeat. For the tree above: push 1, 2, 4 → pop 4 → pop 2 → go right to 5, push → pop 5 → pop 1 → right 3 → pop 3.

## Complexity
| Traversal                 | Time | Space |
|---------------------------|------|-------|
| pre / in / post (recursive or stack) | O(n) | O(h), h = height |
| level-order               | O(n) | O(w), w = max width |

## In each language
- **Java:**
  ```java
  void inorder(TreeNode n, List<Integer> out) {
      if (n == null) return;
      inorder(n.left, out); out.add(n.val); inorder(n.right, out);
  }
  ```
- **Python:** recursion is shortest, but iterative avoids the 1000-frame limit on skewed trees. Use `collections.deque` for level-order.
- **Go:** the same shapes; use a `[]*TreeNode` slice as the stack or queue.

### Code template: iterative in-order and level-order
```python
from collections import deque

def inorder(root: TreeNode | None) -> list[int]:
    out, stack, node = [], [], root
    while stack or node:
        while node:                  # go as far left as possible
            stack.append(node)
            node = node.left
        node = stack.pop()
        out.append(node.val)         # visit
        node = node.right
    return out

def level_order(root: TreeNode | None) -> list[list[int]]:
    res, q = [], deque([root] if root else [])
    while q:
        level = []
        for _ in range(len(q)):      # exactly this level's nodes
            n = q.popleft()
            level.append(n.val)
            q.extend(c for c in (n.left, n.right) if c)
        res.append(level)
    return res
```
```go
func inorder(root *TreeNode) []int {
	var out []int
	var stack []*TreeNode
	node := root
	for node != nil || len(stack) > 0 {
		for node != nil {
			stack = append(stack, node)
			node = node.Left
		}
		node = stack[len(stack)-1]
		stack = stack[:len(stack)-1]
		out = append(out, node.Val)
		node = node.Right
	}
	return out
}
```

## When to use it / pitfalls
**Signals:** a `TreeNode` input; "in sorted order" on a BST; "level by level", "right side view"; "serialize / deserialize"; anything needing children's results first (post-order).

**Pitfalls:**
- Choosing pre-order when the answer depends on children (use post-order).
- Forgetting the `null` root.
- In level-order, computing `len(q)` inside the loop instead of once per level.

## Related
[[Tree]] · [[Binary Search Tree]] · [[DFS]] · [[BFS]] · [[Recursion]] · [[Stack]] · [[Queue and Deque]]

## My notes

