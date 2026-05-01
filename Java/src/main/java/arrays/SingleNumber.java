package arrays;

public class SingleNumber {
    /*
    You've allocated an array of size 2 * OFFSET + 1 = 60,001
    integers. That's a lot of memory, but the more important
    question is: does that size depend on the input?
In your code, OFFSET = 3e4 is hardcoded — you picked that value by
reading the problem constraints, which say something like "-30000 ≤
 nums[i] ≤ 30000." So your array size is tied to the value range of
  the input, not the number of elements in the input.
Now, here's the subtlety. Space complexity is normally written in
terms of n (the input size). Your array's size doesn't depend on n,
 so a strict reading would say it's O(1) — a fixed 60,001 ints
 regardless of whether nums has 5 elements or 5 million. By that
 reading, you're correct.
But there's a second variable in play: the value range. If we call
the value range V (here 60,001), then your space usage is O(V), not
 O(1) and not O(n). Whether O(V) counts as "constant" depends on
 whether V is a fixed constant of the problem or a free parameter.
In LeetCode's specific problem, V is constrained by the problem
statement, so it happens to be a constant in this exact instance.
But the algorithm itself isn't fundamentally constant-space — it's
"constant if we assume bounded values." Change the constraint to
"values can be any i32" and your array would need to be 4 billion
entries long.
The intent of "use only constant extra space" in the problem is the
 stricter interpretation: memory that doesn't grow with the input
 or with the value range. Genuinely O(1) — a handful of variables,
 no auxiliary arrays whose size depends on anything about the input.
A hash map would be O(n) space (the map grows with the number of
distinct elements). Your counting array is O(V) space. Neither is
what the problem is asking for.
     */
    public int singleNumber(int[] nums) {
        final int OFFSET = (int) 3e4;
        int[] counts = new int[2 * OFFSET + 1];
        for (int num : nums) {
            counts[num + OFFSET]++;
        }
        for (int i = 0; i < counts.length; i++) {
            if (counts[i] == 1) return i - OFFSET;
        }
        return -1;
    }

    /**
     * There's a beautiful trick for this problem that uses just a
     * single integer of extra space — truly O(1). It relies on
     * properties of the XOR operation (^ in most languages):
     *
     * a ^ a = 0 — XOR-ing a number with itself gives zero.
     * a ^ 0 = a — XOR-ing a number with zero gives the number back.
     *
     * XOR is commutative and associative — order doesn't matter.
     *
     * 4 ^ 1 ^ 2 ^ 1 ^ 2
     * 4 ^ (1 ^ 1) ^ (2 ^ 2)
     * = 4 ^ 0 ^ 0
     * = 4
     *
     */
    public int singleNumberXOR(int[] nums) {
        int result = 0;
        for (int num : nums) {
            result ^= num;
        }
        return result;
    }
}
