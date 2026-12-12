package day7;

import fileUtils.FileReader;
import java.util.*;

public class Day7 {

    public static void main(String[] args) {
        aoc.Runner.run(Day7.class, args);
    }

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input7.csv").stream().filter(s -> !s.isBlank()).toList();
        System.out.println("Beam splits: " + countSplits(lines));
        System.out.println("Timelines: " + countTimelines(lines));
    }

    // Number of timelines per column; a splitter sends all timelines arriving at it both left and right
    private static long countTimelines(List<String> lines) {
        Map<Integer, Long> timelines = new HashMap<>(Map.of(lines.getFirst().indexOf('S'), 1L));
        for (String line : lines.subList(1, lines.size())) {
            Map<Integer, Long> next = new HashMap<>();
            timelines.forEach((x, count) -> {
                if (line.charAt(x) == '^') {
                    if (x > 0) next.merge(x - 1, count, Math::addExact);
                    if (x < line.length() - 1) next.merge(x + 1, count, Math::addExact);
                } else {
                    next.merge(x, count, Math::addExact);
                }
            });
            timelines = next;
        }
        return timelines.values().stream().reduce(0L, Math::addExact);
    }

    private static int countSplits(List<String> lines) {
        Set<Integer> beams = new HashSet<>(List.of(lines.getFirst().indexOf('S')));
        int splits = 0;
        for (String line : lines.subList(1, lines.size())) {
            Set<Integer> next = new HashSet<>();
            for (int x : beams) {
                if (line.charAt(x) == '^') {
                    splits++;
                    if (x > 0) next.add(x - 1);
                    if (x < line.length() - 1) next.add(x + 1);
                } else {
                    next.add(x);
                }
            }
            beams = next;
        }
        return splits;
    }
}
