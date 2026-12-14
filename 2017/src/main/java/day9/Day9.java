package day9;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Stream Processing: score nested {groups} in a stream with <garbage> and !-cancelled characters. */
public class Day9 implements Day {

    /** The result of reading a stream: the total score and the number of garbage characters. */
    record Scan(int score, int garbage) {
    }

    public static void main(String[] args) {
        Runner.run(Day9.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        return scan(input.get(0)).score;
    }

    @Override
    public Object part2(List<String> input) {
        draw(input.get(0));
        return scan(input.get(0)).garbage;
    }

    static Scan scan(String stream) {
        int score = 0, garbage = 0, depth = 0;
        boolean inGarbage = false;
        for (int i = 0; i < stream.length(); i++) {
            char c = stream.charAt(i);
            if (inGarbage) {
                if (c == '!') i++;
                else if (c == '>') inGarbage = false;
                else garbage++;
            } else if (c == '<') inGarbage = true;
            else if (c == '{') score += ++depth;
            else if (c == '}') depth--;
        }
        return new Scan(score, garbage);
    }

    /** The groups as an icicle chart: every group a bar over its characters at its depth, garbage in white inside it. */
    private static void draw(String stream) {
        if (!Runner.drawingEnabled()) return;
        int n = stream.length(), w = 1500, row = 34, pad = 20;
        List<int[]> groups = new ArrayList<>(), garbage = new ArrayList<>();
        Deque<Integer> open = new ArrayDeque<>();
        int maxDepth = 0;
        for (int i = 0, garbageStart = -1; i < n; i++) {
            char c = stream.charAt(i);
            if (garbageStart >= 0) {
                if (c == '!') i++;
                else if (c == '>') {
                    garbage.add(new int[]{garbageStart, i, open.size()});
                    garbageStart = -1;
                }
            } else if (c == '<') garbageStart = i;
            else if (c == '{') {
                open.push(i);
                maxDepth = Math.max(maxDepth, open.size());
            } else if (c == '}') {
                int depth = open.size();
                groups.add(new int[]{open.pop(), i, depth});
            }
        }
        BufferedImage image = Picture.canvas(w + 2 * pad, maxDepth * row + 2 * pad);
        Graphics2D g = Picture.graphics(image);
        double sx = (double) w / n;
        for (int[] group : groups) {
            double x = pad + group[0] * sx, width = Math.max(1, (group[1] - group[0] + 1) * sx);
            g.setColor(Picture.heat((group[2] - 1.0) / (maxDepth - 1)));
            g.fill(new java.awt.geom.Rectangle2D.Double(x, pad + (group[2] - 1) * row, width, row - 3));
        }
        g.setColor(Color.WHITE);
        for (int[] piece : garbage) {
            double x = pad + piece[0] * sx, width = Math.max(1, (piece[1] - piece[0] + 1) * sx);
            g.fill(new java.awt.geom.Rectangle2D.Double(x, pad + piece[2] * row + row / 3.0, width, row / 3.0));
        }
        for (int d = 1; d <= maxDepth; d++) Picture.text(g, String.valueOf(d), 2, pad + (d - 1) * row + row / 2.0 + 4, 11, Picture.TEXT);
        g.dispose();
        Scan scan = scan(stream);
        Picture.save(9, "Stream Processing",
                "In a stream of nested {groups} with <garbage> where ! cancels the next character, add up the depth of every group (part 1), and count the non-cancelled characters inside garbage (part 2).",
                "Every bar is one of the " + groups.size() + " groups, spanning its part of the " + n + "-character stream at its depth (score = depth: blue 1 to red " + maxDepth + "); white pieces are garbage.",
                image, scan.score, scan.garbage);
    }
}
