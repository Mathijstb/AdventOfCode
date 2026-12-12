package day8;

import fileUtils.FileReader;
import java.util.*;

public class Day8 {

    public static void main(String[] args) {
        aoc.Runner.run(Day8.class, args);
    }

    private static final long PART_2_OFFSET = 100_000_000_000_000L;

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input8.csv");
        String seed = value(lines, "Seed");
        long start = Long.parseLong(value(lines, "Password start"));
        int length = Integer.parseInt(value(lines, "Password length"));
        System.out.println("Password: " + password(seed, start, length));
        System.out.println("New password: " + password(seed, start + PART_2_OFFSET, length));
    }

    private static String value(List<String> lines, String key) {
        return lines.stream().filter(l -> l.startsWith(key + ": ")).findFirst().orElseThrow().substring(key.length() + 2).trim();
    }

    // Start is 1-based, as in the puzzle.
    private static String password(String seed, long start, int length) {
        StringBuilder password = new StringBuilder();
        for (long p = start - 1; p < start - 1 + length; p++) {
            password.append(letterAt(seed, p));
        }
        return password.toString();
    }

    // After step n the string has length S + n(n+1)/2. A position p beyond the seed was written by the step n
    // with length(n-1) <= p < length(n), as the k-th letter of the reversed copy of positions n-1 .. 2n-2,
    // so it equals the letter at position (n-1) + (n-1-k). Repeat until p is inside the seed.
    private static char letterAt(String seed, long p) {
        int s = seed.length();
        while (p >= s) {
            long n = (long) ((Math.sqrt(8.0 * (p - s) + 1) - 1) / 2);
            while (n > 0 && lengthAfter(s, n - 1) > p) n--;
            while (lengthAfter(s, n) <= p) n++;
            long k = p - lengthAfter(s, n - 1);
            p = (n - 1) + (n - 1 - k);
        }
        return seed.charAt((int) p);
    }

    private static long lengthAfter(int seedLength, long steps) {
        return seedLength + steps * (steps + 1) / 2;
    }
}
