package day9;

import fileUtils.FileReader;
import java.util.*;

public class Day9 {

    public static void main(String[] args) {
        aoc.Runner.run(Day9.class, args);
    }

    private record Tile(long x, long y) {}

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input9.csv");
        List<Tile> redTiles = lines.stream().filter(s -> !s.isBlank()).map(line -> {
            var parts = line.split(",");
            return new Tile(Long.parseLong(parts[0]), Long.parseLong(parts[1]));
        }).toList();
        System.out.println("Largest rectangle: " + largestRectangle(redTiles));
        System.out.println("Largest red and green rectangle: " + largestRectangleInsideLoop(redTiles));
    }

    // Compress the floor to the distinct red tile coordinates (odd indices) and the gaps between them (even indices),
    // flood fill the outside of the loop, and reject rectangles that contain an outside cell with actual tiles in it
    private static long largestRectangleInsideLoop(List<Tile> redTiles) {
        long[] xs = redTiles.stream().mapToLong(Tile::x).distinct().sorted().toArray();
        long[] ys = redTiles.stream().mapToLong(Tile::y).distinct().sorted().toArray();
        int width = 2 * xs.length + 1, height = 2 * ys.length + 1;

        boolean[][] loop = new boolean[height][width];
        for (int i = 0; i < redTiles.size(); i++) {
            Tile a = redTiles.get(i), b = redTiles.get((i + 1) % redTiles.size());
            int ax = index(xs, a.x()), ay = index(ys, a.y()), bx = index(xs, b.x()), by = index(ys, b.y());
            for (int y = Math.min(ay, by); y <= Math.max(ay, by); y++) {
                for (int x = Math.min(ax, bx); x <= Math.max(ax, bx); x++) loop[y][x] = true;
            }
        }

        boolean[][] outside = new boolean[height][width];
        Deque<int[]> queue = new ArrayDeque<>(List.of(new int[]{0, 0}));
        outside[0][0] = true;
        while (!queue.isEmpty()) {
            int[] cell = queue.poll();
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int nx = cell[0] + d[0], ny = cell[1] + d[1];
                if (nx >= 0 && nx < width && ny >= 0 && ny < height && !loop[ny][nx] && !outside[ny][nx]) {
                    outside[ny][nx] = true;
                    queue.add(new int[]{nx, ny});
                }
            }
        }

        // prefix sums of outside cells that contain at least one tile
        long[][] badCells = new long[height + 1][width + 1];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                boolean hasTiles = tilesInCell(xs, x) > 0 && tilesInCell(ys, y) > 0;
                badCells[y + 1][x + 1] = badCells[y][x + 1] + badCells[y + 1][x] - badCells[y][x] + (outside[y][x] && hasTiles ? 1 : 0);
            }
        }

        long largest = 0;
        for (int i = 0; i < redTiles.size(); i++) {
            for (int j = i + 1; j < redTiles.size(); j++) {
                Tile a = redTiles.get(i), b = redTiles.get(j);
                long area = area(a, b);
                if (area <= largest) continue;
                int x1 = Math.min(index(xs, a.x()), index(xs, b.x())), x2 = Math.max(index(xs, a.x()), index(xs, b.x()));
                int y1 = Math.min(index(ys, a.y()), index(ys, b.y())), y2 = Math.max(index(ys, a.y()), index(ys, b.y()));
                long bad = badCells[y2 + 1][x2 + 1] - badCells[y1][x2 + 1] - badCells[y2 + 1][x1] + badCells[y1][x1];
                if (bad == 0) largest = area;
            }
        }
        return largest;
    }

    private static int index(long[] values, long value) {
        return 2 * Arrays.binarySearch(values, value) + 1;
    }

    private static long tilesInCell(long[] values, int index) {
        if (index % 2 == 1) return 1;
        int i = index / 2;
        return i == 0 || i == values.length ? 1 : values[i] - values[i - 1] - 1;
    }

    private static long area(Tile a, Tile b) {
        return (Math.abs(a.x() - b.x()) + 1) * (Math.abs(a.y() - b.y()) + 1);
    }

    private static long largestRectangle(List<Tile> redTiles) {
        long largest = 0;
        for (int i = 0; i < redTiles.size(); i++) {
            for (int j = i + 1; j < redTiles.size(); j++) {
                largest = Math.max(largest, area(redTiles.get(i), redTiles.get(j)));
            }
        }
        return largest;
    }
}
