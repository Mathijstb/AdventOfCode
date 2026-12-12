package day3;

import fileUtils.FileReader;

import java.util.List;
import java.util.regex.Pattern;

public class Day3 {

    public static void main(String[] args) {
        aoc.Runner.run(Day3.class, args);
    }

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input3.csv");
        long result = executeMulInstructions(lines, false);
        System.out.println("Result: " + result);
        // 181459516 too high
        long resultWithConditionals = executeMulInstructions(lines, true);
        System.out.println("Result with conditionals: " + resultWithConditionals);
    }

    private static final Pattern pattern = Pattern.compile("mul\\((\\d{1,3}),(\\d{1,3})\\)|do\\(\\)|don't\\(\\)");

    // The enabled state carries over from one line to the next
    private static long executeMulInstructions(List<String> lines, boolean handleConditionals) {
        long sum = 0;
        boolean enabled = true;
        for (String line : lines) {
            var matcher = pattern.matcher(line);
            while (matcher.find()) {
                String instruction = matcher.group();
                if (instruction.equals("do()")) {
                    enabled = true;
                } else if (instruction.equals("don't()")) {
                    enabled = false;
                } else if (enabled || !handleConditionals) {
                    sum += Long.parseLong(matcher.group(1)) * Long.parseLong(matcher.group(2));
                }
            }
        }
        return sum;
    }

}
