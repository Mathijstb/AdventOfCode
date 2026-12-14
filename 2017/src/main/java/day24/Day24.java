package day24;

import aoc.Day;
import aoc.Runner;

import drawing.Picture;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.QuadCurve2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** Electromagnetic Moat: chain components a/b with matching ports into a bridge starting at port 0. */
public class Day24 implements Day {

    public static void main(String[] args) {
        Runner.run(Day24.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        return search(input).strongest.strength;
    }

    @Override
    public Object part2(List<String> input) {
        Search search = search(input);
        draw(search);
        return search.longest.strength;
    }

    record Bridge(List<int[]> components, int strength) {
        int length() {
            return components.size();
        }
    }

    static final class Search {
        final int[][] components;
        final boolean[] used;
        final List<int[]> chain = new ArrayList<>();
        Bridge strongest = new Bridge(List.of(), 0), longest = new Bridge(List.of(), 0);
        long bridges;

        Search(int[][] components) {
            this.components = components;
            this.used = new boolean[components.length];
        }

        /** Try every unused component that fits the open port; each component is stored oriented as placed. */
        void extend(int port, int strength) {
            bridges++;
            if (strength > strongest.strength) strongest = new Bridge(List.copyOf(chain), strength);
            if (chain.size() > longest.length() || chain.size() == longest.length() && strength > longest.strength)
                longest = new Bridge(List.copyOf(chain), strength);
            for (int i = 0; i < components.length; i++) {
                int[] c = components[i];
                if (used[i] || c[0] != port && c[1] != port) continue;
                int other = c[0] == port ? c[1] : c[0];
                used[i] = true;
                chain.add(new int[]{port, other});
                extend(other, strength + c[0] + c[1]);
                chain.remove(chain.size() - 1);
                used[i] = false;
            }
        }
    }

    static Search search(List<String> input) {
        int[][] components = input.stream().filter(l -> !l.isBlank())
                .map(l -> new int[]{Integer.parseInt(l.split("/")[0].trim()), Integer.parseInt(l.split("/")[1].trim())})
                .toArray(int[][]::new);
        Search search = new Search(components);
        search.extend(0, 0);
        return search;
    }

    /** Port types around a circle, components as links between them; the strongest and the longest bridge drawn over them. */
    private static void draw(Search search) {
        if (!Runner.drawingEnabled()) return;
        TreeSet<Integer> ports = new TreeSet<>();
        for (int[] c : search.components) { ports.add(c[0]); ports.add(c[1]); }
        List<Integer> order = new ArrayList<>(ports);
        int panel = 700, gap = 30;
        BufferedImage image = Picture.canvas(2 * panel + gap, panel + 30);
        Graphics2D g = Picture.graphics(image);
        Bridge[] bridges = {search.strongest, search.longest};
        Color[] colours = {Picture.GOLD, Picture.GREEN};
        String[] titles = {"strongest bridge: " + search.strongest.length() + " components, strength " + search.strongest.strength,
                "longest bridge: " + search.longest.length() + " components, strength " + search.longest.strength};
        for (int k = 0; k < 2; k++) {
            double cx = k * (panel + gap) + panel / 2.0, cy = 30 + panel / 2.0, r = panel / 2.0 - 50;
            double[][] at = new double[51 + order.get(order.size() - 1)][];
            for (int i = 0; i < order.size(); i++) {
                double a = 2 * Math.PI * i / order.size() - Math.PI / 2;
                at[order.get(i)] = new double[]{cx + r * Math.cos(a), cy + r * Math.sin(a), a};
            }
            for (int[] c : search.components) link(g, at, c, cx, cy, new Color(110, 110, 170, 110), 1.2f);
            List<int[]> chain = bridges[k].components();
            for (int[] c : chain) link(g, at, c, cx, cy, colours[k], 3f);
            for (int port : order) {
                double[] p = at[port];
                boolean start = port == 0;
                Picture.dot(g, p[0], p[1], start ? 7 : 4, start ? Color.WHITE : Picture.TEXT);
                Picture.centeredText(g, String.valueOf(port), cx + (r + 22) * Math.cos(p[2]), cy + (r + 22) * Math.sin(p[2]), 12, Picture.TEXT);
            }
            int[] end = chain.get(chain.size() - 1);
            Picture.dot(g, at[end[1]][0], at[end[1]][1], 7, colours[k]);
            Picture.text(g, titles[k], k * (panel + gap) + 16, 24, 15, colours[k]);
        }
        g.dispose();
        Picture.save(24, "Electromagnetic Moat",
                "Components with two port types (like 3/7) can be chained when touching ports match, starting from a port 0, each used at most once; a bridge's strength is the sum of all its port numbers: what is the strongest bridge (part 1), and the strength of the longest bridge, strongest among equally long ones (part 2)?",
                "Each port type is a point on the circle and each of the " + search.components.length + " components a link between its two ports (loops for a/a); the bridge runs from the white 0 to the coloured end dot. " + search.bridges + " possible bridges were tried.",
                image, search.strongest.strength, search.longest.strength);
    }

    private static void link(Graphics2D g, double[][] at, int[] c, double cx, double cy, Color colour, float width) {
        double[] p = at[c[0]], q = at[c[1]];
        g.setColor(colour);
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (c[0] == c[1]) {
            double lx = p[0] - 12 * Math.cos(p[2]), ly = p[1] - 12 * Math.sin(p[2]);
            g.draw(new Ellipse2D.Double(lx - 10, ly - 10, 20, 20));
        } else {
            double mx = (p[0] + q[0]) / 2, my = (p[1] + q[1]) / 2;
            g.draw(new QuadCurve2D.Double(p[0], p[1], mx + (cx - mx) * 0.6, my + (cy - my) * 0.6, q[0], q[1]));
        }
    }
}
