package patterns.counting;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ValidAnagramTest {

    static Stream<Arguments> testCases() {
        return Stream.of(
                Arguments.of("anagram", "nagaram", true),
                Arguments.of("rat", "car", false),
                Arguments.of("ab", "b", false), //different lengths
                Arguments.of("a", "a", true),
                Arguments.of("", "", true)
        );
    }

    @ParameterizedTest(name = "{index}: {0}, {1} -> {2} ")
    @MethodSource("testCases")
    void testIfGivenStringsAreAnagrams(String s1, String s2, boolean expected) {
        assertEquals(expected, new ValidAnagram().isAnagram(s1, s2));
    }

}