package livecoding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

public class MergeIntervals {
    public int[][] merge(int[][] intervals) {
        if (intervals.length == 0) {
            return intervals;
        }
        Arrays.sort(intervals, Comparator.comparingInt(value -> value[0]));
        ArrayList<int[]> result = new ArrayList<>();
        int currentStart = intervals[0][0];
        int currentEnd = intervals[0][1];
        for (int i = 1; i < intervals.length; i++) {
            int start = intervals[i][0];
            int end = intervals[i][1];
            if (start <= currentEnd) {
                currentEnd = Math.max(currentEnd, end);
            } else {
                result.add(new int[]{currentStart, currentEnd});
                currentStart = start;
                currentEnd = end;
            }
        }
        result.add(new int[]{currentStart, currentEnd});
        return result.toArray(new int[0][]);
    }
}
