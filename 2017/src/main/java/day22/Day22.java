package day22;

import aoc.Day;
import aoc.Runner;

import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

/** Sporifica Virus: a virus carrier walks an infinite grid, turning and changing node states as it goes. */
public class Day22 implements Day {

    static final int CLEAN = 0, WEAKENED = 1, INFECTED = 2, FLAGGED = 3;
    private static final int SIZE = 1501;

    public static void main(String[] args) {
        Runner.run(Day22.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        return run(input, 10_000, false).infections;
    }

    @Override
    public Object part2(List<String> input) {
        Result result = run(input, 10_000_000, true);
        draw(run(input, 10_000, false), result, input.size());
        return result.infections;
    }

    /** The node states at the end, the number of bursts that infected a node, and how often each node was visited. */
    record Result(byte[][] grid, int infections, int[][] visits) {
    }

    /**
     * Simple rules: clean -> infected -> clean. Evolved rules: clean -> weakened -> infected -> flagged -> clean.
     * Turn left on clean, right on infected, reverse on flagged, keep going on weakened.
     */
    static Result run(List<String> input, int bursts, boolean evolved) {
        List<String> map = input.stream().filter(l -> !l.isBlank()).toList();
        byte[][] grid = new byte[SIZE][SIZE];
        int[][] visits = new int[SIZE][SIZE];
        int offset = SIZE / 2 - map.size() / 2;
        for (int r = 0; r < map.size(); r++)
            for (int c = 0; c < map.get(r).length(); c++)
                if (map.get(r).charAt(c) == '#') grid[r + offset][c + offset] = INFECTED;
        int row = SIZE / 2, col = SIZE / 2, dr = -1, dc = 0, infections = 0, step = evolved ? 1 : 2;
        for (int burst = 0; burst < bursts; burst++) {
            int state = grid[row][col];
            int t;
            switch (state) {
                case CLEAN -> { t = dr; dr = -dc; dc = t; }
                case INFECTED -> { t = dr; dr = dc; dc = -t; }
                case FLAGGED -> { dr = -dr; dc = -dc; }
                default -> { }
            }
            state = (state + step) % 4;
            if (state == INFECTED) infections++;
            grid[row][col] = (byte) state;
            visits[row][col]++;
            row += dr;
            col += dc;
        }
        return new Result(grid, infections, visits);
    }

    /** The grid after part 1 and after part 2, each cropped to the nodes the carrier visited. */
    private static void draw(Result simple, Result evolved, int mapSize) {
        if (!Runner.drawingEnabled()) return;
        int panel = 720, gap = 40, top = 40, pad = 16;
        BufferedImage image = Picture.canvas(2 * panel + gap + 2 * pad, panel + top + pad);
        Graphics2D g = Picture.graphics(image);
        Result[] results = {simple, evolved};
        String[] titles = {"part 1: after 10,000 bursts (simple rules)", "part 2: after 10,000,000 bursts (evolved rules)"};
        Color[] colours = {Picture.NIGHT, new Color(70, 130, 255), Picture.GOLD, new Color(255, 70, 70)};
        for (int k = 0; k < 2; k++) {
            Result result = results[k];
            int minR = SIZE, maxR = 0, minC = SIZE, maxC = 0;
            for (int r = 0; r < SIZE; r++)
                for (int c = 0; c < SIZE; c++)
                    if (result.visits[r][c] > 0 || result.grid[r][c] != CLEAN) {
                        minR = Math.min(minR, r); maxR = Math.max(maxR, r);
                        minC = Math.min(minC, c); maxC = Math.max(maxC, c);
                    }
            int span = Math.max(maxR - minR, maxC - minC) + 1;
            double cell = (double) panel / span;
            int x0 = pad + k * (panel + gap), y0 = top;
            for (int r = minR; r <= maxR; r++)
                for (int c = minC; c <= maxC; c++) {
                    int state = result.grid[r][c];
                    if (state == CLEAN && result.visits[r][c] == 0) continue;
                    g.setColor(state == CLEAN ? new Color(40, 40, 72) : colours[state]);
                    g.fillRect((int) (x0 + (c - minC) * cell), (int) (y0 + (r - minR) * cell), (int) Math.ceil(cell), (int) Math.ceil(cell));
                }
            int m0 = SIZE / 2 - mapSize / 2;
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2.5f));
            g.drawRect((int) (x0 + (m0 - minC) * cell), (int) (y0 + (m0 - minR) * cell), (int) (mapSize * cell), (int) (mapSize * cell));
            Picture.text(g, titles[k] + ": " + span + "x" + span + " nodes", x0, 24, 14, Picture.TEXT);
        }
        g.dispose();
        Picture.save(22, "Sporifica Virus",
                "A virus carrier walks an infinite grid, turning left on a clean node and right on an infected one and then flipping that node's state (part 2 adds weakened and flagged states: clean > weakened > infected > flagged > clean, going straight on weakened and back on flagged): how many of its bursts infect a node in 10,000 bursts (part 1) and in 10,000,000 bursts with the extra states (part 2)?",
                "Node states at the end: infected gold, weakened blue, flagged red, visited but clean dark; the white square is the starting map.",
                image, simple.infections, evolved.infections);
    }
}
