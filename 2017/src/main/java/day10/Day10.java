package day10;

import aoc.Day;
import aoc.Parse;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.geom.QuadCurve2D;
import java.awt.image.BufferedImage;
import java.util.List;

/** Knot Hash: reverse sublists of a circular list of 0..255, once (part 1) and as a full 64-round hash (part 2). */
public class Day10 implements Day {

    public static void main(String[] args) {
        Runner.run(Day10.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        int[] list = KnotHash.knot(256, Parse.intArray(input.get(0)), 1);
        return list[0] * list[1];
    }

    @Override
    public Object part2(List<String> input) {
        String text = input.get(0).trim();
        String answer = KnotHash.hex(text);
        draw(text, (Integer) part1(input), answer);
        return answer;
    }

    /** Where every number ends after 64 rounds of knotting, and the 128 bits of the resulting hash. */
    private static void draw(String text, int part1, String part2) {
        if (!Runner.drawingEnabled()) return;
        int[] lengths = new int[text.length() + 5];
        for (int i = 0; i < text.length(); i++) lengths[i] = text.charAt(i);
        System.arraycopy(new int[]{17, 31, 73, 47, 23}, 0, lengths, text.length(), 5);
        int[] sparse = KnotHash.knot(256, lengths, 64);
        int size = 820, side = 560, pad = 30;
        BufferedImage image = Picture.canvas(size + side + pad, size);
        Graphics2D g = Picture.graphics(image);
        double c = size / 2.0, r = size * 0.43;
        for (int position = 0; position < 256; position++) {
            int value = sparse[position];
            double a1 = 2 * Math.PI * value / 256 - Math.PI / 2, a2 = 2 * Math.PI * position / 256 - Math.PI / 2;
            g.setColor(Picture.alpha(Picture.heat(value / 255.0), 150));
            g.setStroke(new BasicStroke(1.3f));
            g.draw(new QuadCurve2D.Double(c + r * Math.cos(a1), c + r * Math.sin(a1), c, c, c + r * Math.cos(a2), c + r * Math.sin(a2)));
        }
        for (int i = 0; i < 256; i++) {
            double a = 2 * Math.PI * i / 256 - Math.PI / 2;
            Picture.dot(g, c + r * Math.cos(a), c + r * Math.sin(a), 3, Picture.heat(sparse[i] / 255.0));
            if (i % 32 == 0) Picture.centeredText(g, String.valueOf(i), c + (r + 22) * Math.cos(a), c + (r + 22) * Math.sin(a), 13, Picture.TEXT);
        }
        int cell = 30, gx = size + pad / 2, gy = (size - 8 * cell) / 2 + 20;
        Picture.text(g, "the hash: 16 bytes, 128 bits", gx, gy - 50, 18, Picture.TEXT);
        for (int b = 0; b < 16; b++) {
            int value = Integer.parseInt(part2.substring(2 * b, 2 * b + 2), 16);
            int col = b % 2, rowIndex = b / 2;
            for (int bit = 0; bit < 8; bit++) {
                boolean on = (value >> (7 - bit) & 1) == 1;
                int x = gx + (col * 8 + bit) * cell, y = gy + rowIndex * cell;
                g.setColor(on ? Picture.GREEN : new Color(35, 35, 60));
                g.fillRect(x + 2, y + 2, cell - 4, cell - 4);
            }
        }
        Picture.text(g, part2.substring(0, 16), gx, gy + 8 * cell + 36, 20, Picture.GOLD);
        Picture.text(g, part2.substring(16), gx, gy + 8 * cell + 62, 20, Picture.GOLD);
        g.dispose();
        Picture.save(10, "Knot Hash",
                "Tie knots in a circular list 0..255 by reversing sublists of the given lengths while moving ahead with a growing skip: multiply the first two numbers after one round (part 1), and compute the 64-round hash of the input text as hex (part 2).",
                "Left: each curve joins the starting place of a number with where it ends after the 64 rounds (colour = number); right: the dense hash as bits.",
                image, part1, part2);
    }
}
