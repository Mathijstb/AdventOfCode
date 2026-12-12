package day3;

import fileUtils.FileReader;
import java.util.*;

public class Day3 {

    public static void main(String[] args) {
        aoc.Runner.run(Day3.class, args);
    }

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input3.csv");
        List<String> banks = lines.stream().map(String::trim).filter(s -> !s.isEmpty()).toList();
        System.out.println("Total output joltage: " + totalJoltage(banks, 2));
        System.out.println("Total output joltage (12 batteries): " + totalJoltage(banks, 12));
    }

    private static long totalJoltage(List<String> banks, int batteries) {
        return banks.stream().mapToLong(bank -> maxJoltage(bank, batteries)).sum();
    }

    // Greedy: each next digit is the largest one that still leaves enough batteries for the remaining digits
    private static long maxJoltage(String bank, int batteries) {
        long joltage = 0;
        int start = 0;
        for (int remaining = batteries; remaining > 0; remaining--) {
            int best = start;
            for (int i = start; i <= bank.length() - remaining; i++) {
                if (bank.charAt(i) > bank.charAt(best)) best = i;
            }
            joltage = joltage * 10 + (bank.charAt(best) - '0');
            start = best + 1;
        }
        return joltage;
    }
}
