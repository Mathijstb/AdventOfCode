package day21;

import aoc.Day;
import aoc.Runner;

import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Fractal Art: grow a pixel image by replacing every 2x2 or 3x3 square with the output of the matching rule. */
public class Day21 implements Day {

    static final String START = ".#./..#/###";

    public static void main(String[] args) {
        Runner.run(Day21.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        return count(enhance(rules(input), 5).get(5));
    }

    @Override
    public Object part2(List<String> input) {
        List<char[][]> images = enhance(rules(input), 18);
        draw(images);
        return count(images.get(18));
    }

    /** Every rotation and flip of every rule's input pattern, mapped to its output. */
    public static Map<String, String> rules(List<String> input) {
        Map<String, String> rules = new HashMap<>();
        for (String line : input) {
            if (line.isBlank()) continue;
            String[] parts = line.split(" => ");
            char[][] pattern = grid(parts[0]);
            for (int flip = 0; flip < 2; flip++) {
                for (int turn = 0; turn < 4; turn++) {
                    rules.put(text(pattern), parts[1]);
                    pattern = rotate(pattern);
                }
                pattern = flip(pattern);
            }
        }
        return rules;
    }

    /** The image after 0, 1, ..., iterations enhancements. */
    public static List<char[][]> enhance(Map<String, String> rules, int iterations) {
        List<char[][]> images = new ArrayList<>();
        images.add(grid(START));
        for (int i = 0; i < iterations; i++) {
            char[][] image = images.get(i);
            int size = image.length, block = size % 2 == 0 ? 2 : 3, blocks = size / block, out = block + 1;
            char[][] next = new char[blocks * out][blocks * out];
            for (int br = 0; br < blocks; br++) {
                for (int bc = 0; bc < blocks; bc++) {
                    char[][] square = new char[block][block];
                    for (int r = 0; r < block; r++)
                        System.arraycopy(image[br * block + r], bc * block, square[r], 0, block);
                    String result = rules.get(text(square));
                    if (result == null) throw new IllegalStateException("No rule for " + text(square));
                    char[][] replacement = grid(result);
                    for (int r = 0; r < out; r++)
                        System.arraycopy(replacement[r], 0, next[br * out + r], bc * out, out);
                }
            }
            images.add(next);
        }
        return images;
    }

    public static long count(char[][] image) {
        long on = 0;
        for (char[] row : image) for (char c : row) if (c == '#') on++;
        return on;
    }

    static char[][] grid(String text) {
        return Arrays.stream(text.split("/")).map(String::toCharArray).toArray(char[][]::new);
    }

    static String text(char[][] grid) {
        StringBuilder sb = new StringBuilder();
        for (char[] row : grid) {
            if (!sb.isEmpty()) sb.append('/');
            sb.append(row);
        }
        return sb.toString();
    }

    static char[][] rotate(char[][] g) {
        int n = g.length;
        char[][] r = new char[n][n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) r[j][n - 1 - i] = g[i][j];
        return r;
    }

    static char[][] flip(char[][] g) {
        int n = g.length;
        char[][] r = new char[n][n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) r[i][n - 1 - j] = g[i][j];
        return r;
    }

    /** The image after 18 iterations (each pixel the share of a 3x3 block that is on), next to iterations 0 to 8. */
    private static void draw(List<char[][]> images) {
        if (!Runner.drawingEnabled()) return;
        char[][] last = images.get(18);
        int crop = 243, px = 3, big = crop * px, tile = 236, gap = 14, pad = 24, row = tile + gap + 22;
        BufferedImage image = Picture.canvas(big + 2 * pad + 3 * (tile + gap), Math.max(big, 3 * row) + 2 * pad + 30);
        Graphics2D g = Picture.graphics(image);
        g.setColor(Picture.GOLD);
        for (int r = 0; r < crop; r++)
            for (int c = 0; c < crop; c++)
                if (last[r][c] == '#') g.fillRect(pad + c * px, pad + 30 + r * px, px, px);
        Picture.text(g, "after 18 iterations (2187x2187, " + count(last) + " on): top-left 243x243", pad, pad + 18, 15, Picture.GOLD);
        for (int i = 0; i <= 8; i++) {
            char[][] img = images.get(i);
            int x0 = big + 2 * pad + (i % 3) * (tile + gap), y0 = pad + 30 + (i / 3) * row - 22;
            int cell = (tile - 10) / img.length, side = cell * img.length;
            Picture.text(g, i + ": " + img.length + "x" + img.length + ", " + count(img) + " on", x0, y0 + 14, 13, Picture.TEXT);
            int ox = x0, oy = y0 + 22;
            int block = img.length % 2 == 0 ? 2 : 3;
            for (int r = 0; r < img.length; r++)
                for (int c = 0; c < img.length; c++) {
                    g.setColor(img[r][c] == '#' ? Picture.GOLD : new Color(40, 40, 70));
                    g.fillRect(ox + c * cell, oy + r * cell, Math.max(1, cell - 1), Math.max(1, cell - 1));
                }
            if (cell >= 8) {
                g.setColor(Picture.GREEN);
                for (int k = 0; k <= img.length; k += block) {
                    g.fillRect(ox + k * cell - 1, oy, 1, side);
                    g.fillRect(ox, oy + k * cell - 1, side, 1);
                }
            }
        }
        g.dispose();
        Picture.save(21, "Fractal Art",
                "Starting from a 3x3 pixel pattern, the image is repeatedly cut into 2x2 squares (if its size is even) or else 3x3 squares, and each square is replaced by a 3x3 or 4x4 square from a rule book whose patterns may be rotated or flipped to match: how many pixels are on after 5 iterations (part 1) and after 18 (part 2)?",
                "Right: iterations 0-8, green lines showing the squares the next step cuts the image into. Left: one corner of the image after 18 iterations.",
                image, count(images.get(5)), count(last));
    }
}
