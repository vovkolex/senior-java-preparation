package livecoding;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

class GroupAnagramsTest {
    private final GroupAnagrams solution = new GroupAnagrams();

    private List<List<String>> normalize(List<List<String>> groups) {
        List<List<String>> result = new ArrayList<>();
        for (List<String> group : groups) {
            result.add(group.stream().sorted().toList());
        }
        result.sort(Comparator.comparing(group -> group.get(0)));
        return result;
    }

    private void check(List<String> input, List<List<String>> expected) {
        List<String> before = new ArrayList<>(input);
        assertEquals(normalize(expected), normalize(solution.groupAnagrams(input)));
        assertEquals(normalize(expected), normalize(solution.groupAnagramsBySorting(input)));
        assertEquals(before, input);
    }

    @Test void typicalGroups() {
        check(List.of("eat", "tea", "tan", "ate", "nat", "bat"),
              List.of(List.of("eat", "tea", "ate"), List.of("tan", "nat"), List.of("bat")));
    }
    @Test void duplicates() {
        check(List.of("abc", "bca", "abc", "xyz"), List.of(List.of("abc", "bca", "abc"), List.of("xyz")));
    }
    @Test void emptyInput() { check(List.of(), List.of()); }
    @Test void emptyWords() { check(List.of("", "a", ""), List.of(List.of("", ""), List.of("a"))); }
    @Test void lastLetter() { check(List.of("az", "za"), List.of(List.of("az", "za"))); }
    @Test void differentFrequencies() { check(List.of("aab", "aba", "abb"), List.of(List.of("aab", "aba"), List.of("abb"))); }
    @Test void linkedList() { check(new LinkedList<>(List.of("ab", "ba", "z")), List.of(List.of("ab", "ba"), List.of("z"))); }
}
