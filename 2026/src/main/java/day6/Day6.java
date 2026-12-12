package day6;

import fileUtils.FileReader;
import java.util.*;

public class Day6 {

    public static void main(String[] args) {
        aoc.Runner.run(Day6.class, args);
    }

    private static final int[][] PLACEMENT = {{47, 30}, {29, 59}, {56, 35}};
    private static final int TARGET = 2026;
    // The example grid is too small to hold light 2026 and uses its own placement of lights 1, 2 and 3.
    private static final int[][] EXAMPLE_PLACEMENT = {{11, 20}, {10, 22}, {12, 20}};
    private static final int EXAMPLE_TARGET = 7;

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input6.csv");
        Map<Integer, Set<Integer>> wires = parse(lines);
        Map<Integer, int[]> grid = untangle(wires);
        int size = (int) Math.round(Math.sqrt(wires.size()));
        int middle = grid.entrySet().stream()
                .filter(e -> e.getValue()[0] == size / 2 && e.getValue()[1] == size / 2)
                .findFirst().orElseThrow().getKey();
        System.out.println("Light in the middle of the grid: " + middle);
        boolean example = !wires.containsKey(TARGET);
        int[] position = place(grid, example ? EXAMPLE_PLACEMENT : PLACEMENT, example ? EXAMPLE_TARGET : TARGET);
        System.out.println("Coordinates of light " + (example ? EXAMPLE_TARGET : TARGET) + ": " + position[0] + "," + position[1]);
    }

    private static Map<Integer, Set<Integer>> parse(List<String> lines) {
        Map<Integer, Set<Integer>> wires = new HashMap<>();
        for (String line : lines) {
            if (line.isBlank()) continue;
            String[] parts = line.split("-");
            int light = Integer.parseInt(parts[0]);
            for (String other : parts[1].split(",")) {
                int neighbour = Integer.parseInt(other);
                wires.computeIfAbsent(light, k -> new HashSet<>()).add(neighbour);
                wires.computeIfAbsent(neighbour, k -> new HashSet<>()).add(light);
            }
        }
        return wires;
    }

    // Corners are the only lights with two wires. A light at (row, col) is row + col steps from the corner at (0, 0)
    // and row + (size - 1 - col) steps from the corner at (0, size - 1), which gives its position.
    private static Map<Integer, int[]> untangle(Map<Integer, Set<Integer>> wires) {
        int size = (int) Math.round(Math.sqrt(wires.size()));
        List<Integer> corners = wires.keySet().stream().filter(l -> wires.get(l).size() == 2).toList();
        Map<Integer, Integer> fromFirst = distances(wires, corners.get(0));
        int second = corners.stream().filter(c -> fromFirst.get(c) == size - 1).findFirst().orElseThrow();
        Map<Integer, Integer> fromSecond = distances(wires, second);
        Map<Integer, int[]> grid = new HashMap<>();
        for (int light : wires.keySet()) {
            int a = fromFirst.get(light), b = fromSecond.get(light);
            grid.put(light, new int[]{(a + b - (size - 1)) / 2, (a - b + (size - 1)) / 2});
        }
        return grid;
    }

    private static Map<Integer, Integer> distances(Map<Integer, Set<Integer>> wires, int start) {
        Map<Integer, Integer> distance = new HashMap<>(Map.of(start, 0));
        Deque<Integer> queue = new ArrayDeque<>(List.of(start));
        while (!queue.isEmpty()) {
            int light = queue.poll();
            for (int next : wires.get(light)) {
                if (!distance.containsKey(next)) {
                    distance.put(next, distance.get(light) + 1);
                    queue.add(next);
                }
            }
        }
        return distance;
    }

    // Find the linear map A with A(g2 - g1) = p2 - p1 and A(g3 - g1) = p3 - p1, then map the target light.
    private static int[] place(Map<Integer, int[]> grid, int[][] placement, int target) {
        int[] u = minus(grid.get(2), grid.get(1)), w = minus(grid.get(3), grid.get(1));
        int[] pu = minus(placement[1], placement[0]), pw = minus(placement[2], placement[0]);
        int det = u[0] * w[1] - w[0] * u[1];
        int[][] a = new int[2][2];
        for (int i = 0; i < 2; i++) {
            int x = pu[i] * w[1] - pw[i] * u[1];
            int y = -pu[i] * w[0] + pw[i] * u[0];
            if (x % det != 0 || y % det != 0) throw new IllegalStateException("No grid orientation fits the placement");
            a[i] = new int[]{x / det, y / det};
        }
        int[] d = minus(grid.get(target), grid.get(1));
        return new int[]{placement[0][0] + a[0][0] * d[0] + a[0][1] * d[1], placement[0][1] + a[1][0] * d[0] + a[1][1] * d[1]};
    }

    private static int[] minus(int[] p, int[] q) {
        return new int[]{p[0] - q[0], p[1] - q[1]};
    }
}
