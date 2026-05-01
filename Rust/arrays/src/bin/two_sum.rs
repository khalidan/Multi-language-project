use std::collections::HashMap;
fn two_sum(nums: Vec<i32>, target: i32) -> Vec<i32> {
    for i in 0..nums.len() {
        for j in i+1..nums.len() {
            if nums[i] + nums[j] == target {
                return vec![i as i32, j as i32];
            }
        }
    }
    vec![]
}

fn two_sum_optimized(nums: Vec<i32>, target: i32) -> Vec<i32> {
    let mut seen: HashMap<i32, i32> = HashMap::new();
    for i in  0..nums.len() {
        let key = target - nums[i];
        if let Some(v) = seen.get(&key) {
            return vec![*v, i as i32];
        }
        seen.insert(nums[i], i as i32);
    }
    vec![]
}

fn main() {}