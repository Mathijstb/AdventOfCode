package day5;

import fileUtils.FileReader;
import java.util.*;

public class Day5 {

    public static void main(String[] args) {
        aoc.Runner.run(Day5.class, args);
    }

    private record Range(long first, long last) {}

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input5.csv");
        var sections = FileReader.splitLines(lines, String::isBlank);
        List<Range> freshRanges = mergeRanges(sections.get(0).stream().map(line -> {
            var parts = line.split("-");
            return new Range(Long.parseLong(parts[0]), Long.parseLong(parts[1]));
        }).toList());
        List<Long> availableIds = sections.get(1).stream().map(Long::parseLong).toList();
        System.out.println("Fresh available ingredients: " + availableIds.stream().filter(id -> isFresh(freshRanges, id)).count());
        System.out.println("Fresh ingredient IDs: " + freshRanges.stream().mapToLong(range -> range.last() - range.first() + 1).sum());
    }

    private static List<Range> mergeRanges(List<Range> ranges) {
        List<Range> sorted = ranges.stream().sorted(Comparator.comparingLong(Range::first)).toList();
        List<Range> merged = new ArrayList<>();
        for (Range range : sorted) {
            if (!merged.isEmpty() && range.first() <= merged.getLast().last() + 1) {
                var last = merged.removeLast();
                merged.add(new Range(last.first(), Math.max(last.last(), range.last())));
            } else {
                merged.add(range);
            }
        }
        return merged;
    }

    private static boolean isFresh(List<Range> mergedRanges, long id) {
        return mergedRanges.stream().anyMatch(range -> id >= range.first() && id <= range.last());
    }
}
