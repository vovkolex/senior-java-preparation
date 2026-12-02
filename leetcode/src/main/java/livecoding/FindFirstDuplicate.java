package livecoding;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class FindFirstDuplicate {
    public Optional<Integer> findFirstDuplicate(List<Integer> numbers) {
        Set<Integer> seen = new HashSet<>();
        for (Integer number : numbers) {
            if (number == null) {
                continue;
            }
            if (!seen.add(number)) {
                return Optional.of(number);
            }
        }
        return Optional.empty();
    }
}
