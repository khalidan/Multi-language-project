package arrays;

import java.util.HashMap;
import java.util.Map;

public class TwoSum {
    // The brute force approach for this problem is O^n2 since you have to iterate through the array twice.
    // The memory approach is O(1)

    // The optimal approach is O(n) since you have to iterate through the array once.

    public int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> indexMap = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
            int complement = target - nums[i];
            if (indexMap.containsKey(complement)) {
                return new int[] {indexMap.get(complement), i};
            } else {
                indexMap.put(nums[i], i);
            }
        }
        return new int[] {};
    }

}
