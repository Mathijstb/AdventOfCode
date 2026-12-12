package day10;

import fileUtils.FileReader;
import java.util.*;
import java.util.regex.Pattern;

public class Day10 {

    public static void main(String[] args) {
        aoc.Runner.run(Day10.class, args);
    }

    private record Machine(int lights, List<List<Integer>> buttons, List<Integer> joltages) {}

    private static final Pattern BUTTON = Pattern.compile("\\(([\\d,]+)\\)");

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input10.csv");
        List<Machine> machines = lines.stream().filter(s -> !s.isBlank()).map(Day10::parseMachine).toList();
        System.out.println("Fewest presses for lights: " + machines.stream().mapToInt(Day10::fewestPressesForLights).sum());
        System.out.println("Fewest presses for joltages: " + machines.stream().mapToLong(Day10::fewestPressesForJoltages).sum());
    }

    // Solve buttons * presses = joltages: row reduce with integers, then try every value of the free presses
    // (each bounded by the lowest joltage its button contributes to) and keep the cheapest non-negative integer solution
    private static long fewestPressesForJoltages(Machine machine) {
        int counters = machine.joltages().size(), buttons = machine.buttons().size();
        long[][] matrix = new long[counters][buttons + 1];
        for (int b = 0; b < buttons; b++) {
            for (int counter : machine.buttons().get(b)) matrix[counter][b] = 1;
        }
        for (int c = 0; c < counters; c++) matrix[c][buttons] = machine.joltages().get(c);

        List<Integer> pivotColumns = new ArrayList<>();
        int row = 0;
        for (int column = 0; column < buttons && row < counters; column++) {
            int pivot = row;
            while (pivot < counters && matrix[pivot][column] == 0) pivot++;
            if (pivot == counters) continue;
            long[] swap = matrix[row]; matrix[row] = matrix[pivot]; matrix[pivot] = swap;
            for (int r = 0; r < counters; r++) {
                if (r == row || matrix[r][column] == 0) continue;
                long factor = matrix[r][column], pivotValue = matrix[row][column];
                for (int k = 0; k <= buttons; k++) matrix[r][k] = matrix[r][k] * pivotValue - matrix[row][k] * factor;
                normalize(matrix[r]);
            }
            pivotColumns.add(column);
            row++;
        }
        for (int r = row; r < counters; r++) {
            if (matrix[r][buttons] != 0) throw new IllegalStateException("Joltages cannot be reached");
        }

        List<Integer> freeColumns = new ArrayList<>();
        for (int b = 0; b < buttons; b++) if (!pivotColumns.contains(b)) freeColumns.add(b);
        long[] maxPresses = machine.buttons().stream()
                .mapToLong(button -> button.stream().mapToLong(c -> machine.joltages().get(c)).min().orElseThrow()).toArray();

        long[] presses = new long[buttons];
        long fewest = searchFreePresses(matrix, pivotColumns, freeColumns, maxPresses, presses, 0);
        if (fewest == Long.MAX_VALUE) throw new IllegalStateException("No non-negative solution");
        return fewest;
    }

    private static long searchFreePresses(long[][] matrix, List<Integer> pivotColumns, List<Integer> freeColumns,
                                          long[] maxPresses, long[] presses, int freeIndex) {
        if (freeIndex < freeColumns.size()) {
            int column = freeColumns.get(freeIndex);
            long fewest = Long.MAX_VALUE;
            for (long p = 0; p <= maxPresses[column]; p++) {
                presses[column] = p;
                fewest = Math.min(fewest, searchFreePresses(matrix, pivotColumns, freeColumns, maxPresses, presses, freeIndex + 1));
            }
            return fewest;
        }
        int rhs = presses.length;
        long total = freeColumns.stream().mapToLong(c -> presses[c]).sum();
        for (int r = 0; r < pivotColumns.size(); r++) {
            long value = matrix[r][rhs];
            for (int column : freeColumns) value -= matrix[r][column] * presses[column];
            long coefficient = matrix[r][pivotColumns.get(r)];
            if (value % coefficient != 0 || value / coefficient < 0) return Long.MAX_VALUE;
            total += value / coefficient;
        }
        return total;
    }

    private static void normalize(long[] row) {
        long gcd = 0;
        for (long value : row) gcd = gcd(gcd, Math.abs(value));
        if (gcd > 1) {
            for (int k = 0; k < row.length; k++) row[k] /= gcd;
        }
    }

    private static long gcd(long a, long b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    private static Machine parseMachine(String line) {
        String diagram = line.substring(line.indexOf('[') + 1, line.indexOf(']'));
        int lights = 0;
        for (int i = 0; i < diagram.length(); i++) {
            if (diagram.charAt(i) == '#') lights |= 1 << i;
        }
        List<List<Integer>> buttons = BUTTON.matcher(line).results()
                .map(m -> Arrays.stream(m.group(1).split(",")).map(Integer::parseInt).toList())
                .toList();
        List<Integer> joltages = Arrays.stream(line.substring(line.indexOf('{') + 1, line.indexOf('}')).split(","))
                .map(Integer::parseInt).toList();
        return new Machine(lights, buttons, joltages);
    }

    // Pressing a button twice cancels out, so try every subset of buttons pressed once
    private static int fewestPressesForLights(Machine machine) {
        int[] masks = machine.buttons().stream().mapToInt(b -> b.stream().mapToInt(i -> 1 << i).reduce(0, (a, c) -> a | c)).toArray();
        int fewest = Integer.MAX_VALUE;
        for (int subset = 0; subset < 1 << masks.length; subset++) {
            int lights = 0;
            for (int b = 0; b < masks.length; b++) {
                if ((subset & 1 << b) != 0) lights ^= masks[b];
            }
            if (lights == machine.lights()) fewest = Math.min(fewest, Integer.bitCount(subset));
        }
        return fewest;
    }
}
