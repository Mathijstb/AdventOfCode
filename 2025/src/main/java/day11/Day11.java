package day11;

import fileUtils.FileReader;
import java.util.*;

public class Day11 {

    public static void main(String[] args) {
        aoc.Runner.run(Day11.class, args);
    }

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input11.csv");
        Map<String, List<String>> outputs = new HashMap<>();
        lines.stream().filter(s -> !s.isBlank()).forEach(line -> {
            var parts = line.split(":");
            outputs.put(parts[0].trim(), Arrays.asList(parts[1].trim().split("\\s+")));
        });
        System.out.println("Paths from you to out: " + countPaths(outputs, "you", "out"));
        System.out.println("Paths from svr to out via dac and fft: " + countPathsVia(outputs, "svr", "out", "dac", "fft"));
    }

    // The graph is acyclic, so a path visits both devices in exactly one of the two orders
    private static long countPathsVia(Map<String, List<String>> outputs, String from, String to, String a, String b) {
        long viaAThenB = Math.multiplyExact(Math.multiplyExact(countPaths(outputs, from, a), countPaths(outputs, a, b)), countPaths(outputs, b, to));
        long viaBThenA = Math.multiplyExact(Math.multiplyExact(countPaths(outputs, from, b), countPaths(outputs, b, a)), countPaths(outputs, a, to));
        return Math.addExact(viaAThenB, viaBThenA);
    }

    private static long countPaths(Map<String, List<String>> outputs, String from, String to) {
        return countPaths(outputs, from, to, new HashMap<>(), new HashSet<>());
    }

    private static long countPaths(Map<String, List<String>> outputs, String device, String to, Map<String, Long> memo, Set<String> onPath) {
        if (device.equals(to)) return 1;
        if (memo.containsKey(device)) return memo.get(device);
        if (!onPath.add(device)) throw new IllegalStateException("Cycle through " + device);
        long paths = 0;
        for (String next : outputs.getOrDefault(device, List.of())) {
            paths = Math.addExact(paths, countPaths(outputs, next, to, memo, onPath));
        }
        onPath.remove(device);
        memo.put(device, paths);
        return paths;
    }
}
