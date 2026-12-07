import pytest

from patterns.counting.valid_anagram import is_anagram

@pytest.mark.parametrize(
    ("s", "t", "result"),
    [
        pytest.param("anagram", "nagaram", True, id="anagram"),
        pytest.param("rat", "car", False, id="car"),
        pytest.param("ab", "b", False, id="different lengths"),
        pytest.param("a", "a", True, id="a"),
        pytest.param("", "", True, id="empty string"),
    ],
)

def test_anagram(s:str, t:str, result:bool) -> None:
    assert is_anagram(s, t) == result