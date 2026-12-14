package day2;

import aoc.Day;
import aoc.Parse;
import aoc.Runner;
import drawing.Picture;
import drawUtils.GridDrawing;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Corruption Checksum: per row the difference between max and min, and the quotient of the evenly dividing pair. */
public class Day2 implements Day {

    public static void main(String[] args) {
        Runner.run(Day2.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        int sum = 0;
        for (String line : input) {
            int[] row = Parse.intArray(line);
            sum += max(row) - min(row);
        }
        return sum;
    }

    @Override
    public Object part2(List<String> input) {
        int sum = 0;
        for (String line : input) {
            int[] pair = dividingPair(Parse.intArray(line));
            sum += pair[0] / pair[1];
        }
        draw(input, (Integer) part1(input), sum);
        return sum;
    }

    /** The indices are returned as values: {dividend, divisor, index of dividend, index of divisor}. */
    static int[] dividingPair(int[] row) {
        for (int i = 0; i < row.length; i++)
            for (int j = 0; j < row.length; j++)
                if (i != j && row[i] % row[j] == 0) return new int[]{row[i], row[j], i, j};
        throw new IllegalStateException("No evenly dividing pair");
    }

    private static int max(int[] row) {
        return java.util.Arrays.stream(row).max().orElseThrow();
    }

    private static int min(int[] row) {
        return java.util.Arrays.stream(row).min().orElseThrow();
    }

    /** The spreadsheet as a heat map: min and max of every row outlined, the dividing pair joined by a gold line. */
    private static void draw(List<String> input, int part1, int part2) {
        if (!Runner.drawingEnabled()) return;
        int size = 56;
        Map<Point, Integer> cells = new HashMap<>();
        int top = 0;
        for (int y = 0; y < input.size(); y++) {
            int[] row = Parse.intArray(input.get(y));
            for (int x = 0; x < row.length; x++) cells.put(new Point(x, y), row[x]);
            top = Math.max(top, max(row));
        }
        double logTop = Math.log(top);
        BufferedImage image = GridDrawing.of(cells).cellSize(size).background(Picture.NIGHT)
                .colors(v -> Picture.alpha(Picture.heat(Math.log(v) / logTop), 255).darker()).render();
        Graphics2D g = Picture.graphics(image);
        for (int y = 0; y < input.size(); y++) {
            int[] row = Parse.intArray(input.get(y));
            int min = min(row), max = max(row);
            int[] pair = dividingPair(row);
            for (int x = 0; x < row.length; x++) {
                Picture.centeredText(g, String.valueOf(row[x]), x * size + size / 2.0, y * size + size / 2.0, 13, Color.WHITE);
                if (row[x] == min || row[x] == max) {
                    g.setColor(row[x] == max ? new Color(255, 80, 80) : new Color(100, 180, 255));
                    g.setStroke(new BasicStroke(3));
                    g.drawRect(x * size + 2, y * size + 2, size - 4, size - 4);
                }
            }
            double y0 = y * size + size * 0.82;
            Picture.line(g, pair[2] * size + size / 2.0, y0, pair[3] * size + size / 2.0, y0, Picture.GOLD, 3f);
            Picture.dot(g, pair[2] * size + size / 2.0, y0, 4, Picture.GOLD);
            Picture.dot(g, pair[3] * size + size / 2.0, y0, 4, Picture.GOLD);
        }
        g.dispose();
        Picture.save(2, "Corruption Checksum",
                "For every row of a spreadsheet of numbers take the largest minus the smallest value (part 1), or the quotient of the only two values that divide evenly (part 2), and add these up over all rows.",
                "Red: largest value of the row; blue: smallest; gold line: the two values that divide evenly.",
                image, part1, part2);
    }
}
