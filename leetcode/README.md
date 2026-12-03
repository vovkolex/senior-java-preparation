# LeetCode — Java

Java 21, Maven, JUnit 5. Run from the repository root:

```bash
mvn -f leetcode/pom.xml test
```

## Progress

| Problem | Pattern | Time (average) | Auxiliary space | Status | Next review |
|---|---|---|---|---|---|
| [#1 Two Sum](https://leetcode.com/problems/two-sum/) | One-pass HashMap | O(n) | O(n) | Accepted (66/66) | 2026-11-26 |
| [#3 Longest Substring Without Repeating Characters](https://leetcode.com/problems/longest-substring-without-repeating-characters/) | Sliding Window | O(n) | O(min(n, k)) | Accepted (1036/1036) | 2026-11-26 |

Both solutions accepted on 2026-11-25. Review from scratch after 1, 3, 7, 14 and 30 days.

## #1 Two Sum

[Solution](src/main/java/hashmap/TwoSum.java) · [Tests](src/test/java/hashmap/TwoSumTest.java)

Store previously processed numbers and their indices. Look up the complement before inserting the current number. Return immediately when a match is found.

Interview reminders:
- Checking before inserting prevents using the same array element twice, including when the complement equals the current number.
- A two-pass map that stores only the last index can lose duplicate indices.
- A missing map entry returns null; assigning it to int compiles but throws NullPointerException during unboxing. Comparing a primitive int with null does not compile.
- HashMap operations take O(1) on average; brute force trades O(n²) time for O(1) auxiliary space.

## #3 Longest Substring Without Repeating Characters

[Solution](src/main/java/slidingwindow/LongestSubstring.java) · [Tests](src/test/java/slidingwindow/LongestSubstringTest.java)

Maintain an inclusive window [left, right] and store each character's last occurrence index. On a repeated character, move left to max(left, previousIndex + 1). Update the map and maximum window length.

Interview reminders:
- Invariant: after each iteration, the window contains unique characters.
- Never move left backward: test with "abba".
- Inclusive window length is right - left + 1.
- HashMap stores indices, allowing a direct jump. HashSet also works by removing characters from the left until the duplicate is gone.
- Amortized analysis: each position enters and leaves the HashSet window at most once, so total pointer movements are O(n), even with a nested while loop.
- charAt avoids the O(n) extra array allocated by toCharArray.
- Space is O(min(n, k)), where k is the number of possible characters (Java char units); for a fixed alphabet this is O(1).

## Review focus

Reimplement both algorithms without hints. Explain the invariant, amortized analysis, HashMap vs HashSet and unboxing in English.

## LC-01 Find First Duplicate — 2026-12-02

[Solution](src/main/java/livecoding/FindFirstDuplicate.java) · [Tests](src/test/java/livecoding/FindFirstDuplicateTest.java)

Tesco / Vonage mock interview: 6/10 independently; final implementation improved with guidance. All 7 tests passed locally (reported in learning chat). Next independent review: 2026-12-03.

- Track seen values with HashSet; add returns false for an existing value.
- Enhanced for-loop avoids quadratic indexed traversal of LinkedList.
- Average time O(n), worst-case auxiliary space O(n); early return on first repeated value.
- Contract: non-null input list; skip null elements. Optional cannot represent a present null.
- Review from scratch and explain complexity in English. Focused time not recorded.

## LC-02 Group Anagrams — 2026-12-02

[Solution (both approaches)](src/main/java/livecoding/GroupAnagrams.java) · [Tests](src/test/java/livecoding/GroupAnagramsTest.java)

Mock interview: 6.4/10; final implementation 9.8/10 after guidance. Next independent review: 2026-12-03. Tests added; execution pending.

- Sorting produces a canonical key; average time O(n * (1 + k log(k + 1))), additional space O(n * (k + 1)) including result.
- Frequency counting uses 26 counters, indexed by char - 'a'. Increment counts, not presence flags.
- Arrays use identity equality; Arrays.toString(int[]) produces a content-based String key.
- Frequency approach: average O(n * (k + 1)) time and O(n) additional space including result, for fixed alphabet and Java int counters.
- computeIfAbsent returns an existing non-null value or computes and stores a non-null result; it also computes for a null mapping.
- Avoid indexed traversal of LinkedList and unnecessary toCharArray allocation.
- Contract: non-null list and words, lowercase English letters, empty strings allowed, duplicates preserved, order unspecified.
- Review both approaches and explain complexity independently in English. Focused minutes unknown.

## LC-03 Merge Intervals — 2026-12-03

[Solution](src/main/java/livecoding/MergeIntervals.java) · [Tests](src/test/java/livecoding/MergeIntervalsTest.java)

Mock interview: 7.2/10; final implementation 10/10 by inspection after guidance. Tests added; execution pending. Next independent review: 2026-12-04.

- Sort by start using Arrays.sort(intervals, Comparator.comparingInt(value -> value[0])).
- Maintain the accumulated interval, not the previous original interval.
- Merge when start <= currentEnd; extend with Math.max.
- When a gap appears, sorted starts guarantee no later interval can overlap the accumulated interval.
- Handle empty input, initialise from the first interval, iterate from index 1, append the final interval after the loop.
- Worst-case time O(n log n); space O(n) including output and Java object-array sorting workspace.
- Input array may be reordered. Review independently and explain correctness in English. Focused time not recorded.
