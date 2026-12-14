package day14;

import aoc.Day;
import aoc.Runner;
import day10.KnotHash;
import drawing.Picture;
import drawUtils.GridDrawing;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Disk Defragmentation: a 128x128 grid from knot hashes; count the used squares and the regions they form. */
public class Day14 implements Day {

    private static final int SIZE = 128;

    public static void main(String[] args) {
        Runner.run(Day14.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        boolean[][] grid = grid(input.get(0).trim());
        int used = 0;
        for (boolean[] row : grid) for (boolean b : row) if (b) used++;
        return used;
    }

    @Override
    public Object part2(List<String> input) {
        boolean[][] grid = grid(input.get(0).trim());
        int[][] region = new int[SIZE][SIZE];
        int regions = 0;
        for (int y = 0; y < SIZE; y++)
            for (int x = 0; x < SIZE; x++)
                if (grid[y][x] && region[y][x] == 0) fill(grid, region, x, y, ++regions);
        draw(region, (Integer) part1(input), regions);
        return regions;
    }

    /** Row i is the 128 bits of the knot hash of "key-i". */
    static boolean[][] grid(String key) {
        boolean[][] grid = new boolean[SIZE][SIZE];
        for (int y = 0; y < SIZE; y++) {
            int[] bytes = KnotHash.dense(key + "-" + y);
            for (int x = 0; x < SIZE; x++) grid[y][x] = (bytes[x / 8] >> (7 - x % 8) & 1) == 1;
        }
        return grid;
    }

    private static void fill(boolean[][] grid, int[][] region, int x0, int y0, int id) {
        Deque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{x0, y0});
        region[y0][x0] = id;
        while (!stack.isEmpty()) {
            int[] p = stack.pop();
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int x = p[0] + d[0], y = p[1] + d[1];
                if (x >= 0 && y >= 0 && x < SIZE && y < SIZE && grid[y][x] && region[y][x] == 0) {
                    region[y][x] = id;
                    stack.push(new int[]{x, y});
                }
            }
        }
    }

    /** The disk with every region in its own colour. */
    private static void draw(int[][] region, int part1, int part2) {
        if (!Runner.drawingEnabled()) return;
        Map<Point, Integer> cells = new HashMap<>();
        for (int y = 0; y < SIZE; y++) for (int x = 0; x < SIZE; x++) cells.put(new Point(x, y), region[y][x]);
        BufferedImage image = GridDrawing.of(cells).cellSize(7).background(Picture.NIGHT)
                .colors(id -> id == 0 ? new Color(28, 28, 50) : Color.getHSBColor(id * 0.618034f % 1, 0.65f, 0.95f))
                .render();
        Picture.save(14, "Disk Defragmentation",
                "Build a 128x128 grid whose rows are the bits of the knot hashes of \"key-0\" to \"key-127\": how many squares are used (part 1), and how many regions of adjacent used squares do they form (part 2)?",
                "Used squares in colour, one colour per region (" + part2 + " regions); free squares dark.",
                image, part1, part2);
    }
}
