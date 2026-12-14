package day20;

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

/** Particle Swarm: particles with a position, velocity and acceleration, updated tick by tick. */
public class Day20 implements Day {

    private static final int TICKS = 1000;

    public static void main(String[] args) {
        Runner.run(Day20.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        long[][] particles = parse(input);
        for (int t = 0; t < TICKS; t++) Arrays.stream(particles).forEach(Day20::tick);
        return closest(particles);
    }

    @Override
    public Object part2(List<String> input) {
        long[][] start = parse(input);
        long[][] particles = parse(input);
        boolean[] alive = new boolean[particles.length];
        Arrays.fill(alive, true);
        int[] died = new int[particles.length];
        int[] survivors = new int[TICKS + 1];
        survivors[0] = particles.length;
        for (int t = 1; t <= TICKS; t++) {
            Map<List<Long>, List<Integer>> at = new HashMap<>();
            for (int i = 0; i < particles.length; i++) {
                if (!alive[i]) continue;
                tick(particles[i]);
                at.computeIfAbsent(List.of(particles[i][0], particles[i][1], particles[i][2]), k -> new ArrayList<>()).add(i);
            }
            for (List<Integer> group : at.values()) {
                if (group.size() < 2) continue;
                for (int i : group) {
                    alive[i] = false;
                    died[i] = t;
                }
            }
            survivors[t] = survivors[t - 1] - (int) at.values().stream().filter(g -> g.size() > 1).mapToLong(List::size).sum();
        }
        draw(start, died, survivors, (Integer) part1(input));
        return survivors[TICKS];
    }

    static long[][] parse(List<String> input) {
        return input.stream().filter(l -> !l.isBlank())
                .map(l -> Arrays.stream(l.replaceAll("[^-0-9]+", " ").trim().split(" ")).mapToLong(Long::parseLong).toArray())
                .toArray(long[][]::new);
    }

    static void tick(long[] p) {
        for (int i = 0; i < 3; i++) {
            p[3 + i] += p[6 + i];
            p[i] += p[3 + i];
        }
    }

    static long distance(long[] p) {
        return Math.abs(p[0]) + Math.abs(p[1]) + Math.abs(p[2]);
    }

    static int closest(long[][] particles) {
        int best = 0;
        for (int i = 1; i < particles.length; i++) if (distance(particles[i]) < distance(particles[best])) best = i;
        return best;
    }

    /** The swarm seen from above during the collisions, and the number of particles left per tick. */
    private static void draw(long[][] start, int[] died, int[] survivors, int closest) {
        if (!Runner.drawingEnabled()) return;
        int last = 0;
        for (int d : died) last = Math.max(last, d);
        int ticks = last + 5, size = 860, chartW = 560, pad = 50;
        long[][] p = Arrays.stream(start).map(long[]::clone).toArray(long[][]::new);
        List<double[][]> paths = new ArrayList<>();
        for (long[] q : p) paths.add(new double[ticks + 1][]);
        double extent = 1;
        for (int t = 0; t <= ticks; t++) {
            for (int i = 0; i < p.length; i++) {
                if (died[i] != 0 && t > died[i]) continue;
                paths.get(i)[t] = new double[]{p[i][0], p[i][1]};
                if (died[i] != 0 && t == died[i]) extent = Math.max(extent, Math.max(Math.abs(p[i][0]), Math.abs(p[i][1])));
                tick(p[i]);
            }
        }
        BufferedImage image = Picture.canvas(size + chartW + pad, size);
        Graphics2D g = Picture.graphics(image);
        double c = size / 2.0, scale = (size / 2.0 - 30) / extent;
        g.setClip(0, 0, size, size);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < p.length; i++) {
                boolean collides = died[i] != 0;
                if ((pass == 1) != collides) continue;
                double[][] path = paths.get(i);
                Color colour = collides ? new Color(255, 90, 60, 55) : new Color(110, 110, 170, 60);
                for (int t = 1; t <= ticks && path[t] != null; t++)
                    Picture.line(g, c + path[t - 1][0] * scale, c + path[t - 1][1] * scale, c + path[t][0] * scale, c + path[t][1] * scale, colour, 1f);
            }
        }
        Map<List<Double>, Integer> bursts = new HashMap<>();
        for (int i = 0; i < p.length; i++) {
            if (died[i] == 0) continue;
            double[] end = paths.get(i)[died[i]];
            bursts.merge(List.of((double) died[i], end[0], end[1]), 1, Integer::sum);
        }
        for (Map.Entry<List<Double>, Integer> burst : bursts.entrySet()) {
            List<Double> key = burst.getKey();
            Picture.dot(g, c + key.get(1) * scale, c + key.get(2) * scale, 2 + 1.3 * burst.getValue(), Picture.heat(key.get(0) / last));
        }
        double[][] gold = paths.get(closest);
        for (int t = 1; t <= ticks && gold[t] != null; t++)
            Picture.line(g, c + gold[t - 1][0] * scale, c + gold[t - 1][1] * scale, c + gold[t][0] * scale, c + gold[t][1] * scale, Picture.GOLD, 2.5f);
        Picture.dot(g, c, c, 3, Picture.GREEN);
        g.setClip(null);
        Picture.text(g, "the collision zone, ticks 0-" + ticks + ", seen from above (x, y), |x|,|y| <= " + Math.round(extent * 1.07), 14, 26, 15, Picture.TEXT);
        // survivors per tick
        int x0 = size + 20, y0 = 110, h = size - 220, w = chartW - 30;
        Picture.text(g, "particles left after each tick", x0, y0 - 30, 15, Picture.TEXT);
        int n = start.length;
        for (int t = 1; t <= ticks; t++) {
            double xa = x0 + w * (t - 1.0) / ticks, xb = x0 + w * (double) t / ticks;
            Picture.line(g, xa, y0 + h - h * survivors[t - 1] / (double) n, xb, y0 + h - h * survivors[t - 1] / (double) n, Picture.GOLD, 2f);
            Picture.line(g, xb, y0 + h - h * survivors[t - 1] / (double) n, xb, y0 + h - h * survivors[t] / (double) n, Picture.GOLD, 2f);
        }
        for (int k = 0; k <= 4; k++) {
            int v = n * k / 4;
            Picture.text(g, String.valueOf(v), x0 - 6 - 9 * String.valueOf(v).length(), y0 + h - h * k / 4.0 + 4, 11, Picture.TEXT);
            Picture.line(g, x0, y0 + h - h * k / 4.0, x0 + w, y0 + h - h * k / 4.0, new Color(60, 60, 90), 1f);
        }
        for (int t = 0; t <= ticks; t += 10) Picture.centeredText(g, String.valueOf(t), x0 + w * (double) t / ticks, y0 + h + 16, 11, Picture.TEXT);
        Picture.centeredText(g, "tick", x0 + w / 2.0, y0 + h + 36, 12, Picture.TEXT);
        Picture.text(g, survivors[ticks] + " left after tick " + last + " (no collisions after it)", x0 + 10, y0 + h - h * survivors[ticks] / (double) n - 12, 14, Picture.GOLD);
        g.dispose();
        Picture.save(20, "Particle Swarm",
                "1000 particles each move with their own constant acceleration: which particle stays closest to the origin in the long run (part 1), and how many particles are left when every pair that ever lands on exactly the same spot at the same tick is removed (part 2)?",
                "Left: paths of all particles (faint red: destroyed), collisions as dots sized by the particles they destroy (2-10) and coloured by tick, early (blue) to late (red), particle " + closest + " (closest in the long run, but destroyed at tick " + died[closest] + ") in gold. Right: particles left per tick.",
                image, closest, survivors[ticks]);
    }
}
