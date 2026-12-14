package day3;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Spiral Memory: squares numbered in a spiral; distance to square 1, and the first neighbour-sum above the input. */
public class Day3 implements Day {

    public static void main(String[] args) {
        Runner.run(Day3.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        Point p = spiral(Integer.parseInt(input.get(0).trim())).getLast();
        return Math.abs(p.x) + Math.abs(p.y);
    }

    @Override
    public Object part2(List<String> input) {
        int target = Integer.parseInt(input.get(0).trim());
        Map<Point, Integer> sums = stressTest(target);
        int answer = sums.values().stream().mapToInt(Integer::intValue).max().orElseThrow();
        draw(target, (Integer) part1(input), answer, sums);
        return answer;
    }

    /** The positions of squares 1..n, square 1 at the origin, going right, then up (y negative), left and down. */
    static List<Point> spiral(int n) {
        List<Point> points = new ArrayList<>(n);
        int x = 0, y = 0, dx = 1, dy = 0, leg = 1, done = 0, turns = 0;
        for (int i = 0; i < n; i++) {
            points.add(new Point(x, y));
            x += dx;
            y += dy;
            if (++done == leg) {
                done = 0;
                int t = dx;
                dx = dy;
                dy = -t;
                if (++turns % 2 == 0) leg++;
            }
        }
        return points;
    }

    /** Writes neighbour sums in spiral order until a value larger than the target is written. */
    static Map<Point, Integer> stressTest(int target) {
        Map<Point, Integer> values = new HashMap<>();
        values.put(new Point(0, 0), 1);
        for (Point p : spiral(1000).subList(1, 1000)) {
            int sum = 0;
            for (int dx = -1; dx <= 1; dx++)
                for (int dy = -1; dy <= 1; dy++) sum += values.getOrDefault(new Point(p.x + dx, p.y + dy), 0);
            values.put(p, sum);
            if (sum > target) return values;
        }
        throw new IllegalStateException("Not found");
    }

    /** The whole spiral up to the input square coloured by number, its Manhattan path home, and the part 2 sums. */
    private static void draw(int target, int part1, int part2, Map<Point, Integer> sums) {
        if (!Runner.drawingEnabled()) return;
        List<Point> points = spiral(target);
        int radius = points.stream().mapToInt(p -> Math.max(Math.abs(p.x), Math.abs(p.y))).max().orElseThrow();
        int cell = 2, side = (2 * radius + 1) * cell;
        int margin = 24;
        BufferedImage image = Picture.canvas(side + 2 * margin, side + 2 * margin);
        Graphics2D g = Picture.graphics(image);
        g.translate(margin, margin);
        for (int i = 0; i < points.size(); i++) {
            Point p = points.get(i);
            g.setColor(Picture.heat(Math.sqrt((double) i / points.size())).darker().darker());
            g.fillRect((p.x + radius) * cell, (p.y + radius) * cell, cell, cell);
        }
        Point end = points.getLast();
        double ox = (radius + 0.5) * cell;
        Picture.line(g, (end.x + radius + 0.5) * cell, (end.y + radius + 0.5) * cell, ox, (end.y + radius + 0.5) * cell, Picture.GOLD, 4f);
        Picture.line(g, ox, (end.y + radius + 0.5) * cell, ox, ox, Picture.GOLD, 4f);
        Picture.dot(g, (end.x + radius + 0.5) * cell, (end.y + radius + 0.5) * cell, 9, Picture.GOLD);
        Picture.dot(g, ox, ox, 9, Color.WHITE);
        Picture.text(g, "square " + target, (end.x + radius) * cell + 16, (end.y + radius) * cell - 16, 20, Picture.GOLD);
        // the part 2 values around square 1, enlarged
        int box = 64, n = sums.keySet().stream().mapToInt(p -> Math.max(Math.abs(p.x), Math.abs(p.y))).max().orElseThrow();
        int w = (2 * n + 1) * box;
        int bx = (int) ox - w / 2, by = (int) ox - w / 2;
        g.setColor(Picture.alpha(Picture.NIGHT, 235));
        g.fillRect(bx - 8, by - 8, w + 16, w + 16);
        double logMax = Math.log(part2);
        sums.forEach((p, v) -> {
            int x = bx + (p.x + n) * box, y = by + (p.y + n) * box;
            g.setColor(v == part2 ? Picture.GOLD : Picture.heat(Math.log(v) / logMax).darker());
            g.fillRect(x + 1, y + 1, box - 2, box - 2);
            Picture.centeredText(g, String.valueOf(v), x + box / 2.0, y + box / 2.0, v >= 100000 ? 11 : 13, v == part2 ? Color.BLACK : Color.WHITE);
        });
        g.dispose();
        Picture.save(3, "Spiral Memory",
                "Squares numbered 1, 2, 3, ... spiral outward from the centre: find the Manhattan distance from square " + target + " to square 1 (part 1), and, if each square instead gets the sum of its already filled neighbours, the first value larger than " + target + " (part 2).",
                "Background: the spiral coloured by square number; gold: the shortest path from square " + target + " to square 1; centre: the neighbour sums.",
                image, part1, part2);
    }
}
