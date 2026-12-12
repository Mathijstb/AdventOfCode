package day4;

import fileUtils.FileReader;
import java.util.*;

public class Day4 {

    public static void main(String[] args) {
        aoc.Runner.run(Day4.class, args);
    }

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input4.csv");
        List<String> barcodes = lines.stream().filter(s -> !s.isBlank()).toList();
        System.out.println("Instructions per barcode: " + barcodes.stream().mapToInt(Day4::shortestPeriod).sum());
        System.out.println("Instructions for the giant barcode: " + shortestPeriod(String.join("", barcodes)));
    }

    // The printer repeats its instructions, so the answer is the smallest period p for which all known colors
    // at positions with the same index modulo p agree.
    private static int shortestPeriod(String barcode) {
        for (int period = 1; period < barcode.length(); period++) {
            if (fits(barcode, period)) return period;
        }
        return barcode.length();
    }

    private static boolean fits(String barcode, int period) {
        char[] colors = new char[period];
        Arrays.fill(colors, '?');
        for (int i = 0; i < barcode.length(); i++) {
            char c = barcode.charAt(i);
            if (c == '?') continue;
            if (colors[i % period] == '?') colors[i % period] = c;
            else if (colors[i % period] != c) return false;
        }
        return true;
    }
}
