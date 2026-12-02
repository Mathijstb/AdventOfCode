package day2;

import fileUtils.FileReader;
import java.util.*;

public class Day2 {

    private static final String COLORS = "roygbv";

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input2.csv");
        String program = String.join("", lines).trim();
        System.out.println("Part 1: total distance: " + travel(program));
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
