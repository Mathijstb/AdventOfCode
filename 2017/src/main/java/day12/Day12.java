package day12;

import aoc.Day;
import aoc.Parse;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Digital Plumber: programs connected by pipes; the size of 0's group and the number of groups. */
public class Day12 implements Day {

    public static void main(String[] args) {
        Runner.run(Day12.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        return groups(pipes(input)).stream().filter(g -> g.contains(0)).findFirst().orElseThrow().size();
    }

    @Override
    public Object part2(List<String> input) {
        Map<Integer, List<Integer>> pipes = pipes(input);
        List<List<Integer>> groups = groups(pipes);
        draw(pipes, groups, (Integer) part1(input));
        return groups.size();
    }

    static Map<Integer, List<Integer>> pipes(List<String> input) {
        Map<Integer, List<Integer>> pipes = new HashMap<>();
        for (String line : input) {
            if (line.isBlank()) continue;
            List<Integer> n = Parse.ints(line);
            pipes.put(n.get(0), n.subList(1, n.size()));
        }
        return pipes;
    }

    /** The connected groups, each in breadth-first order from its lowest program. */
    static List<List<Integer>> groups(Map<Integer, List<Integer>> pipes) {
        List<List<Integer>> groups = new ArrayList<>();
        Map<Integer, Boolean> seen = new HashMap<>();
        pipes.keySet().stream().sorted().forEach(start -> {
            if (seen.containsKey(start)) return;
            List<Integer> group = new ArrayList<>();
            Deque<Integer> queue = new ArrayDeque<>(List.of(start));
            seen.put(start, true);
            while (!queue.isEmpty()) {
                int p = queue.poll();
                group.add(p);
                for (int q : pipes.get(p)) if (seen.putIfAbsent(q, true) == null) queue.add(q);
            }
            groups.add(group);
        });
        return groups;
    }

    /** Every group as a little network, laid out in rings by distance from its first program; 0's group in gold. */
    private static void draw(Map<Integer, List<Integer>> pipes, List<List<Integer>> groups, int part1) {
        if (!Runner.drawingEnabled()) return;
        List<List<Integer>> sorted = new ArrayList<>(groups);
        sorted.sort(Comparator.comparingInt((List<Integer> g) -> g.contains(0) ? 0 : 1).thenComparing(g -> -g.size()));
        int width = 1500, pad = 10, largest = groups.stream().mapToInt(List::size).max().orElse(2);
        Map<Integer, double[]> position = new HashMap<>();
        Map<List<Integer>, double[]> centres = new HashMap<>();
        double x = pad, y = pad, rowHeight = 0;
        for (List<Integer> group : sorted) {
            double r = radius(group.size());
            if (x + 2 * r > width - pad) {
                x = pad;
                y += rowHeight;
                rowHeight = 0;
            }
            centres.put(group, new double[]{x + r, y + r});
            x += 2 * r;
            rowHeight = Math.max(rowHeight, 2 * r);
        }
        int height = (int) (y + rowHeight + pad);
        BufferedImage image = Picture.canvas(width, height);
        Graphics2D g = Picture.graphics(image);
        for (List<Integer> group : sorted) {
            double[] c = centres.get(group);
            layout(pipes, group, c[0], c[1], radius(group.size()) - 6, position);
        }
        for (List<Integer> group : sorted) {
            boolean zero = group.contains(0);
            Color color = zero ? Picture.GOLD : Picture.heat(0.55 * Math.log(group.size()) / Math.log(largest));
            for (int p : group)
                for (int q : pipes.get(p))
                    if (p < q) {
                        double[] a = position.get(p), b = position.get(q);
                        Picture.line(g, a[0], a[1], b[0], b[1], Picture.alpha(color, zero ? 110 : 90), zero ? 1.2f : 1f);
                    }
            for (int p : group) {
                double[] a = position.get(p);
                Picture.dot(g, a[0], a[1], zero ? 3 : 2, color);
            }
        }
        double[] zero = position.get(0);
        Picture.dot(g, zero[0], zero[1], 6, Color.WHITE);
        g.dispose();
        Picture.save(12, "Digital Plumber",
                "Programs are joined by two-way pipes: how many programs are in the group connected to program 0 (part 1), and how many separate groups are there in total (part 2)?",
                "Every cluster is one of the " + groups.size() + " groups (dots are programs, lines are pipes), placed in rings by the number of pipes from its first program; the gold one is the group of program 0 (white dot), "
                        + part1 + " programs; the others go from blue (one program) to green (" + largest + ").",
                image, part1, groups.size());
    }

    private static double radius(int size) {
        return 9 * Math.sqrt(size) + 8;
    }

    /** Places the programs of a group on rings around a centre, one ring per pipe distance from the first program. */
    private static void layout(Map<Integer, List<Integer>> pipes, List<Integer> group, double cx, double cy, double r,
                               Map<Integer, double[]> position) {
        Map<Integer, Integer> distance = new HashMap<>();
        distance.put(group.get(0), 0);
        for (int p : group) for (int q : pipes.get(p)) distance.putIfAbsent(q, distance.get(p) + 1);
        int max = distance.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        Map<Integer, List<Integer>> rings = new HashMap<>();
        for (int p : group) rings.computeIfAbsent(distance.get(p), k -> new ArrayList<>()).add(p);
        rings.forEach((d, ring) -> {
            double rr = max == 0 ? 0 : r * d / max;
            for (int i = 0; i < ring.size(); i++) {
                double a = 2 * Math.PI * i / ring.size() + d * 0.7;
                position.put(ring.get(i), new double[]{cx + rr * Math.cos(a), cy + rr * Math.sin(a)});
            }
        });
    }
}
