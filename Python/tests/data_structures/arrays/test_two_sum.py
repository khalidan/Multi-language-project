import pytest

from data_structures.arrays.two_sum import two_sum


@pytest.mark.parametrize(
    ("nums", "target", "expected"),
    [
        pytest.param([2, 7, 11, 15], 9, [0, 1], id="example-1"),
        pytest.param([3, 2, 4], 6, [1, 2], id="example-2"),
        pytest.param([3, 3], 6, [0, 1], id="duplicates"),
        pytest.param([-3, 4, 3, 90], 0, [0, 2], id="negatives"),
        pytest.param([1, 2], 7, [], id="no-solution"),
    ],
)
def test_two_sum(nums: list[int], target: int, expected: list[int]) -> None:
    assert two_sum(nums, target) == expected
