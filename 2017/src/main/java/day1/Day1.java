package day1;

import aoc.Day;
import aoc.Parse;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

/** Inverse Captcha: sum the digits of a circular list that match the next digit, or the digit halfway around. */
public class Day1 implements Day {

    public static void main(String[] args) {
        Runner.run(Day1.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        return captcha(Parse.digits(input.get(0)), 1);
    }

    @Override
    public Object part2(List<String> input) {
        int[] digits = Parse.digits(input.get(0));
        int answer = captcha(digits, digits.length / 2);
        draw(digits, captcha(digits, 1), answer);
        return answer;
    }

    static int captcha(int[] digits, int offset) {
        int sum = 0;
        for (int i = 0; i < digits.length; i++) {
            if (digits[i] == digits[(i + offset) % digits.length]) sum += digits[i];
        }
        return sum;
    }

    /** The digits around a circle, matching neighbours in gold, and the pairs matching halfway around as diameters. */
    private static void draw(int[] digits, int part1, int part2) {
        if (!Runner.drawingEnabled()) return;
        int size = 900;
        double c = size / 2.0, ring = size * 0.44;
        BufferedImage image = Picture.canvas(size, size);
        Graphics2D g = Picture.graphics(image);
        int n = digits.length;
        for (int i = 0; i < n / 2; i++) {
            if (digits[i] != digits[i + n / 2]) continue;
            double a = 2 * Math.PI * i / n;
            Color color = Picture.alpha(Picture.heat(digits[i] / 9.0), 70);
            Picture.line(g, c + ring * Math.cos(a), c + ring * Math.sin(a), c - ring * Math.cos(a), c - ring * Math.sin(a), color, 1f);
        }
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            boolean match = digits[i] == digits[(i + 1) % n];
            double r = ring + 6 + digits[i] * 2.2;
            Picture.line(g, c + ring * Math.cos(a), c + ring * Math.sin(a), c + r * Math.cos(a), c + r * Math.sin(a),
                    match ? Picture.GOLD : Picture.alpha(Picture.SILVER, 120), match ? 2f : 1f);
        }
        Picture.centeredText(g, n + " digits", c, c, 26, Picture.TEXT);
        g.dispose();
        Picture.save(1, "Inverse Captcha",
                "In a circular list of digits, sum every digit that equals the next digit (part 1), or that equals the digit halfway around the circle (part 2).",
                "The digits around the circle (spike length = digit); gold spikes match their neighbour; the diameters join digits that match the one halfway around.",
                image, part1, part2);
    }
}
