package day13;

import aoc.Day;
import aoc.Parse;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Packet Scanners: cross a firewall of layers whose scanners sweep up and down. */
public class Day13 implements Day {

    public static void main(String[] args) {
        Runner.run(Day13.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        int severity = 0;
        for (var e : layers(input).entrySet()) if (caught(e.getKey(), e.getValue(), 0)) severity += e.getKey() * e.getValue();
        return severity;
    }

    @Override
    public Object part2(List<String> input) {
        Map<Integer, Integer> layers = layers(input);
        int delay = 0;
        while (true) {
            int d = delay;
            if (layers.entrySet().stream().noneMatch(e -> caught(e.getKey(), e.getValue(), d))) break;
            delay++;
        }
        draw(layers, (Integer) part1(input), delay);
        return delay;
    }

    static Map<Integer, Integer> layers(List<String> input) {
        Map<Integer, Integer> layers = new LinkedHashMap<>();
        for (String line : input) {
            if (line.isBlank()) continue;
            int[] n = Parse.intArray(line);
            layers.put(n[0], n[1]);
        }
        return layers;
    }

    /** A scanner of the given range is at the top every 2 * (range - 1) picoseconds. */
    static boolean caught(int depth, int range, int delay) {
        return (depth + delay) % (2 * (range - 1)) == 0;
    }

    static int scannerAt(int range, int time) {
        int period = 2 * (range - 1), t = time % period;
        return t < range ? t : period - t;
    }

    /** The firewall when the packet passes each layer: without delay (caught in red) and with the safe delay. */
    private static void draw(Map<Integer, Integer> layers, int part1, int part2) {
        if (!Runner.drawingEnabled()) return;
        int depth = layers.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
        int range = layers.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        int cell = 15, pad = 20, panel = range * cell + 50;
        BufferedImage image = Picture.canvas(depth * cell + 2 * pad, 2 * panel + 2 * pad);
        Graphics2D g = Picture.graphics(image);
        int[] delays = {0, part2};
        String[] titles = {"leaving at once: caught in the red layers (severity " + part1 + ")",
                "waiting " + part2 + " picoseconds: every scanner is away from the top when the packet passes"};
        for (int k = 0; k < 2; k++) {
            int top = pad + k * panel + 30;
            Picture.text(g, titles[k], pad, top - 12, 15, k == 0 ? new Color(255, 110, 110) : Picture.GOLD);
            for (int d = 0; d < depth; d++) {
                int x = pad + d * cell;
                Integer r = layers.get(d);
                if (r == null) continue;
                int scanner = scannerAt(r, d + delays[k]);
                boolean hit = scanner == 0;
                for (int i = 0; i < r; i++) {
                    g.setColor(i == scanner ? (hit ? new Color(255, 60, 60) : Picture.SILVER) : new Color(40, 40, 70));
                    g.fillRect(x + 1, top + i * cell + 1, cell - 2, cell - 2);
                }
            }
            Picture.line(g, pad, top + cell / 2.0, pad + depth * cell, top + cell / 2.0, k == 0 ? Picture.alpha(Color.WHITE, 120) : Picture.GOLD, 2f);
        }
        g.dispose();
        Picture.save(13, "Packet Scanners",
                "A packet moves one layer of a firewall per picosecond along the top row while each layer's scanner sweeps up and down its range: what is the severity (depth x range, summed over the layers that catch it) when leaving at once (part 1), and what is the shortest delay that gets it through uncaught (part 2)?",
                "Columns are the layers (height = range); the light square is the scanner at the moment the packet (the line along the top) passes that layer.",
                image, part1, part2);
    }
}
