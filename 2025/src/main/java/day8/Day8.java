package day8;

import fileUtils.FileReader;
import java.util.*;

public class Day8 {

    public static void main(String[] args) {
        aoc.Runner.run(Day8.class, args);
    }

    private record Box(long x, long y, long z) {}

    private record Pair(int a, int b, long distanceSquared) {}

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input8.csv");
        List<Box> boxes = lines.stream().filter(s -> !s.isBlank()).map(line -> {
            var parts = line.split(",");
            return new Box(Long.parseLong(parts[0]), Long.parseLong(parts[1]), Long.parseLong(parts[2]));
        }).toList();
        List<Pair> pairs = sortedPairs(boxes);
        int connections = boxes.size() == 20 ? 10 : 1000; // the example in the puzzle uses 10 connections
        System.out.println("Product of three largest circuits: " + largestCircuitsProduct(boxes.size(), pairs, connections));
        Pair last = lastConnection(boxes.size(), pairs);
        System.out.println("Product of X of last connection: " + boxes.get(last.a()).x() * boxes.get(last.b()).x());
    }

    // Keep connecting the closest pairs until all boxes form a single circuit
    private static Pair lastConnection(int boxCount, List<Pair> pairs) {
        int[] parent = new int[boxCount];
        Arrays.setAll(parent, i -> i);
        int circuits = boxCount;
        for (Pair pair : pairs) {
            if (union(parent, pair.a(), pair.b()) && --circuits == 1) return pair;
        }
        throw new IllegalStateException("Boxes never form a single circuit");
    }

    private static List<Pair> sortedPairs(List<Box> boxes) {
        List<Pair> pairs = new ArrayList<>();
        for (int a = 0; a < boxes.size(); a++) {
            for (int b = a + 1; b < boxes.size(); b++) {
                Box p = boxes.get(a), q = boxes.get(b);
                long dx = p.x() - q.x(), dy = p.y() - q.y(), dz = p.z() - q.z();
                pairs.add(new Pair(a, b, dx * dx + dy * dy + dz * dz));
            }
        }
        pairs.sort(Comparator.comparingLong(Pair::distanceSquared));
        return pairs;
    }

    private static long largestCircuitsProduct(int boxCount, List<Pair> pairs, int connections) {
        int[] parent = new int[boxCount];
        Arrays.setAll(parent, i -> i);
        pairs.subList(0, connections).forEach(pair -> union(parent, pair.a(), pair.b()));
        Map<Integer, Long> circuitSizes = new HashMap<>();
        for (int i = 0; i < boxCount; i++) circuitSizes.merge(find(parent, i), 1L, Long::sum);
        return circuitSizes.values().stream().sorted(Comparator.reverseOrder()).limit(3).reduce(1L, Math::multiplyExact);
    }

    private static int find(int[] parent, int i) {
        while (parent[i] != i) {
            parent[i] = parent[parent[i]];
            i = parent[i];
        }
        return i;
    }

    private static boolean union(int[] parent, int a, int b) {
        int rootA = find(parent, a), rootB = find(parent, b);
        if (rootA == rootB) return false;
        parent[rootA] = rootB;
        return true;
    }
}
