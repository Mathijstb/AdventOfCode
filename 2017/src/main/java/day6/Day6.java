package day6;

import aoc.Day;
import aoc.Parse;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Memory Reallocation: redistribute the fullest bank until a configuration repeats. */
public class Day6 implements Day {

    private List<int[]> history;
    private int loopStart;

    public static void main(String[] args) {
        Runner.run(Day6.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        int[] banks = Parse.intArray(input.get(0));
        history = new ArrayList<>();
        Map<String, Integer> seen = new HashMap<>();
        while (!seen.containsKey(Arrays.toString(banks))) {
            seen.put(Arrays.toString(banks), history.size());
            history.add(banks.clone());
            redistribute(banks);
        }
        history.add(banks.clone());
        loopStart = seen.get(Arrays.toString(banks));
        return history.size() - 1;
    }

    @Override
    public Object part2(List<String> input) {
        int answer = history.size() - 1 - loopStart;
        draw(history, loopStart, history.size() - 1, answer);
        return answer;
    }

    /** Empties the fullest bank (the first one on a tie) and deals its blocks out one by one to the next banks. */
    static void redistribute(int[] banks) {
        int max = 0;
        for (int i = 1; i < banks.length; i++) if (banks[i] > banks[max]) max = i;
        int blocks = banks[max];
        banks[max] = 0;
        for (int i = 1; i <= blocks; i++) banks[(max + i) % banks.length]++;
    }

    /** A strip of all configurations with the loop marked in gold, and the first cycles enlarged with their numbers. */
    private static void draw(List<int[]> history, int loopStart, int part1, int part2) {
        if (!Runner.drawingEnabled()) return;
        int banks = history.get(0).length, strip = 7, w = 1440, pad = 20, zoom = 48, cw = w / zoom, ch = 24;
        int max = history.stream().flatMapToInt(Arrays::stream).max().orElse(1);
        int top = pad + 22, zoomTop = top + banks * strip + 60;
        BufferedImage image = Picture.canvas(w + 2 * pad, zoomTop + 22 + banks * ch + pad);
        Graphics2D g = Picture.graphics(image);
        Picture.text(g, "all " + history.size() + " configurations; gold: cycle " + loopStart + " and cycle " + part1 + " are equal", pad, pad + 12, 15, Picture.GOLD);
        double dx = (double) w / history.size();
        for (int c = 0; c < history.size(); c++) {
            int[] state = history.get(c);
            for (int b = 0; b < banks; b++) {
                g.setColor(Picture.heat((double) state[b] / max));
                g.fillRect(pad + (int) (c * dx), top + b * strip, Math.max(1, (int) Math.ceil(dx)), strip);
            }
        }
        for (int c : new int[]{loopStart, part1}) {
            double x = pad + (c + 0.5) * dx;
            Picture.line(g, x, top - 4, x, top + banks * strip + 4, Picture.GOLD, 3f);
        }
        Picture.line(g, pad + loopStart * dx, top + banks * strip + 12, pad + part1 * dx, top + banks * strip + 12, Picture.GOLD, 2f);
        Picture.text(g, "the first " + zoom + " cycles: blocks per bank, the fullest bank (outlined) is emptied and dealt out in the next cycle", pad, zoomTop + 8, 15, Picture.TEXT);
        for (int c = 0; c < zoom && c < history.size(); c++) {
            int[] state = history.get(c);
            int fullest = 0;
            for (int b = 1; b < banks; b++) if (state[b] > state[fullest]) fullest = b;
            for (int b = 0; b < banks; b++) {
                int x = pad + c * cw, y = zoomTop + 20 + b * ch;
                g.setColor(Picture.heat((double) state[b] / max).darker());
                g.fillRect(x + 1, y + 1, cw - 2, ch - 2);
                Picture.centeredText(g, String.valueOf(state[b]), x + cw / 2.0, y + ch / 2.0, 12, Color.WHITE);
                if (b == fullest) {
                    g.setColor(Color.WHITE);
                    g.setStroke(new BasicStroke(2));
                    g.drawRect(x + 1, y + 1, cw - 3, ch - 3);
                }
            }
        }
        g.dispose();
        Picture.save(6, "Memory Reallocation",
                "Repeatedly empty the fullest of " + banks + " memory banks and deal its blocks one by one over the following banks: after how many cycles does a configuration repeat (part 1), and how long is the loop (part 2)?",
                "Columns are configurations over time, rows are the banks, colour is the number of blocks (blue few, red many).",
                image, part1, part2);
    }
}
