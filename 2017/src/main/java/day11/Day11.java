package day11;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Hex Ed: follow steps on a hex grid; the distance at the end and the furthest distance on the way. */
public class Day11 implements Day {

    /** Cube coordinates (x + y + z = 0) of the six directions of a hex grid with flat tops. */
    private static final Map<String, int[]> DIRECTIONS = Map.of(
            "n", new int[]{0, 1, -1}, "s", new int[]{0, -1, 1},
            "ne", new int[]{1, 0, -1}, "sw", new int[]{-1, 0, 1},
            "nw", new int[]{-1, 1, 0}, "se", new int[]{1, -1, 0});

    public static void main(String[] args) {
        Runner.run(Day11.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        List<int[]> path = walk(input.get(0));
        return distance(path.getLast());
    }

    @Override
    public Object part2(List<String> input) {
        List<int[]> path = walk(input.get(0));
        int answer = path.stream().mapToInt(Day11::distance).max().orElse(0);
        draw(path, distance(path.getLast()), answer);
        return answer;
    }

    /** All positions from the start to the end of the walk. */
    static List<int[]> walk(String steps) {
        List<int[]> path = new ArrayList<>();
        int[] p = {0, 0, 0};
        path.add(p.clone());
        for (String step : steps.trim().split(",")) {
            int[] d = DIRECTIONS.get(step);
            for (int i = 0; i < 3; i++) p[i] += d[i];
            path.add(p.clone());
        }
        return path;
    }

    static int distance(int[] p) {
        return Math.max(Math.abs(p[0]), Math.max(Math.abs(p[1]), Math.abs(p[2])));
    }

    /** The walk on the hex grid coloured by time, with the hexagons of the final and the furthest distance. */
    private static void draw(List<int[]> path, int part1, int part2) {
        if (!Runner.drawingEnabled()) return;
        double minX = 0, maxX = 0, minY = 0, maxY = 0;
        for (int[] p : path) {
            double[] xy = pixel(p);
            minX = Math.min(minX, xy[0]);
            maxX = Math.max(maxX, xy[0]);
            minY = Math.min(minY, xy[1]);
            maxY = Math.max(maxY, xy[1]);
        }
        for (int[] corner : corners(part2)) {
            double[] xy = pixel(corner);
            minX = Math.min(minX, xy[0]);
            maxX = Math.max(maxX, xy[0]);
            minY = Math.min(minY, xy[1]);
            maxY = Math.max(maxY, xy[1]);
        }
        double scale = 900 / Math.max(maxX - minX, maxY - minY);
        int pad = 40, w = (int) ((maxX - minX) * scale) + 2 * pad, h = (int) ((maxY - minY) * scale) + 2 * pad;
        BufferedImage image = Picture.canvas(w, h);
        Graphics2D g = Picture.graphics(image);
        double ox = pad - minX * scale, oy = pad - minY * scale;
        hexagon(g, part2, ox, oy, scale, Picture.alpha(Picture.SILVER, 160), "furthest: " + part2);
        hexagon(g, part1, ox, oy, scale, Picture.GOLD, "end: " + part1);
        for (int i = 1; i < path.size(); i++) {
            double[] a = pixel(path.get(i - 1)), b = pixel(path.get(i));
            Picture.line(g, ox + a[0] * scale, oy + a[1] * scale, ox + b[0] * scale, oy + b[1] * scale,
                    Picture.heat((double) i / path.size()), 1.6f);
        }
        int far = 0;
        for (int i = 0; i < path.size(); i++) if (distance(path.get(i)) == part2) far = i;
        double[] f = pixel(path.get(far)), e = pixel(path.getLast());
        Picture.dot(g, ox, oy, 7, Color.WHITE);
        Picture.dot(g, ox + f[0] * scale, oy + f[1] * scale, 7, Picture.SILVER);
        Picture.dot(g, ox + e[0] * scale, oy + e[1] * scale, 7, Picture.GOLD);
        Picture.text(g, "start", ox + 10, oy + 5, 15, Color.WHITE);
        g.dispose();
        Picture.save(11, "Hex Ed",
                "Follow a list of steps (n, ne, se, s, sw, nw) on a hexagonal grid: how many steps away from the start do you end up (part 1), and what is the furthest you ever got (part 2)?",
                "The " + (path.size() - 1) + " steps coloured from blue (first) to red (last); every hex on the gold hexagon is " + part1
                        + " steps from the start, on the silver one " + part2 + ".",
                image, part1, part2);
    }

    private static double[] pixel(int[] p) {
        return new double[]{1.5 * p[0], Math.sqrt(3) * (p[2] + p[0] / 2.0)};
    }

    private static List<int[]> corners(int d) {
        String[] order = {"n", "ne", "se", "s", "sw", "nw"};
        List<int[]> corners = new ArrayList<>();
        for (String dir : order) {
            int[] v = DIRECTIONS.get(dir);
            corners.add(new int[]{v[0] * d, v[1] * d, v[2] * d});
        }
        return corners;
    }

    private static void hexagon(Graphics2D g, int d, double ox, double oy, double scale, Color color, String label) {
        Path2D hex = new Path2D.Double();
        List<int[]> corners = corners(d);
        for (int i = 0; i < corners.size(); i++) {
            double[] xy = pixel(corners.get(i));
            if (i == 0) hex.moveTo(ox + xy[0] * scale, oy + xy[1] * scale);
            else hex.lineTo(ox + xy[0] * scale, oy + xy[1] * scale);
        }
        hex.closePath();
        g.setColor(color);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{8, 6}, 0));
        g.draw(hex);
        double[] top = pixel(corners.get(0));
        Picture.text(g, label, ox + top[0] * scale + 8, oy + top[1] * scale + 18, 15, color);
    }
}
