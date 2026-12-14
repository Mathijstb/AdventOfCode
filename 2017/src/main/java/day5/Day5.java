package day5;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

/** A Maze of Twisty Trampolines: follow jump offsets that change after every jump until outside the list. */
public class Day5 implements Day {

    public static void main(String[] args) {
        Runner.run(Day5.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        return run(offsets(input), false, null);
    }

    @Override
    public Object part2(List<String> input) {
        int[] offsets = offsets(input);
        long[] visits = new long[offsets.length];
        long answer = run(offsets, true, visits);
        draw(offsets(input), offsets, visits, (Long) part1(input), answer);
        return answer;
    }

    private static int[] offsets(List<String> input) {
        return input.stream().filter(s -> !s.isBlank()).mapToInt(s -> Integer.parseInt(s.trim())).toArray();
    }

    /** Jumps until outside the list; changes the offsets in place and counts the visits per offset if given. */
    static long run(int[] offsets, boolean strange, long[] visits) {
        long steps = 0;
        int i = 0;
        while (i >= 0 && i < offsets.length) {
            if (visits != null) visits[i]++;
            int jump = offsets[i];
            offsets[i] += strange && jump >= 3 ? -1 : 1;
            i += jump;
            steps++;
        }
        return steps;
    }

    /** Visits per instruction in part 2 as bars, and every offset before (silver) and after (gold) the jumping. */
    private static void draw(int[] before, int[] after, long[] visits, long part1, long part2) {
        if (!Runner.drawingEnabled()) return;
        int n = before.length, w = 1400, top = 320, bottom = 360, pad = 20;
        BufferedImage image = Picture.canvas(w, top + bottom + 3 * pad);
        Graphics2D g = Picture.graphics(image);
        double dx = (double) (w - 2 * pad) / n;
        double maxLog = Math.log(1 + java.util.Arrays.stream(visits).max().orElse(1));
        for (int i = 0; i < n; i++) {
            double f = Math.log(1 + visits[i]) / maxLog;
            g.setColor(Picture.heat(f));
            int h = (int) Math.round(f * top);
            g.fillRect((int) (pad + i * dx), pad + top - h, Math.max(1, (int) Math.ceil(dx)), h);
        }
        Picture.text(g, "jumps from each instruction (log scale)", pad + 6, pad + 18, 15, Picture.TEXT);
        int min = Math.min(java.util.Arrays.stream(before).min().orElse(0), java.util.Arrays.stream(after).min().orElse(0));
        int max = Math.max(java.util.Arrays.stream(before).max().orElse(0), java.util.Arrays.stream(after).max().orElse(0));
        double y0 = 2 * pad + top, scale = (double) bottom / (max - min);
        Picture.line(g, pad, y0 + max * scale, w - pad, y0 + max * scale, new Color(70, 70, 100), 1f);
        for (int i = 0; i < n; i++) {
            double x = pad + (i + 0.5) * dx;
            Picture.dot(g, x, y0 + (max - before[i]) * scale, 1.6, Picture.SILVER);
            Picture.dot(g, x, y0 + (max - after[i]) * scale, 1.6, Picture.GOLD);
        }
        Picture.text(g, "offsets before (silver) and after (gold) part 2", pad + 6, y0 + bottom - 6, 15, Picture.TEXT);
        g.dispose();
        Picture.save(5, "A Maze of Twisty Trampolines",
                "Jump through a list of offsets, where after each jump the offset just used grows by 1 (part 1), or shrinks by 1 if it was 3 or more (part 2): how many jumps until you leave the list?",
                "Top: how often each of the " + n + " offsets was jumped from in part 2; bottom: each offset before and after part 2, where the visited ones settle at 2 or 3.",
                image, part1, part2);
    }
}
