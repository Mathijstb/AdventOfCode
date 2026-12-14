package day20;

import aoc.Day;
import aoc.Runner;
import drawUtils.GridDrawing;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Trench Map: enhance an infinite image with a 512-entry lookup table on every 3x3 neighbourhood. */
public class Day20 implements Day {

    public static void main(String[] args) {
        Runner.run(Day20.class, args);
    }

    /** The lit pixels of a finite window, plus the colour of everything outside it. */
    record Image(boolean[][] lit, int offset, boolean background) {
        int count() {
            int n = 0;
            for (boolean[] row : lit) for (boolean b : row) if (b) n++;
            return n;
        }

        boolean at(int x, int y) {
            return y >= 0 && y < lit.length && x >= 0 && x < lit[0].length ? lit[y][x] : background;
        }

        /** Grows the window by one pixel on each side; the background itself is enhanced too (it may flip). */
        Image enhance(boolean[] algorithm) {
            int h = lit.length + 2, w = lit[0].length + 2;
            boolean[][] next = new boolean[h][w];
            for (int y = 0; y < h; y++)
                for (int x = 0; x < w; x++) {
                    int index = 0;
                    for (int dy = -1; dy <= 1; dy++)
                        for (int dx = -1; dx <= 1; dx++) index = index * 2 + (at(x - 1 + dx, y - 1 + dy) ? 1 : 0);
                    next[y][x] = algorithm[index];
                }
            return new Image(next, offset + 1, algorithm[background ? 511 : 0]);
        }
    }

    private boolean[] algorithm;
    private Image start, afterTwo;

    @Override
    public Object part1(List<String> input) {
        algorithm = new boolean[512];
        for (int i = 0; i < 512; i++) algorithm[i] = input.get(0).charAt(i) == '#';
        List<String> rows = input.subList(2, input.size()).stream().filter(s -> !s.isBlank()).toList();
        boolean[][] lit = new boolean[rows.size()][rows.get(0).length()];
        for (int y = 0; y < rows.size(); y++)
            for (int x = 0; x < rows.get(y).length(); x++) lit[y][x] = rows.get(y).charAt(x) == '#';
        start = new Image(lit, 0, false);
        afterTwo = start.enhance(algorithm).enhance(algorithm);
        return afterTwo.count();
    }

    @Override
    public Object part2(List<String> input) {
        Image image = afterTwo;
        for (int i = 2; i < 50; i++) image = image.enhance(algorithm);
        if (Runner.drawingEnabled()) draw(image);
        return image.count();
    }

    /** The input, after 2 and after 50 enhancements, side by side on the same scale. */
    private void draw(Image last) {
        Image[] images = {start, afterTwo, last};
        int size = last.lit.length, cell = 2, gap = 12;
        BufferedImage canvas = Picture.canvas(3 * size * cell + 4 * gap, size * cell + 2 * gap + 22);
        Graphics2D g = Picture.graphics(canvas);
        String[] labels = {"input", "after 2 (" + afterTwo.count() + " lit)", "after 50 (" + last.count() + " lit)"};
        for (int i = 0; i < 3; i++) {
            Image image = images[i];
            Map<Point, Boolean> cells = new HashMap<>();
            int shift = last.offset - image.offset;
            for (int y = 0; y < size; y++)
                for (int x = 0; x < size; x++) cells.put(new Point(x, y), image.at(x - shift, y - shift));
            BufferedImage panel = GridDrawing.of(cells).cellSize(cell).background(Picture.NIGHT)
                    .colors(on -> on ? Picture.GOLD : new Color(25, 25, 55)).render();
            int left = gap + i * (size * cell + gap);
            g.drawImage(panel, left, gap + 22, null);
            g.setColor(Picture.SILVER);
            int inputLeft = left + last.offset * cell, inputTop = gap + 22 + last.offset * cell;
            g.drawRect(inputLeft, inputTop, start.lit[0].length * cell, start.lit.length * cell);
            Picture.text(g, labels[i], left, gap + 14, 14, Picture.TEXT);
        }
        g.dispose();
        Picture.save(20, "Trench Map",
                "Each enhancement step replaces every pixel of an infinite image by the entry of a 512-character lookup table indexed by its 3x3 neighbourhood read as a 9-bit number; "
                        + "the infinite dark background flips to light and back. How many pixels are lit after 2 steps (part 1) and after 50 steps (part 2)?",
                "Gold = lit pixels; the silver square marks the original " + start.lit.length + "x" + start.lit[0].length + " input; each panel shows the window the 50th step reaches.",
                canvas, afterTwo.count(), last.count());
    }
}
