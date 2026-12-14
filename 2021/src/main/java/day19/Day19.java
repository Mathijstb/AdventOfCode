package day19;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Beacon Scanner: place every scanner (position and one of 24 rotations) by matching 12 shared beacons. */
public class Day19 implements Day {

    public static void main(String[] args) {
        Runner.run(Day19.class, args);
    }

    record P(int x, int y, int z) {
        P minus(P o) {
            return new P(x - o.x, y - o.y, z - o.z);
        }

        P plus(P o) {
            return new P(x + o.x, y + o.y, z + o.z);
        }

        int manhattan(P o) {
            return Math.abs(x - o.x) + Math.abs(y - o.y) + Math.abs(z - o.z);
        }

        /** One of the 24 rotations: 6 directions for the x axis times 4 turns around it. */
        P rotate(int r) {
            P p = switch (r / 4) {
                case 0 -> this;
                case 1 -> new P(-x, -y, z);
                case 2 -> new P(y, -x, z);
                case 3 -> new P(-y, x, z);
                case 4 -> new P(z, y, -x);
                default -> new P(-z, y, x);
            };
            for (int i = 0; i < r % 4; i++) p = new P(p.x, -p.z, p.y);
            return p;
        }
    }

    /** The scanners in scanner 0's frame: their positions, their beacons, and which scanner placed which. */
    static final class Map3D {
        final List<List<P>> reports = new ArrayList<>();
        final P[] positions;
        final List<List<P>> beacons = new ArrayList<>();
        final int[] placedBy;
        final Set<P> all = new HashSet<>();

        Map3D(List<String> input) {
            for (String line : input) {
                if (line.startsWith("---")) reports.add(new ArrayList<>());
                else if (!line.isBlank()) {
                    String[] v = line.split(",");
                    reports.get(reports.size() - 1).add(new P(Integer.parseInt(v[0]), Integer.parseInt(v[1]), Integer.parseInt(v[2])));
                }
            }
            int n = reports.size();
            positions = new P[n];
            placedBy = new int[n];
            for (int i = 0; i < n; i++) beacons.add(null);
            positions[0] = new P(0, 0, 0);
            placedBy[0] = -1;
            beacons.set(0, reports.get(0));
            ArrayDeque<Integer> queue = new ArrayDeque<>(List.of(0));
            while (!queue.isEmpty()) {
                int known = queue.poll();
                for (int other = 0; other < n; other++) {
                    if (positions[other] != null) continue;
                    if (place(known, other)) {
                        placedBy[other] = known;
                        queue.add(other);
                    }
                }
            }
            for (int i = 0; i < n; i++) {
                if (positions[i] == null) throw new IllegalStateException("Scanner " + i + " could not be placed");
                all.addAll(beacons.get(i));
            }
        }

        /** Tries every rotation of the other scanner; 12 beacons with the same offset fix its position. */
        private boolean place(int known, int other) {
            Set<P> fixed = new HashSet<>(beacons.get(known));
            for (int r = 0; r < 24; r++) {
                List<P> rotated = new ArrayList<>();
                for (P p : reports.get(other)) rotated.add(p.rotate(r));
                Map<P, Integer> offsets = new HashMap<>();
                for (P a : beacons.get(known))
                    for (P b : rotated) {
                        P offset = a.minus(b);
                        if (offsets.merge(offset, 1, Integer::sum) == 12) {
                            List<P> moved = rotated.stream().map(p -> p.plus(offset)).toList();
                            if (moved.stream().filter(fixed::contains).count() < 12) continue;
                            positions[other] = offset;
                            beacons.set(other, moved);
                            return true;
                        }
                    }
            }
            return false;
        }
    }

    private Map3D map;

    @Override
    public Object part1(List<String> input) {
        map = new Map3D(input);
        return map.all.size();
    }

    @Override
    public Object part2(List<String> input) {
        int max = 0, far1 = 0, far2 = 0;
        for (int i = 0; i < map.positions.length; i++)
            for (int j = 0; j < map.positions.length; j++)
                if (map.positions[i].manhattan(map.positions[j]) > max) {
                    max = map.positions[i].manhattan(map.positions[j]);
                    far1 = i;
                    far2 = j;
                }
        if (Runner.drawingEnabled()) draw(map, far1, far2, max);
        return max;
    }

