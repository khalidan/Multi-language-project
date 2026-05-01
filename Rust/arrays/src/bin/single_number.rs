
fn single_number(nums: Vec<i32>) -> i32 {
    let mut result = 0;
    for v in &nums {
        result ^= *v;
    }
    result
}

fn main() {

}