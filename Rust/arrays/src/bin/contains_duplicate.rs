use std::collections::HashSet;
fn contains_duplicate(arr: Vec<i32>) -> bool {
    let mut seen: HashSet<i32> = HashSet::new();
    for v in &arr {
        if !seen.insert(*v) {
            return true;
        }
    }
    false
}


fn main() {}