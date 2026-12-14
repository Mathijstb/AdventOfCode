package day22;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reactor Reboot: count the cubes left on after switching cuboids on and off, by adding and subtracting overlaps. */
public class Day22 implements Day {

    public static void main(String[] args) {
        Runner.run(Day22.class, args);
    }

    record Cuboid(long x1, long x2, long y1, long y2, long z1, long z2) {
        long volume() {
            return (x2 - x1 + 1) * (y2 - y1 + 1) * (z2 - z1 + 1);
        }

        Cuboid intersect(Cuboid o) {
            Cuboid c = new Cuboid(Math.max(x1, o.x1), Math.min(x2, o.x2), Math.max(y1, o.y1), Math.min(y2, o.y2),
                    Math.max(z1, o.z1), Math.min(z2, o.z2));
            return c.x1 <= c.x2 && c.y1 <= c.y2 && c.z1 <= c.z2 ? c : null;
        }
    }

    record Step(boolean on, Cuboid cuboid) {
    }

    /** A cuboid counted with a sign: +1 adds its cubes, -1 takes away a doubly counted overlap. */
    record Signed(Cuboid cuboid, int sign) {
    }

    private static final Pattern STEP = Pattern.compile("(on|off) x=(-?\\d+)\\.\\.(-?\\d+),y=(-?\\d+)\\.\\.(-?\\d+),z=(-?\\d+)\\.\\.(-?\\d+)");

    static List<Step> parse(List<String> input) {
        List<Step> steps = new ArrayList<>();
        for (String line : input) {
            Matcher m = STEP.matcher(line);
            if (!m.matches()) continue;
            long[] v = new long[6];
            for (int i = 0; i < 6; i++) v[i] = Long.parseLong(m.group(i + 2));
            steps.add(new Step(m.group(1).equals("on"), new Cuboid(v[0], v[1], v[2], v[3], v[4], v[5])));
        }
        return steps;
    }

    /** Every step cancels its overlap with what is counted so far; an "on" step then adds itself. */
    static List<Signed> reboot(List<Step> steps, Cuboid region) {
        List<Signed> counted = new ArrayList<>();
        for (Step step : steps) {
            Cuboid cuboid = region == null ? step.cuboid : step.cuboid.intersect(region);
            if (cuboid == null) continue;
            List<Signed> added = new ArrayList<>();
            for (Signed s : counted) {
                Cuboid overlap = s.cuboid.intersect(cuboid);
                if (overlap != null) added.add(new Signed(overlap, -s.sign));
            }
            if (step.on) added.add(new Signed(cuboid, 1));
            counted.addAll(added);
        }
        return counted;
    }

    static long count(List<Signed> counted) {
        return counted.stream().mapToLong(s -> s.sign * s.cuboid.volume()).sum();
    }

    private List<Step> steps;

    @Override
    public Object part1(List<String> input) {
        steps = parse(input);
        return count(reboot(steps, new Cuboid(-50, 50, -50, 50, -50, 50)));
    }

    @Override
    public Object part2(List<String> input) {
        long on = count(reboot(steps, null));
        if (Runner.drawingEnabled()) draw(count(reboot(steps, new Cuboid(-50, 50, -50, 50, -50, 50))), on);
        return on;
    }

    /** The plane z = 0 through the initialization region and through the whole reactor, coloured by the step that switched each cube on. */
    private void draw(long init, long all) {
        int panel = 600, gap = 20;
        long min = Long.MAX_VALUE, max = Long.MIN_VALUE;
        for (Step s : steps) {
            min = Math.min(min, Math.min(s.cuboid.x1, s.cuboid.y1));
            max = Math.max(max, Math.max(s.cuboid.x2, s.cuboid.y2));
        }
        BufferedImage image = Picture.canvas(2 * panel + 3 * gap, panel + 2 * gap + 20);
        Graphics2D g = Picture.graphics(image);
        Cuboid region = new Cuboid(-50, 50, -50, 50, -50, 50);
        int initSteps = (int) steps.stream().filter(st -> st.cuboid.intersect(region) != null).count();
        slice(image, gap, gap + 20, panel, -50, 50, initSteps);
        slice(image, 2 * gap + panel, gap + 20, panel, min, max, steps.size());
        double scale = (double) panel / (max - min + 1);
        int ix = (int) (2 * gap + panel + (-50 - min) * scale), size = (int) Math.max(2, 101 * scale);
        g.setColor(Color.WHITE);
        g.drawRect(ix, (int) (gap + 20 + (-50 - min) * scale), size, size);
        Picture.text(g, "initialization region x,y = -50..50", gap, gap + 12, 13, Picture.TEXT);
        Picture.text(g, "whole reactor x,y = " + min + ".." + max + " (white square = the region on the left)", 2 * gap + panel, gap + 12, 13, Picture.TEXT);
        g.dispose();
        Picture.save(22, "Reactor Reboot",
                steps.size() + " reboot steps each switch a cuboid of cubes on or off: how many cubes are on in the region -50..50 (part 1), and in the whole reactor (part 2)?",
                "Slices through the plane z = 0, about " + panel / 101 + " pixels per cube on the left and about " + String.format(java.util.Locale.ROOT, "%,d", (long) (1 / scale)) + " cubes across each pixel on the right; "
                        + "cubes that are on are coloured by the step that last switched them on (early steps cold, late steps warm; on the left over the " + initSteps + " steps that reach the region), cubes that are off stay dark.",
                image, init, all);
    }

    private void slice(BufferedImage image, int left, int top, int size, long from, long to, int colourSteps) {
        double cubes = (double) (to - from + 1) / size;
        for (int py = 0; py < size; py++)
            for (int px = 0; px < size; px++) {
                long x = from + (long) (px * cubes), y = from + (long) (py * cubes);
                int last = -1;
                for (int i = steps.size() - 1; i >= 0 && last < 0; i--) {
                    Cuboid c = steps.get(i).cuboid;
                    if (x >= c.x1 && x <= c.x2 && y >= c.y1 && y <= c.y2 && 0 >= c.z1 && 0 <= c.z2) last = i;
                }
                if (last >= 0 && steps.get(last).on)
                    image.setRGB(left + px, top + py, Picture.heat((double) last / colourSteps).getRGB());
            }
    }
}
