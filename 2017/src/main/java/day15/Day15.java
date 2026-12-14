package day15;

import aoc.Day;
import aoc.Parse;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.List;

/** Dueling Generators: count the pairs of generated values whose lowest 16 bits match. */
public class Day15 implements Day {

    private static final long MOD = 2147483647L, FACTOR_A = 16807, FACTOR_B = 48271;

    public static void main(String[] args) {
        Runner.run(Day15.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        return judge(start(input, 0), start(input, 1), 40_000_000, 1, 1, null);
    }

    @Override
    public Object part2(List<String> input) {
        int[] cumulative = new int[5_000_000 / BUCKET + 1];
        int answer = judge(start(input, 0), start(input, 1), 5_000_000, 4, 8, cumulative);
        draw(start(input, 0), start(input, 1), (Integer) part1(input), answer, cumulative);
        return answer;
    }

    private static final int BUCKET = 5000;

    private static long start(List<String> input, int line) {
        return Parse.longs(input.get(line)).get(0);
    }

    /** Counts matching low 16 bits over the pairs, where each generator only hands over multiples of its divisor. */
    static int judge(long a, long b, int pairs, int multipleA, int multipleB, int[] cumulative) {
        int matches = 0;
        for (int i = 0; i < pairs; i++) {
            do a = a * FACTOR_A % MOD; while (a % multipleA != 0);
            do b = b * FACTOR_B % MOD; while (b % multipleB != 0);
            if ((a & 0xFFFF) == (b & 0xFFFF)) matches++;
            if (cumulative != null && (i + 1) % BUCKET == 0) cumulative[(i + 1) / BUCKET] = matches;
        }
        return matches;
    }

    /** The low 16 bits of the first pairs of part 2, and the matches piling up over all 5 million pairs. */
    private static void draw(long a, long b, int part1, int part2, int[] cumulative) {
        if (!Runner.drawingEnabled()) return;
        int rows = 12, bit = 22, pad = 20, w = 1400, rowH = 2 * bit + 14, chartTop = pad + 40 + rows * rowH + 50, chartH = 360;
        BufferedImage image = Picture.canvas(w + 2 * pad, chartTop + chartH + 2 * pad);
        Graphics2D g = Picture.graphics(image);
        List<long[]> first = new java.util.ArrayList<>(), matching = new java.util.ArrayList<>();
        for (long i = 1; matching.size() < rows; i++) {
            do a = a * FACTOR_A % MOD; while (a % 4 != 0);
            do b = b * FACTOR_B % MOD; while (b % 8 != 0);
            if (first.size() < rows) first.add(new long[]{i, a, b});
            if ((a & 0xFFFF) == (b & 0xFFFF)) matching.add(new long[]{i, a, b});
        }
        int column = w / 2;
        Picture.text(g, "part 2, the first " + rows + " pairs: lowest 16 bits of A (top) and B (bottom)", pad, pad + 10, 15, Picture.TEXT);
        Picture.text(g, "the first " + rows + " pairs that match", pad + column, pad + 10, 15, Picture.GOLD);
        for (int c = 0; c < 2; c++) {
            List<long[]> list = c == 0 ? first : matching;
            for (int i = 0; i < rows; i++) {
                long[] pair = list.get(i);
                int x0 = pad + c * column, yy = pad + 36 + i * rowH;
                for (int k = 0; k < 16; k++) {
                    long abit = pair[1] >> (15 - k) & 1, bbit = pair[2] >> (15 - k) & 1;
                    Color same = abit == bbit ? Picture.GREEN : new Color(255, 80, 80);
                    g.setColor(abit == 1 ? same : same.darker().darker().darker());
                    g.fillRect(x0 + 230 + k * bit, yy, bit - 2, bit - 2);
                    g.setColor(bbit == 1 ? same : same.darker().darker().darker());
                    g.fillRect(x0 + 230 + k * bit, yy + bit, bit - 2, bit - 2);
                }
                Picture.text(g, "#" + pair[0], x0, yy + bit + 2, 13, c == 0 ? Picture.TEXT : Picture.GOLD);
                Picture.text(g, "A " + pair[1], x0 + 80, yy + 15, 13, Picture.TEXT);
                Picture.text(g, "B " + pair[2], x0 + 80, yy + bit + 15, 13, Picture.TEXT);
            }
        }
        Picture.text(g, "part 2: matching pairs found so far over the 5 million pairs", pad, chartTop - 14, 15, Picture.TEXT);
        double sx = (double) w / (cumulative.length - 1), sy = (double) chartH / part2;
        Path2D found = new Path2D.Double();
        found.moveTo(pad, chartTop + chartH);
        for (int i = 1; i < cumulative.length; i++) found.lineTo(pad + i * sx, chartTop + chartH - cumulative[i] * sy);
        Picture.line(g, pad, chartTop + chartH, pad + w, chartTop + chartH, new Color(70, 70, 100), 1f);
        g.setStroke(new BasicStroke(3f));
        g.setColor(Picture.GOLD);
        g.draw(found);
        g.dispose();
        Picture.save(15, "Dueling Generators",
                "Two generators multiply their value by 16807 and 48271 modulo 2147483647: how many of the first 40 million pairs agree in their lowest 16 bits (part 1), and how many of the first 5 million pairs when A only hands over multiples of 4 and B multiples of 8 (part 2)?",
                "Top: bits in green agree, red differ (bright = 1); the last 2 bits of A and 3 of B are always 0 in part 2. Bottom: matching pairs found against pairs judged.",
                image, part1, part2);
    }
}
