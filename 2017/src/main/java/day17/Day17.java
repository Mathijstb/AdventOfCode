package day17;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/** Spinlock: insert 1, 2, 3, ... into a circular buffer, stepping forward a fixed number of places each time. */
public class Day17 implements Day {

    public static void main(String[] args) {
        Runner.run(Day17.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        List<Integer> buffer = buffer(Integer.parseInt(input.get(0).trim()), 2017);
        return buffer.get((buffer.indexOf(2017) + 1) % buffer.size());
    }

    @Override
    public Object part2(List<String> input) {
        int step = Integer.parseInt(input.get(0).trim());
        List<int[]> changes = new ArrayList<>();
        int answer = afterZero(step, 50_000_000, changes);
        draw(step, (Integer) part1(input), answer, changes);
        return answer;
    }

    static List<Integer> buffer(int step, int insertions) {
        List<Integer> buffer = new ArrayList<>(List.of(0));
        int position = 0;
        for (int value = 1; value <= insertions; value++) {
            position = (position + step) % buffer.size() + 1;
            buffer.add(position, value);
        }
        return buffer;
    }

    /** Zero always stays at index 0, so only insertions at index 1 matter; they are recorded as {value, insertion}. */
    static int afterZero(int step, int insertions, List<int[]> changes) {
        int position = 0, after = -1;
        for (int value = 1; value <= insertions; value++) {
            position = (position + step) % value + 1;
            if (position == 1) {
                after = value;
                changes.add(new int[]{value});
            }
        }
        return after;
    }

    /** The buffer after 2017 insertions around a circle, and the value right after 0 over the 50 million insertions. */
    private static void draw(int step, int part1, int part2, List<int[]> changes) {
        if (!Runner.drawingEnabled()) return;
        List<Integer> buffer = buffer(step, 2017);
        int size = 860, chartW = 620, pad = 40;
        BufferedImage image = Picture.canvas(size + chartW + pad, size);
        Graphics2D g = Picture.graphics(image);
        double c = size / 2.0, r = size * 0.40;
        int n = buffer.size(), at2017 = buffer.indexOf(2017);
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n - Math.PI / 2;
            int v = buffer.get(i);
            double len = 10 + 26.0 * v / 2017;
            Picture.line(g, c + r * Math.cos(a), c + r * Math.sin(a), c + (r + len) * Math.cos(a), c + (r + len) * Math.sin(a),
                    Picture.heat(v / 2017.0), 1.4f);
        }
        for (int k = 0; k < 2; k++) {
            int i = (at2017 + k) % n;
            double a = 2 * Math.PI * i / n - Math.PI / 2;
            Picture.dot(g, c + (r - 9) * Math.cos(a), c + (r - 9) * Math.sin(a), 3.5, k == 0 ? Color.WHITE : Picture.GOLD);
        }
        double a0 = -Math.PI / 2;
        Picture.line(g, c, c - r + 2, c, c - r - 48, Picture.SILVER, 2f);
        Picture.centeredText(g, "0", c, c - r - 58, 16, Picture.SILVER);
        Picture.centeredText(g, "2017 values around the buffer", c, c - 30, 18, Picture.TEXT);
        Picture.centeredText(g, "after 2017 comes " + part1 + " (gold dot)", c, c + 4, 18, Picture.GOLD);
        StringBuilder around = new StringBuilder("... ");
        for (int k = -2; k <= 2; k++) around.append(buffer.get((at2017 + k + n) % n)).append(k < 2 ? ", " : " ...");
        Picture.centeredText(g, around.toString(), c, c + 36, 16, Picture.TEXT);
        // the value after 0 over time, on a log scale of insertions
        int x0 = size, y0 = 120, h = size - 240, w = chartW - pad;
        Picture.text(g, "value right after 0 during 50,000,000 insertions", x0, y0 - 30, 15, Picture.TEXT);
        double logMax = Math.log10(50_000_000);
        Path2D path = new Path2D.Double();
        path.moveTo(x0, y0 + h);
        double last = 0;
        for (int[] change : changes) {
            double x = x0 + w * Math.log10(change[0]) / logMax;
            path.lineTo(x, y0 + h - h * last / logMax);
            last = Math.log10(change[0]);
            path.lineTo(x, y0 + h - h * last / logMax);
            Picture.dot(g, x, y0 + h - h * last / logMax, 2.5, Picture.GOLD);
        }
        path.lineTo(x0 + w, y0 + h - h * last / logMax);
        g.setColor(Picture.GOLD);
        g.setStroke(new BasicStroke(2f));
        g.draw(path);
        for (int e = 0; e <= 7; e++) {
            double x = x0 + w * e / logMax, y = y0 + h - h * e / logMax;
            Picture.line(g, x, y0 + h, x, y0 + h + 5, Picture.TEXT, 1f);
            Picture.centeredText(g, "1e" + e, x, y0 + h + 18, 11, Picture.TEXT);
            Picture.text(g, "1e" + e, x0 - 34, y + 4, 11, Picture.TEXT);
        }
        Picture.text(g, "last: " + part2, x0 + w - 150, y0 + h - h * last / logMax - 12, 15, Picture.GOLD);
        g.dispose();
        Picture.save(17, "Spinlock",
                "A spinlock inserts 1, 2, 3, ... into a circular buffer, each time stepping " + step + " places forward and inserting right after where it stops: which value follows 2017 after 2017 insertions (part 1), and which value follows 0 after 50 million insertions (part 2)?",
                "Left: the buffer after 2017 insertions (spike length and colour = value). Right: each time a new value lands right after 0 (both axes logarithmic).",
                image, part1, part2);
    }
}
