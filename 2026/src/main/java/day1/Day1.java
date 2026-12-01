package day1;

import fileUtils.FileReader;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Day1 {

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input1.csv");
        List<Long> ids = lines.stream().map(String::trim).filter(s -> !s.isEmpty()).map(Long::parseLong).toList();
        System.out.println("Product of three most common IDs: " + productOfMostCommon(ids, 3));
    }

    private static long productOfMostCommon(List<Long> ids, int count) {
        Map<Long, Long> occurrences = ids.stream().collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        List<Map.Entry<Long, Long>> sorted = occurrences.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .toList();
        if (sorted.size() > count && sorted.get(count - 1).getValue().equals(sorted.get(count).getValue())) {
            throw new IllegalStateException("Tie for the most common IDs");
        }
        return sorted.stream().limit(count).mapToLong(Map.Entry::getKey).reduce(1L, Math::multiplyExact);
    }
}
