package day19;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/** A Series of Tubes: follow a packet along a routing diagram of |, - and + lines, collecting the letters on it. */
public class Day19 implements Day {

    public static void main(String[] args) {
        Runner.run(Day19.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        return walk(input).letters;
    }

    @Override
    public Object part2(List<String> input) {
        Walk walk = walk(input);
        draw(input, walk);
        return walk.path.size();
    }

    record Walk(String letters, List<int[]> path) {
    }

    /** Go down from the only line in the top row, keep straight until a +, turn to the side that has a line, stop at the end. */
    static Walk walk(List<String> grid) {
        int row = 0, col = grid.get(0).indexOf('|'), dr = 1, dc = 0;
        StringBuilder letters = new StringBuilder();
        List<int[]> path = new ArrayList<>();
        while (at(grid, row, col) != ' ') {
            char c = at(grid, row, col);
            path.add(new int[]{row, col});
            if (Character.isLetter(c)) letters.append(c);
            if (c == '+') {
                if (at(grid, row + dc, col + dr) != ' ') {
                    int t = dr;
                    dr = dc;
                    dc = t;
                } else {
                    int t = dr;
                    dr = -dc;
                    dc = -t;
                }
            }
            row += dr;
            col += dc;
        }
        return new Walk(letters.toString(), path);
    }

    private static char at(List<String> grid, int row, int col) {
        if (row < 0 || row >= grid.size() || col < 0 || col >= grid.get(row).length()) return ' ';
        return grid.get(row).charAt(col);
    }

    /** The diagram with the packet's path coloured from start (blue) to end (red), and the letters marked. */
    private static void draw(List<String> grid, Walk walk) {
        if (!Runner.drawingEnabled()) return;
        int cell = 5, rows = grid.size(), cols = grid.stream().mapToInt(String::length).max().orElse(1);
        BufferedImage image = Picture.canvas(cols * cell, rows * cell);
        Graphics2D g = Picture.graphics(image);
        g.setColor(new Color(45, 45, 75));
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < grid.get(r).length(); c++)
                if (grid.get(r).charAt(c) != ' ') g.fillRect(c * cell, r * cell, cell, cell);
        List<int[]> path = walk.path;
        for (int i = 0; i < path.size(); i++) {
            g.setColor(Picture.heat((double) i / path.size()));
            g.fillRect(path.get(i)[1] * cell, path.get(i)[0] * cell, cell, cell);
        }
        int[] start = path.get(0), end = path.get(path.size() - 1);
        Picture.dot(g, start[1] * cell + cell / 2.0, start[0] * cell + 3, 12, Color.WHITE);
        Picture.dot(g, end[1] * cell + cell / 2.0, end[0] * cell + cell / 2.0, 12, Color.WHITE);
        for (int[] p : path) {
            char c = grid.get(p[0]).charAt(p[1]);
            if (Character.isLetter(c)) {
                double x = p[1] * cell + cell / 2.0, y = p[0] * cell + cell / 2.0;
                Picture.dot(g, x, y, 9, Picture.GOLD);
                Picture.centeredText(g, String.valueOf(c), x, y, 13, Picture.NIGHT);
            }
        }
        g.dispose();
        Picture.save(19, "A Series of Tubes",
                "A packet follows a routing diagram of lines (|, -, +) from the top edge, going straight over crossings and turning only at a + corner, until the line ends: which letters does it pass in order (part 1), and how many steps does the trip take (part 2)?",
                "The diagram (" + cols + "×" + rows + "); the path coloured from start (blue) to end (red), letters in gold, start and end as white dots.",
                image, walk.letters, path.size());
    }
}
