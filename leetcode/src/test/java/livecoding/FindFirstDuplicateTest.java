package livecoding;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FindFirstDuplicateTest {
    private final FindFirstDuplicate solution = new FindFirstDuplicate();

    @Test void firstRepeatedValue() {
        assertEquals(Optional.of(2), solution.findFirstDuplicate(List.of(1, 2, 3, 2, 4, 1)));
    }
    @Test void uniqueValues() {
        assertEquals(Optional.empty(), solution.findFirstDuplicate(List.of(1, 2, 3)));
    }
    @Test void emptyList() {
        assertEquals(Optional.empty(), solution.findFirstDuplicate(List.of()));
    }
    @Test void singleValue() {
        assertEquals(Optional.empty(), solution.findFirstDuplicate(List.of(7)));
    }
    @Test void repeatedValue() {
        assertEquals(Optional.of(5), solution.findFirstDuplicate(List.of(5, 5, 5)));
    }
    @Test void linkedList() {
        assertEquals(Optional.of(-1), solution.findFirstDuplicate(new LinkedList<>(List.of(-1, 0, -1, 0))));
    }
    @Test void skipsNulls() {
        assertEquals(Optional.of(3), solution.findFirstDuplicate(Arrays.asList(null, 3, null, 3)));
        assertEquals(Optional.empty(), solution.findFirstDuplicate(Arrays.asList(null, null)));
    }
}
