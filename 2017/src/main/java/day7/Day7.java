package day7;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Recursive Circus: find the bottom of a tower of programs, and fix the one wrong weight that unbalances it. */
public class Day7 implements Day {

    private final Map<String, Integer> weight = new HashMap<>();
    private final Map<String, List<String>> children = new HashMap<>();
    private final Map<String, Integer> total = new HashMap<>();
    private String root;
    private String wrong;

    public static void main(String[] args) {
        Runner.run(Day7.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        Set<String> carried = new HashSet<>();
        for (String line : input) {
            if (line.isBlank()) continue;
            String[] parts = line.split(" -> ");
            String[] head = parts[0].split(" ");
            String name = head[0];
            weight.put(name, Integer.parseInt(head[1].replaceAll("[()]", "")));
            List<String> kids = parts.length > 1 ? List.of(parts[1].split(", ")) : List.of();
            children.put(name, kids);
            carried.addAll(kids);
        }
        root = weight.keySet().stream().filter(n -> !carried.contains(n)).findFirst().orElseThrow();
        return root;
    }

    @Override
    public Object part2(List<String> input) {
        totalWeight(root);
        int answer = fix(root, 0);
        draw((String) root, answer);
        return answer;
    }

    private int totalWeight(String name) {
        int sum = weight.get(name);
        for (String child : children.get(name)) sum += totalWeight(child);
        total.put(name, sum);
        return sum;
    }

    /**
     * The weight the wrong program should have. Below a balanced node the wrong program is the node itself, otherwise
     * it is in the one child whose tower weighs differently from its siblings.
     */
    private int fix(String name, int target) {
        Map<Integer, List<String>> byTotal = new HashMap<>();
        for (String child : children.get(name)) byTotal.computeIfAbsent(total.get(child), k -> new ArrayList<>()).add(child);
        if (byTotal.size() <= 1) {
            wrong = name;
            return weight.get(name) + target - total.get(name);
        }
        String odd = null;
        int common = 0;
        for (var e : byTotal.entrySet()) {
            if (e.getValue().size() == 1) odd = e.getValue().get(0);
            else common = e.getKey();
        }
        return fix(odd, common);
    }

    /** The tower as a sunburst: the bottom program in the centre, every program's slice as wide as its tower weight. */
    private void draw(String bottom, int part2) {
        if (!Runner.drawingEnabled()) return;
        int depth = depth(bottom), size = 1000;
        double ring = (size / 2.0 - 20) / (depth + 1);
        BufferedImage image = Picture.canvas(size, size);
        Graphics2D g = Picture.graphics(image);
        Set<String> path = new HashSet<>();
        pathTo(bottom, wrong, path);
        slice(g, bottom, 0, 360, 0, ring, size / 2.0, path);
        Picture.centeredText(g, bottom, size / 2.0, size / 2.0, 16, Color.BLACK);
        g.dispose();
        Picture.save(7, "Recursive Circus",
                "Programs stand on discs carried by other programs: find the program at the bottom of the tower (part 1), and the weight that the only program with a wrong weight should have so that every disc is balanced (part 2).",
                "Each ring is a level of the tower, each slice a program, as wide as the weight it carries (colour: heavier is warmer); the path in white leads from the bottom to the wrong program, "
                        + wrong + " (" + weight.get(wrong) + " instead of " + part2 + ").",
                image, bottom, part2);
    }

    private void slice(Graphics2D g, String name, double start, double extent, int level, double ring, double c, Set<String> path) {
        double inner = level * ring, outer = (level + 1) * ring;
        Area area = new Area(new Arc2D.Double(c - outer, c - outer, 2 * outer, 2 * outer, start, extent, Arc2D.PIE));
        if (inner > 0) area.subtract(new Area(new Ellipse2D.Double(c - inner, c - inner, 2 * inner, 2 * inner)));
        double heaviness = Math.log(total.get(name)) / Math.log(total.get(root));
        g.setColor(name.equals(wrong) ? Color.WHITE : Picture.heat(heaviness));
        g.fill(area);
        g.setColor(path.contains(name) ? Color.WHITE : Picture.NIGHT);
        g.setStroke(new BasicStroke(path.contains(name) ? 2.5f : 0.6f));
        g.draw(area);
        double angle = start;
        for (String child : children.get(name)) {
            double part = extent * total.get(child) / (total.get(name) - weight.get(name) + 0.0);
            slice(g, child, angle, part, level + 1, ring, c, path);
            angle += part;
        }
    }

    private int depth(String name) {
        int d = 0;
        for (String child : children.get(name)) d = Math.max(d, 1 + depth(child));
        return d;
    }

    private boolean pathTo(String from, String to, Set<String> path) {
        if (from.equals(to) || children.get(from).stream().anyMatch(c -> pathTo(c, to, path))) {
            path.add(from);
            return true;
        }
        return false;
    }
}
