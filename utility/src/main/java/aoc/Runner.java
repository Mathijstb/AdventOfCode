package aoc;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Runs the puzzles of one year: {@code Runner.run(2026, args)} from a year's {@code Application}.
 * <ul>
 *     <li>no arguments: the latest day that exists</li>
 *     <li>{@code 12}: day 12 with its own input ({@code input12.csv})</li>
 *     <li>{@code 12 path/to/example.txt}: day 12 with another input file (answers are not checked)</li>
 *     <li>{@code all}: every day, as a table; exits with status 1 if an answer differs from {@code answers.txt}</li>
 * </ul>
 * Set {@code -Daoc.draw=true} to let days show or save their visualizations (see {@link #drawingEnabled()}).
 */
public final class Runner {

    private static final String ANSWERS_FILE = "answers.txt";

    private Runner() {
    }

    public record Result(Object answer, long millis, Boolean correct) {
    }

    public static void run(int year, String... args) {
        if (args.length > 0 && args[0].equals("all")) {
            System.exit(runAll(year) ? 0 : 1);
        }
        int day = args.length > 0 ? Integer.parseInt(args[0]) : latestDay();
        List<String> input = args.length > 1 ? readFile(Path.of(args[1])) : readInput(day);
        Map<Integer, List<String>> answers = args.length > 1 ? Map.of() : readAnswers();
        System.out.println("--- " + year + " day " + day + (args.length > 1 ? " (" + args[1] + ")" : "") + " ---");
        Result[] results = solve(day, input, answers.get(day));
        for (int part = 1; part <= 2; part++) {
            Result r = results[part - 1];
            if (r.answer == null) continue;
            System.out.printf("Part %d: %s  (%d ms)%s%n", part, r.answer, r.millis, mark(r.correct));
        }
    }

    /** Runs every day of the year; returns whether all known answers were reproduced. */
    public static boolean runAll(int year) {
        Map<Integer, List<String>> answers = readAnswers();
        boolean allCorrect = true;
        long total = 0;
        System.out.printf("--- %d ---%n%-4s %-22s %-22s %9s%n", year, "day", "part 1", "part 2", "time");
        for (int day = 1; day <= 25; day++) {
            if (dayClass(day).isEmpty()) continue;
            Result[] results;
            try {
                results = solve(day, readInput(day), answers.get(day));
            } catch (RuntimeException e) {
                System.out.printf("%-4d failed: %s%n", day, e);
                allCorrect = false;
                continue;
            }
            long millis = results[0].millis + results[1].millis;
            total += millis;
            System.out.printf("%-4d %-22s %-22s %7d ms%n", day, cell(results[0]), cell(results[1]), millis);
            for (Result r : results) if (Boolean.FALSE.equals(r.correct)) allCorrect = false;
        }
        System.out.printf("total %d ms, %s%n", total, allCorrect ? "all answers correct" : "SOME ANSWERS ARE WRONG");
        return allCorrect;
    }

    public static Result[] solve(int day, List<String> input, List<String> expected) {
        Day solution = newDay(day);
        Result[] results = new Result[2];
        for (int part = 1; part <= 2; part++) {
            long start = System.nanoTime();
            Object answer = part == 1 ? solution.part1(List.copyOf(input)) : solution.part2(List.copyOf(input));
            long millis = (System.nanoTime() - start) / 1_000_000;
            Boolean correct = expected == null || expected.size() < part || answer == null ? null
                    : expected.get(part - 1).equals(String.valueOf(answer));
            results[part - 1] = new Result(answer, millis, correct);
        }
        return results;
    }

    /** Whether days should open windows or write images for their visualizations. */
    public static boolean drawingEnabled() {
        return Boolean.getBoolean("aoc.draw");
    }

    public static List<String> readInput(int day) {
        String name = "input" + day + ".csv";
        try (InputStream in = Runner.class.getClassLoader().getResourceAsStream(name)) {
            if (in == null) throw new IllegalStateException("No input file " + name + " on the classpath");
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static List<String> readFile(Path path) {
        try {
            return Files.readAllLines(path);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** answers.txt: one line per day, {@code day<TAB>part 1<TAB>part 2}. */
    private static Map<Integer, List<String>> readAnswers() {
        Map<Integer, List<String>> answers = new HashMap<>();
        try (InputStream in = Runner.class.getClassLoader().getResourceAsStream(ANSWERS_FILE)) {
            if (in == null) return answers;
            new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().filter(l -> !l.isBlank()).forEach(line -> {
                String[] parts = line.split("\t");
                answers.put(Integer.parseInt(parts[0]), List.of(parts).subList(1, parts.length));
            });
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return answers;
    }

    private static int latestDay() {
        for (int day = 25; day >= 1; day--) if (dayClass(day).isPresent()) return day;
        throw new IllegalStateException("No days found");
    }

    private static Optional<Class<?>> dayClass(int day) {
        try {
            return Optional.of(Class.forName("day" + day + ".Day" + day));
        } catch (ClassNotFoundException e) {
            return Optional.empty();
        }
    }

    private static Day newDay(int day) {
        Class<?> c = dayClass(day).orElseThrow(() -> new IllegalStateException("No class day" + day + ".Day" + day));
        try {
            return (Day) c.getDeclaredConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException e) {
            throw new IllegalStateException(e);
        } catch (InvocationTargetException e) {
            throw e.getCause() instanceof RuntimeException r ? r : new IllegalStateException(e.getCause());
        }
    }

    private static String mark(Boolean correct) {
        return correct == null ? "" : correct ? "  ✓" : "  ✗ (accepted answer differs)";
    }

    private static String cell(Result r) {
        if (r.answer == null) return "-";
        String s = String.valueOf(r.answer);
        if (s.length() > 18) s = s.substring(0, 15) + "...";
        return s + (r.correct == null ? "" : r.correct ? " ✓" : " ✗");
    }
}
