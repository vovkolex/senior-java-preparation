package livecoding;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class MergeIntervalsTest {
    private final MergeIntervals solution = new MergeIntervals();

    private void check(int[][] input, int[][] expected) {
        assertArrayEquals(expected, solution.merge(input));
    }

    @Test void typical() { check(new int[][]{{1,3},{2,6},{8,10},{15,18}}, new int[][]{{1,6},{8,10},{15,18}}); }
    @Test void nested() { check(new int[][]{{1,10},{2,3},{4,5}}, new int[][]{{1,10}}); }
    @Test void touching() { check(new int[][]{{1,4},{4,5}}, new int[][]{{1,5}}); }
    @Test void single() { check(new int[][]{{1,3}}, new int[][]{{1,3}}); }
    @Test void unsorted() { check(new int[][]{{8,10},{1,4},{2,5}}, new int[][]{{1,5},{8,10}}); }
    @Test void negative() { check(new int[][]{{-5,-2},{-3,-1}}, new int[][]{{-5,-1}}); }
    @Test void empty() { check(new int[0][], new int[0][]); }
    @Test void disjoint() { check(new int[][]{{1,2},{3,4}}, new int[][]{{1,2},{3,4}}); }
    @Test void chained() { check(new int[][]{{1,3},{2,6},{5,8}}, new int[][]{{1,8}}); }
}
