package day16;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Permutation Promenade: sixteen dancing programs; their order after one dance and after a billion. */
public class Day16 implements Day {

    private static final int DANCES = 1_000_000_000;
    private final int programs;

    public Day16() {
        this(16);
    }

    Day16(int programs) {
        this.programs = programs;
    }

    public static void main(String[] args) {
        Runner.run(Day16.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        return dance(start(), input.get(0).trim().split(","));
    }

    @Override
    public Object part2(List<String> input) {
        String[] moves = input.get(0).trim().split(",");
        List<String> seen = new ArrayList<>();
        Map<String, Integer> index = new HashMap<>();
        String order = start();
        while (!index.containsKey(order)) {
            index.put(order, seen.size());
            seen.add(order);
            order = dance(order, moves);
        }
        int loopStart = index.get(order), loop = seen.size() - loopStart;
        String answer = seen.get(loopStart + (DANCES - loopStart) % loop);
        draw(seen, (String) part1(input), answer, loop);
        return answer;
    }

    private String start() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < programs; i++) sb.append((char) ('a' + i));
        return sb.toString();
    }

    public static String dance(String order, String[] moves) {
        char[] p = order.toCharArray();
        int n = p.length;
        for (String move : moves) {
            switch (move.charAt(0)) {
                case 's' -> {
                    int k = Integer.parseInt(move.substring(1));
                    char[] q = new char[n];
                    for (int i = 0; i < n; i++) q[(i + k) % n] = p[i];
                    p = q;
                }
                case 'x' -> {
                    String[] ab = move.substring(1).split("/");
                    swap(p, Integer.parseInt(ab[0]), Integer.parseInt(ab[1]));
                }
                default -> swap(p, new String(p).indexOf(move.charAt(1)), new String(p).indexOf(move.charAt(3)));
            }
        }
        return new String(p);
    }

    private static void swap(char[] p, int a, int b) {
        char t = p[a];
        p[a] = p[b];
        p[b] = t;
    }

    /** The order after every dance until it repeats, as a braid of the sixteen programs. */
    private static void draw(List<String> orders, String part1, String part2, int loop) {
        if (!Runner.drawingEnabled()) return;
        int n = orders.get(0).length(), rows = orders.size() + 1, col = 52, row = 26, pad = 30, left = 70;
        BufferedImage image = Picture.canvas(left + n * col + 2 * pad, rows * row + 2 * pad);
        Graphics2D g = Picture.graphics(image);
        List<String> all = new ArrayList<>(orders);
        all.add(orders.get(0));
        for (int r = 0; r + 1 < all.size(); r++) {
            String a = all.get(r), b = all.get(r + 1);
            for (int i = 0; i < n; i++) {
                char c = a.charAt(i);
                int j = b.indexOf(c);
                Picture.line(g, left + pad + i * col + col / 2.0, pad + r * row + row / 2.0,
                        left + pad + j * col + col / 2.0, pad + (r + 1) * row + row / 2.0, Picture.alpha(color(c, n), 110), 2f);
            }
        }
        for (int r = 0; r < all.size(); r++) {
            String order = all.get(r);
            boolean answer = order.equals(part2) && r < orders.size();
            boolean first = r == 1;
            Picture.text(g, r == all.size() - 1 ? "= 0" : String.valueOf(r), pad, pad + r * row + row / 2.0 + 5, 13,
                    answer ? Picture.GOLD : first ? Color.WHITE : Picture.TEXT);
            for (int i = 0; i < n; i++) {
                char c = order.charAt(i);
                double x = left + pad + i * col + col / 2.0, y = pad + r * row + row / 2.0;
                Picture.dot(g, x, y, 10, answer || first ? Color.WHITE : color(c, n));
                Picture.centeredText(g, String.valueOf(c), x, y, 13, Color.BLACK);
            }
        }
        g.dispose();
        Picture.save(16, "Permutation Promenade",
                "Sixteen programs a to p dance by spinning, swapping places and swapping partners: what is their order after one dance (part 1), and after a billion dances (part 2)?",
                "Row k is the order after k dances, and the lines follow each program from one dance to the next; after " + loop
                        + " dances the order is back at the start, so dance 1,000,000,000 equals dance " + (DANCES % loop) + " (white rows: part 1 and part 2).",
                image, part1, part2);
    }

    private static Color color(char c, int n) {
        return Color.getHSBColor((c - 'a') / (float) n, 0.6f, 0.95f);
    }
}
