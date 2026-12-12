package day24;

import fileUtils.FileReader;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Day24 {

    public static void main(String[] args) {
        aoc.Runner.run(Day24.class, args);
    }

    private static final int SIZE = 5;

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input24.csv");
        int layout = readLayout(lines);
        System.out.println("Part 1: biodiversity of first repeated layout: " + firstRepeatedLayout(layout));
        int minutes = lines.size() > SIZE ? Integer.parseInt(lines.get(SIZE).trim()) : 200;
        System.out.println("Part 2: bugs in recursive grids after " + minutes + " minutes: " + recursiveBugs(layout, minutes));
    }

    private static final int CENTER = 2 * SIZE + 2;

    private static int recursiveBugs(int layout, int minutes) {
        // levels[i] is depth i - offset; there is one level more on each side than bugs can reach
        int offset = minutes / 2 + 2;
        int[] levels = new int[2 * offset + 1];
        levels[offset] = layout & ~(1 << CENTER);
        for (int minute = 0; minute < minutes; minute++) {
            int[] next = new int[levels.length];
            for (int depth = 1; depth < levels.length - 1; depth++) {
                for (int tile = 0; tile < SIZE * SIZE; tile++) {
                    if (tile == CENTER) continue;
                    int neighbours = recursiveNeighbours(levels[depth - 1], levels[depth], levels[depth + 1], tile);
                    if (survives((levels[depth] >> tile & 1) == 1, neighbours)) next[depth] |= 1 << tile;
                }
            }
            levels = next;
        }
        int bugs = 0;
        for (int level : levels) bugs += Integer.bitCount(level);
        return bugs;
    }

    /** outer = the level containing this grid, inner = the grid inside the center tile. */
    private static int recursiveNeighbours(int outer, int level, int inner, int tile) {
        int x = tile % SIZE;
        int y = tile / SIZE;
        int count = 0;
        int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] d : directions) {
            int nx = x + d[0];
            int ny = y + d[1];
            if (nx < 0) count += bug(outer, 1, 2);
            else if (nx >= SIZE) count += bug(outer, 3, 2);
            else if (ny < 0) count += bug(outer, 2, 1);
            else if (ny >= SIZE) count += bug(outer, 2, 3);
            else if (nx == 2 && ny == 2) {
                for (int i = 0; i < SIZE; i++) {
                    if (d[0] == 1) count += bug(inner, 0, i);
                    else if (d[0] == -1) count += bug(inner, SIZE - 1, i);
                    else if (d[1] == 1) count += bug(inner, i, 0);
                    else count += bug(inner, i, SIZE - 1);
                }
            }
            else count += bug(level, nx, ny);
        }
        return count;
    }

    private static int readLayout(List<String> lines) {
        int layout = 0;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (lines.get(y).charAt(x) == '#') layout |= 1 << (y * SIZE + x);
            }
        }
        return layout;
    }

    private static int firstRepeatedLayout(int layout) {
        Set<Integer> seen = new HashSet<>();
        while (seen.add(layout)) {
            layout = nextMinute(layout);
        }
        return layout;
    }

    private static int nextMinute(int layout) {
        int next = 0;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int neighbours = bug(layout, x - 1, y) + bug(layout, x + 1, y) + bug(layout, x, y - 1) + bug(layout, x, y + 1);
                if (survives(bug(layout, x, y) == 1, neighbours)) next |= 1 << (y * SIZE + x);
            }
        }
        return next;
    }

    private static int bug(int layout, int x, int y) {
        if (x < 0 || y < 0 || x >= SIZE || y >= SIZE) return 0;
        return layout >> (y * SIZE + x) & 1;
    }

    private static boolean survives(boolean isBug, int neighbours) {
        return isBug ? neighbours == 1 : neighbours == 1 || neighbours == 2;
    }
}
