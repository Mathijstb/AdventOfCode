package day12;

import fileUtils.FileReader;
import java.util.*;

public class Day12 {

    public static void main(String[] args) {
        aoc.Runner.run(Day12.class, args);
    }

    private record Region(int width, int height, int[] counts) {}

    // Cells of one orientation of a shape as (row, column), sorted so the first cell is the top-left one
    private record Orientation(int[][] cells) {}

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input12.csv");
        var sections = FileReader.splitLines(lines, String::isBlank);
        List<List<String>> shapes = sections.subList(0, sections.size() - 1).stream().map(s -> s.subList(1, s.size())).toList();
        List<Region> regions = sections.getLast().stream().map(line -> {
            var parts = line.split(":");
            var size = parts[0].split("x");
            int[] counts = Arrays.stream(parts[1].trim().split("\\s+")).mapToInt(Integer::parseInt).toArray();
            return new Region(Integer.parseInt(size[0]), Integer.parseInt(size[1]), counts);
        }).toList();
        System.out.println("Regions that fit their presents: " + regions.stream().filter(region -> fits(shapes, region)).count());
    }

    private static boolean fits(List<List<String>> shapes, Region region) {
        int[] shapeCells = shapes.stream().mapToInt(s -> (int) String.join("", s).chars().filter(c -> c == '#').count()).toArray();
        long cellsNeeded = 0, presents = 0;
        for (int i = 0; i < region.counts().length; i++) {
            cellsNeeded += (long) region.counts()[i] * shapeCells[i];
            presents += region.counts()[i];
        }
        long area = (long) region.width() * region.height();
        if (cellsNeeded > area) return false;
        // every shape fits in its bounding box, so presents placed box by box in a grid always fit
        int boxHeight = shapes.stream().mapToInt(List::size).max().orElseThrow();
        int boxWidth = shapes.stream().flatMap(List::stream).mapToInt(String::length).max().orElseThrow();
        if (presents <= (long) (region.width() / boxWidth) * (region.height() / boxHeight)) return true;

        List<List<Orientation>> orientations = shapes.stream().map(Day12::orientations).toList();
        boolean[][] grid = new boolean[region.height()][region.width()];
        return place(grid, orientations, region.counts().clone(), 0, area - cellsNeeded);
    }

    // Fill the first empty cell from `position` on with the top-left cell of a remaining present, or leave it empty
    private static boolean place(boolean[][] grid, List<List<Orientation>> orientations, int[] remaining, int position, long spareCells) {
        if (Arrays.stream(remaining).allMatch(c -> c == 0)) return true;
        int width = grid[0].length, total = grid.length * width;
        while (position < total && grid[position / width][position % width]) position++;
        if (position == total) return false;
        int row = position / width, column = position % width;
        for (int shape = 0; shape < remaining.length; shape++) {
            if (remaining[shape] == 0) continue;
            for (Orientation orientation : orientations.get(shape)) {
                int dRow = row - orientation.cells()[0][0], dColumn = column - orientation.cells()[0][1];
                if (!canPlace(grid, orientation, dRow, dColumn)) continue;
                setCells(grid, orientation, dRow, dColumn, true);
                remaining[shape]--;
                boolean placed = place(grid, orientations, remaining, position + 1, spareCells);
                remaining[shape]++;
                setCells(grid, orientation, dRow, dColumn, false);
                if (placed) return true;
            }
        }
        if (spareCells == 0) return false;
        grid[row][column] = true;
        boolean placed = place(grid, orientations, remaining, position + 1, spareCells - 1);
        grid[row][column] = false;
        return placed;
    }

    private static boolean canPlace(boolean[][] grid, Orientation orientation, int dRow, int dColumn) {
        for (int[] cell : orientation.cells()) {
            int r = cell[0] + dRow, c = cell[1] + dColumn;
            if (r < 0 || r >= grid.length || c < 0 || c >= grid[0].length || grid[r][c]) return false;
        }
        return true;
    }

    private static void setCells(boolean[][] grid, Orientation orientation, int dRow, int dColumn, boolean value) {
        for (int[] cell : orientation.cells()) grid[cell[0] + dRow][cell[1] + dColumn] = value;
    }

    // All distinct rotations and flips of a shape
    private static List<Orientation> orientations(List<String> shape) {
        List<int[]> cells = new ArrayList<>();
        for (int r = 0; r < shape.size(); r++) {
            for (int c = 0; c < shape.get(r).length(); c++) {
                if (shape.get(r).charAt(c) == '#') cells.add(new int[]{r, c});
            }
        }
        Map<String, Orientation> distinct = new LinkedHashMap<>();
        for (int flip = 0; flip < 2; flip++) {
            for (int rotation = 0; rotation < 4; rotation++) {
                final int f = flip, rot = rotation;
                List<int[]> transformed = cells.stream().map(cell -> {
                    int r = cell[0], c = f == 1 ? -cell[1] : cell[1];
                    for (int i = 0; i < rot; i++) {
                        int t = r;
                        r = c;
                        c = -t;
                    }
                    return new int[]{r, c};
                }).toList();
                int minRow = transformed.stream().mapToInt(p -> p[0]).min().orElseThrow();
                int minColumn = transformed.stream().mapToInt(p -> p[1]).min().orElseThrow();
                int[][] normalized = transformed.stream().map(p -> new int[]{p[0] - minRow, p[1] - minColumn})
                        .sorted(Comparator.<int[]>comparingInt(p -> p[0]).thenComparingInt(p -> p[1]))
                        .toArray(int[][]::new);
                distinct.putIfAbsent(Arrays.deepToString(normalized), new Orientation(normalized));
            }
        }
        return new ArrayList<>(distinct.values());
    }
}
