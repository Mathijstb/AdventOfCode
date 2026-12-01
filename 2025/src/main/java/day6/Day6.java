package day6;

import fileUtils.FileReader;
import java.util.*;
import java.util.function.Function;

public class Day6 {

    private record Problem(List<String> rows, char operator) {}

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input6.csv").stream().filter(s -> !s.isEmpty()).toList();
        List<Problem> problems = parseProblems(lines);
        System.out.println("Grand total: " + grandTotal(problems, Day6::readRows));
    }

    // Problems are separated by a column containing only spaces; the operator is in the last line
    private static List<Problem> parseProblems(List<String> lines) {
        int width = lines.stream().mapToInt(String::length).max().orElseThrow();
        List<String> padded = lines.stream().map(line -> String.format("%-" + width + "s", line)).toList();
        List<Problem> problems = new ArrayList<>();
        int start = 0;
        for (int x = 0; x <= width; x++) {
            final int column = x;
            if (x == width || padded.stream().allMatch(line -> line.charAt(column) == ' ')) {
                if (x > start) {
                    final int from = start;
                    List<String> rows = padded.subList(0, padded.size() - 1).stream().map(line -> line.substring(from, column)).toList();
                    problems.add(new Problem(rows, padded.getLast().substring(from, column).trim().charAt(0)));
                }
                start = x + 1;
            }
        }
        return problems;
    }

    private static List<Long> readRows(Problem problem) {
        return problem.rows().stream().map(String::trim).filter(s -> !s.isEmpty()).map(Long::parseLong).toList();
    }

    private static long grandTotal(List<Problem> problems, Function<Problem, List<Long>> readNumbers) {
        return problems.stream().mapToLong(problem -> {
            List<Long> numbers = readNumbers.apply(problem);
            return problem.operator() == '*'
                    ? numbers.stream().reduce(1L, Math::multiplyExact)
                    : numbers.stream().reduce(0L, Math::addExact);
        }).reduce(0L, Math::addExact);
    }
}
