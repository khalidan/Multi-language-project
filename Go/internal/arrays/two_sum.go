package arrays

func twoSum(nums []int, target int) []int {
	for i := 0; i < len(nums); i++ {
		for j := 0; j < len(nums); j++ {
			if nums[i]+nums[j] == target {
				return []int{i, j}
			}
		}
	}
	return []int{}
}

func twoSumOptimized(nums []int, target int) []int {
	seen := map[int]int{}
	for i, v := range nums {
		key := target - v
		if val, ok := seen[key]; ok {
			return []int{val, i}
		}

		seen[v] = i
	}
	return []int{}
}
