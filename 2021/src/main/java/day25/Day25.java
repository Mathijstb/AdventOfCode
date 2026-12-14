package day25;

import aoc.Day;
import aoc.Runner;
import drawUtils.GridDrawing;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Sea Cucumber: two herds move east and south on a wrapping map until the whole herd is stuck. */
public class Day25 implements Day {

    public static void main(String[] args) {
        Runner.run(Day25.class, args);
    }

    /** Moves one herd one step at once; returns how many sea cucumbers moved. */
    static int moves(char[][] map, char herd, int dx, int dy) {
        int h = map.length, w = map[0].length;
        boolean[][] go = new boolean[h][w];
        int moved = 0;
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                if (map[y][x] == herd && map[(y + dy) % h][(x + dx) % w] == '.') {
                    go[y][x] = true;
                    moved++;
                }
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                if (go[y][x]) {
                    map[y][x] = '.';
                    map[(y + dy) % h][(x + dx) % w] = herd;
                }
        return moved;
    }

    static char[][] parse(List<String> input) {
        return input.stream().filter(s -> !s.isBlank()).map(String::toCharArray).toArray(char[][]::new);
    }

    @Override
    public Object part1(List<String> input) {
        char[][] map = parse(input);
        List<int[]> moved = new ArrayList<>();
        while (true) {
            int east = moves(map, '>', 1, 0), south = moves(map, 'v', 0, 1);
            moved.add(new int[]{east, south});
            if (east + south == 0) break;
        }
        if (Runner.drawingEnabled()) draw(map, moved);
        return moved.size();
    }

    /** The jammed map, and how many sea cucumbers of each herd moved in every step. */
    private static void draw(char[][] map, List<int[]> moved) {
        int cell = 6, h = map.length, w = map[0].length, chartH = 160, gap = 16;
        Map<Point, Character> cells = new HashMap<>();
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) cells.put(new Point(x, y), map[y][x]);
        Color east = new Color(255, 140, 60), south = new Color(80, 170, 255);
        BufferedImage grid = GridDrawing.of(cells).cellSize(cell).background(Picture.NIGHT)
                .colors(c -> c == '>' ? east : c == 'v' ? south : null).render();
        BufferedImage image = Picture.canvas(grid.getWidth() + 2 * gap, grid.getHeight() + chartH + 3 * gap + 20);
        Graphics2D g = Picture.graphics(image);
        g.drawImage(grid, gap, gap, null);
        int max = 1;
        for (int[] m : moved) max = Math.max(max, Math.max(m[0], m[1]));
        int top = grid.getHeight() + 2 * gap, bottom = top + chartH, width = grid.getWidth();
        Picture.line(g, gap, bottom, gap + width, bottom, Picture.SILVER, 1f);
        for (int herd = 0; herd < 2; herd++)
            for (int i = 1; i < moved.size(); i++)
                Picture.line(g, gap + (i - 1) * (double) width / moved.size(), bottom - moved.get(i - 1)[herd] * (double) chartH / max,
                        gap + i * (double) width / moved.size(), bottom - moved.get(i)[herd] * (double) chartH / max, herd == 0 ? east : south, 1.5f);
        Picture.text(g, "sea cucumbers moving per step (max " + max + "), step 1 to " + moved.size(), gap, bottom + 18, 12, Picture.TEXT);
        g.dispose();
        Picture.save(25, "Sea Cucumber",
                "Two herds of sea cucumbers on a " + w + "x" + h + " map that wraps around move in turns, the east herd (>) and then the south herd (v), each one stepping forward when the space ahead is empty: "
                        + "on which step does no sea cucumber move any more (day 25 has no part 2)?",
                "Top: the map once everything is stuck (orange = east-facing, blue = south-facing). Bottom: how many of each herd moved in every step until the jam.",
                image, moved.size());
    }
}
