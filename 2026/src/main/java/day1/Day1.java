package day1;

import fileUtils.FileReader;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Day1 {

    public static void main(String[] args) {
        aoc.Runner.run(Day1.class, args);
    }

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input1.csv");
        List<Long> ids = lines.stream().map(String::trim).filter(s -> !s.isEmpty()).map(Long::parseLong).toList();
        Comparator<Map.Entry<Long, Long>> byOccurrences = Map.Entry.comparingByValue();
        System.out.println("Product of three most common IDs: " + productOfFirst(ids, 3, byOccurrences.reversed()));
        System.out.println("Product of three least common IDs: " + productOfFirst(ids, 3, byOccurrences));
    }

    private static long productOfFirst(List<Long> ids, int count, Comparator<Map.Entry<Long, Long>> order) {
        Map<Long, Long> occurrences = ids.stream().collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        List<Map.Entry<Long, Long>> sorted = occurrences.entrySet().stream().sorted(order).toList();
        if (sorted.size() > count && sorted.get(count - 1).getValue().equals(sorted.get(count).getValue())) {
            throw new IllegalStateException("Tie for the selected IDs");
        }
        return sorted.stream().limit(count).mapToLong(Map.Entry::getKey).reduce(1L, Math::multiplyExact);
    }
}
