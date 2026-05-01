package arrays;

import java.util.HashMap;
import java.util.Map;

public class TwoSum {
    /**
     * Given an array of integers nums and an integer target, return indices of the
     * two numbers such that they add up to target.You may assume that each input would
     * have exactly one solution, and you may not use the same element twice. You can
     * return the answer in any order.
     * <p>
     * Example 1:
     * <p>
     * Input: nums = [2,7,11,15], target = 9
     * Output: [0,1]
     * Explanation: Because nums[0] + nums[1] == 9, we return [0, 1].
     * Example 2:
     * <p>
     * Input: nums = [3,2,4], target = 6
     * Output: [1,2]
     * Example 3:
     * <p>
     * Input: nums = [3,3], target = 6
     * Output: [0,1]
     *
     *<p>
     *
     * Constraints:
     * 2 <= nums.length <= 104
     * -109 <= nums[i] <= 109
     * -109 <= target <= 109
     * <p>
     * Only one valid answer exists.
     *
     * <p>
     *
     * Follow-up: Can you come up with an algorithm that is less than O(n2) time complexity?
     * @param nums
     * @param target
     * @return
     */

    // brute force
    public int[] twoSum(int[] nums, int target) {
        for (int i = 0; i < nums.length; i++) {
            for (int j = i + 1; j < nums.length; j++) {
                if (nums[i] + nums[j] == target) return new int[]{i, j};
            }
        }
        return new int[]{};
    }

    // optimized
    public int[] twoSumOptimized(int[] nums, int target) {
        Map<Integer, Integer>  seen = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
            int key = target - nums[i];
            if (seen.containsKey(key)) {
                return new int[] {seen.get(key), i};
            }
            seen.put(nums[i], i);

        }
        return new int[]{};
    }
}