    /** A turned 3D view: beacons shaded by depth, scanners linked to the scanner that placed them, the farthest pair in red. */
    private static void draw(Map3D map, int far1, int far2, int distance) {
        int size = 1000;
        double yaw = Math.toRadians(35), pitch = Math.toRadians(25);
        List<P> points = new ArrayList<>(map.all);
        points.addAll(List.of(map.positions));
        double[] min = {Double.MAX_VALUE, Double.MAX_VALUE}, max = {-Double.MAX_VALUE, -Double.MAX_VALUE};
        for (P p : points) {
            double[] s = project(p, yaw, pitch);
            for (int k = 0; k < 2; k++) {
                min[k] = Math.min(min[k], s[k]);
                max[k] = Math.max(max[k], s[k]);
            }
        }
        double scale = (size - 60) / Math.max(max[0] - min[0], max[1] - min[1]);
        int width = (int) ((max[0] - min[0]) * scale) + 60, height = (int) ((max[1] - min[1]) * scale) + 60;
        BufferedImage image = Picture.canvas(width, height);
        Graphics2D g = Picture.graphics(image);
        java.util.function.Function<P, double[]> screen = p -> {
            double[] s = project(p, yaw, pitch);
            return new double[]{30 + (s[0] - min[0]) * scale, 30 + (s[1] - min[1]) * scale, s[2]};
        };
        double minDepth = Double.MAX_VALUE, maxDepth = -Double.MAX_VALUE;
        for (P p : map.all) {
            minDepth = Math.min(minDepth, screen.apply(p)[2]);
            maxDepth = Math.max(maxDepth, screen.apply(p)[2]);
        }
        for (int i = 0; i < map.positions.length; i++) {
            if (map.placedBy[i] < 0) continue;
            double[] a = screen.apply(map.positions[i]), b = screen.apply(map.positions[map.placedBy[i]]);
            Picture.line(g, a[0], a[1], b[0], b[1], Picture.alpha(Picture.GREEN, 150), 2f);
        }
        double lo = minDepth, range = Math.max(1, maxDepth - minDepth);
        map.all.stream().sorted(Comparator.comparingDouble(p -> -screen.apply(p)[2])).forEach(p -> {
            double[] s = screen.apply(p);
            double near = 1 - (s[2] - lo) / range;
            Picture.dot(g, s[0], s[1], 1.6 + 1.6 * near, Picture.alpha(Picture.GOLD, (int) (90 + 165 * near)));
        });
        double[] f1 = screen.apply(map.positions[far1]), f2 = screen.apply(map.positions[far2]);
        float[] dash = {8f, 6f};
        g.setColor(new Color(255, 80, 80));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, dash, 0f));
        g.draw(new java.awt.geom.Line2D.Double(f1[0], f1[1], f2[0], f2[1]));
        for (int i = 0; i < map.positions.length; i++) {
            double[] s = screen.apply(map.positions[i]);
            Color color = i == far1 || i == far2 ? new Color(255, 80, 80) : i == 0 ? Color.WHITE : Picture.GREEN;
            Picture.dot(g, s[0], s[1], 6, color);
            Picture.text(g, String.valueOf(i), s[0] + 7, s[1] - 5, 11, Picture.TEXT);
        }
        g.dispose();
        Picture.save(19, "Beacon Scanner",
                map.positions.length + " scanners each report the beacons within 1000 units, relative to their own unknown position and in one of 24 unknown rotations; "
                        + "fit them together where 12 beacons overlap: how many beacons are there (part 1), and what is the largest Manhattan distance between two scanners (part 2)?",
                "Turned 3D view in scanner 0's frame (white): gold = the " + map.all.size() + " beacons, nearer ones brighter; green dots = scanners, linked to the scanner they were fitted to; "
                        + "red dashes = the two scanners farthest apart (" + far1 + " and " + far2 + ").",
                image, map.all.size(), distance);
    }

    private static double[] project(P p, double yaw, double pitch) {
        double x = p.x() * Math.cos(yaw) - p.z() * Math.sin(yaw);
        double z = p.x() * Math.sin(yaw) + p.z() * Math.cos(yaw);
        double y = p.y() * Math.cos(pitch) - z * Math.sin(pitch);
        double depth = p.y() * Math.sin(pitch) + z * Math.cos(pitch);
        return new double[]{x, -y, depth};
    }
}
