package day8;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** I Heard You Like Registers: run conditional increments and decrements on named registers. */
public class Day8 implements Day {

    private final List<Map<String, Integer>> snapshots = new ArrayList<>();
    private int highest = Integer.MIN_VALUE;

    public static void main(String[] args) {
        Runner.run(Day8.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        Map<String, Integer> registers = new HashMap<>();
        for (String line : input) {
            String[] p = line.trim().split("\\s+");
            if (p.length < 7) continue;
            int value = registers.getOrDefault(p[4], 0), limit = Integer.parseInt(p[6]);
            if (holds(value, p[5], limit)) {
                int amount = Integer.parseInt(p[2]) * (p[1].equals("inc") ? 1 : -1);
                registers.merge(p[0], amount, Integer::sum);
                highest = Math.max(highest, registers.get(p[0]));
            }
            snapshots.add(new HashMap<>(registers));
        }
        return registers.values().stream().mapToInt(Integer::intValue).max().orElse(0);
    }

    @Override
    public Object part2(List<String> input) {
        Map<String, List<Integer>> trace = new LinkedHashMap<>();
        snapshots.getLast().keySet().stream().sorted().forEach(r -> trace.put(r, new ArrayList<>()));
        for (Map<String, Integer> snapshot : snapshots) trace.forEach((r, values) -> values.add(snapshot.getOrDefault(r, 0)));
        draw(trace, highest);
        return highest;
    }

    static boolean holds(int value, String op, int limit) {
        return switch (op) {
            case "<" -> value < limit;
            case "<=" -> value <= limit;
            case ">" -> value > limit;
            case ">=" -> value >= limit;
            case "==" -> value == limit;
            case "!=" -> value != limit;
            default -> throw new IllegalArgumentException(op);
        };
    }

    /** The value of every register after each instruction; the register ending highest and the all-time high in gold. */
    private void draw(Map<String, List<Integer>> trace, int part2) {
        if (!Runner.drawingEnabled() || trace.isEmpty()) return;
        int steps = trace.values().stream().mapToInt(List::size).max().orElse(1);
        int min = trace.values().stream().flatMap(List::stream).mapToInt(Integer::intValue).min().orElse(0);
        int max = trace.values().stream().flatMap(List::stream).mapToInt(Integer::intValue).max().orElse(1);
        String winner = null;
        int part1 = Integer.MIN_VALUE;
        for (var e : trace.entrySet()) {
            int last = e.getValue().getLast();
            if (last > part1) {
                part1 = last;
                winner = e.getKey();
            }
        }
        int w = 1400, h = 700, pad = 50;
        BufferedImage image = Picture.canvas(w + 2 * pad, h + 2 * pad);
        Graphics2D g = Picture.graphics(image);
        double sx = (double) w / (steps - 1), sy = (double) h / (max - min);
        double zero = pad + max * sy;
        Picture.line(g, pad, zero, pad + w, zero, new Color(80, 80, 110), 1f);
        Picture.text(g, "0", 10, zero + 5, 14, Picture.TEXT);
        int index = 0;
        for (var e : trace.entrySet()) {
            boolean best = e.getKey().equals(winner);
            Path2D path = new Path2D.Double();
            List<Integer> values = e.getValue();
            for (int i = 0; i < values.size(); i++) {
                double x = pad + i * sx, y = pad + (max - values.get(i)) * sy;
                if (i == 0) path.moveTo(x, y);
                else path.lineTo(x, y);
            }
            g.setColor(best ? Picture.GOLD : Picture.alpha(Color.getHSBColor(index++ * 0.618f % 1, 0.5f, 0.8f), 120));
            g.setStroke(new BasicStroke(best ? 3f : 1.2f));
            g.draw(path);
        }
        for (var e : trace.entrySet()) {
            List<Integer> values = e.getValue();
            int i = values.indexOf(part2);
            if (i < 0) continue;
            double x = pad + i * sx, y = pad + (max - part2) * sy;
            Picture.dot(g, x, y, 7, Picture.GOLD);
            Picture.text(g, "all-time high " + part2 + " (" + e.getKey() + ")", x + 12, y + 6, 16, Picture.GOLD);
            break;
        }
        Picture.text(g, winner + " = " + part1, pad + w - 140, pad + (max - part1) * sy - 10, 16, Picture.GOLD);
        g.dispose();
        Picture.save(8, "I Heard You Like Registers",
                "Run a program of conditional instructions like \"b inc 5 if a > 1\" on registers that start at 0: what is the largest register value at the end (part 1), and the largest value held at any time (part 2)?",
                "Every line is one of " + trace.size() + " registers over the " + steps + " instructions; gold is the register that ends highest, and the dot the highest value ever held.",
                image, part1, part2);
    }
}
