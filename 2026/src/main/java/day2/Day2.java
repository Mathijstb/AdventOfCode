package day2;

import fileUtils.FileReader;
import java.util.*;

public class Day2 {

    public static void main(String[] args) {
        aoc.Runner.run(Day2.class, args);
    }

    private static final String COLORS = "roygbv";

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input2.csv");
        String program = String.join("", lines).trim();
        System.out.println("Part 1: total distance: " + travel(program));
        System.out.println("Part 2: total distance rearranged: " + travel(rearrange(program)));
    }

    private static String rearrange(String program) {
        int[] counts = new int[COLORS.length()];
        program.chars().forEach(c -> counts[COLORS.indexOf(c)]++);
        StringBuilder result = new StringBuilder();
        int position = 0;
        for (int i = 0; i < program.length(); i++) {
            for (int back = 0; back < COLORS.length(); back++) {
                int color = Math.floorMod(position - back, COLORS.length());
                if (counts[color] > 0) {
                    counts[color]--;
                    result.append(COLORS.charAt(color));
                    position = color;
                    break;
                }
            }
        }
        return result.toString();
    }

    private static long travel(String program) {
        int position = 0;
        long total = 0;
        for (char c : program.toCharArray()) {
            int target = COLORS.indexOf(c);
            int distance = Math.floorMod(target - position, COLORS.length());
            total += distance == 0 ? COLORS.length() : distance;
            position = target;
        }
        return total;
    }
}
