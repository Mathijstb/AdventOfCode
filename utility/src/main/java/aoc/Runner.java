package aoc;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runs the puzzles of one year: {@code Runner.run(2026, args)} from a year's {@code Application}.
 * <ul>
 *     <li>no arguments: the latest day that exists</li>
 *     <li>{@code 12}: day 12 with its own input ({@code input12.csv})</li>
 *     <li>{@code 12 path/to/example.txt}: day 12 with another input file (answers are not checked)</li>
 *     <li>{@code all}: every day of the year as a table; exits with status 1 if a known answer is not reproduced</li>
 * </ul>
 * A day is the class {@code dayN.DayN} (or {@code DayN} in the default package). New days implement {@link Day};
 * older days with a {@code public static void execute()} that prints the answers still run: the runner then checks
 * that the accepted answers from {@code answers.txt} appear in what they print. Days split into {@code DayNa} and
 * {@code DayNb} classes run one after the other.
 * <p>
 * System properties: {@code -Daoc.draw=true} lets days show or save their visualizations
 * (see {@link #drawingEnabled()}); {@code -Daoc.quiet=true} hides what older days print.
 */
public final class Runner {

    private static final String ANSWERS_FILE = "answers.txt";

    public enum Status { CORRECT, WRONG, UNKNOWN }

    /** The answer to one part. For older days {@code answer} is the expected answer when it was printed. */
    public record Result(int part, Object answer, Status status, long millis) {
    }

    private Runner() {
    }

    public static void run(int year, String... args) {
        if (args.length > 0 && args[0].equals("all")) {
            System.exit(runAll(year) ? 0 : 1);
        }
        int day = args.length > 0 ? Integer.parseInt(args[0]) : latestDay();
        Path inputFile = args.length > 1 ? Path.of(args[1]) : null;
        System.out.println("--- " + year + " day " + day + (inputFile != null ? " (" + inputFile + ")" : "") + " ---");
        List<Result> results = run(day, inputFile, inputFile == null ? readAnswers().get(day) : null, false);
        results.forEach(r -> System.out.printf("Part %d: %s  (%d ms)%s%n", r.part, r.answer, r.millis, mark(r.status)));
        if (Boolean.getBoolean("aoc.report")) {
            results.forEach(r -> System.err.printf("AOC-RESULT %d %d %s %d%n", day, r.part, r.status, r.millis));
        }
        exitUnlessDrawing();
    }

    /** Ends the JVM, so threads a day leaves behind (e.g. IntCode computers) cannot keep it running; windows stay open. */
    private static void exitUnlessDrawing() {
        if (!drawingEnabled()) {
            System.out.flush();
            System.exit(0);
        }
    }

    /**
     * Runs the day of this class, for a {@code main} in the day itself so it can be started from the IDE:
     * {@code public static void main(String[] args) { Runner.run(Day12.class, args); }}. The day number comes from
     * the class name and the year from the module the class is compiled in. An argument is used as input file.
     */
    public static void run(Class<?> dayClass, String... args) {
        Matcher name = Pattern.compile("Day(\\d+)[ab]?").matcher(dayClass.getSimpleName());
        if (!name.matches()) throw new IllegalArgumentException("Not a day class: " + dayClass.getName());
        String[] runArgs = new String[args.length + 1];
        runArgs[0] = name.group(1);
        System.arraycopy(args, 0, runArgs, 1, args.length);
        run(yearOf(dayClass), runArgs);
    }

    /** The year module a class was compiled in (the first 4 digit folder above its class files), or 0. */
    private static int yearOf(Class<?> c) {
        try {
            Path path = Path.of(c.getProtectionDomain().getCodeSource().getLocation().toURI());
            for (Path p = path; p != null; p = p.getParent()) {
                if (p.getFileName() != null && p.getFileName().toString().matches("\\d{4}")) {
                    return Integer.parseInt(p.getFileName().toString());
                }
            }
        } catch (Exception ignored) {
            // unknown location: the year is only used in the header
        }
        return 0;
    }

    /** Runs every day of the year; returns whether no known answer was missed. */
    public static boolean runAll(int year) {
        Map<Integer, List<String>> answers = readAnswers();
        boolean allCorrect = true;
        long total = 0;
        System.out.printf("--- %d ---%n%-4s %-24s %-24s %9s%n", year, "day", "part 1", "part 2", "time");
        for (int day = 1; day <= 25; day++) {
            if (dayClasses(day).isEmpty()) continue;
            List<Result> results;
            try {
                results = run(day, null, answers.get(day), true);
            } catch (RuntimeException e) {
                System.out.printf("%-4d failed: %s%n", day, e);
                allCorrect = false;
                continue;
            }
            long millis = results.stream().mapToLong(Result::millis).max().orElse(0);
            total += millis;
            System.out.printf("%-4d %-24s %-24s %7d ms%n", day, cell(results, 1), cell(results, 2), millis);
            if (results.stream().anyMatch(r -> r.status == Status.WRONG)) allCorrect = false;
        }
        System.out.printf("total %d ms, %s%n", total, allCorrect ? "all known answers reproduced" : "SOME ANSWERS ARE NOT REPRODUCED");
        return allCorrect;
    }

    /**
     * Runs one day. {@code inputFile} replaces the day's own input (only for {@link Day} implementations);
     * {@code expected} are the accepted answers, or null when unknown.
     */
    public static List<Result> run(int day, Path inputFile, List<String> expected, boolean quiet) {
        List<Class<?>> classes = dayClasses(day);
        if (classes.isEmpty()) throw new IllegalStateException("No class day" + day + ".Day" + day);
        if (classes.stream().allMatch(Day.class::isAssignableFrom)) {
            List<String> input = inputFile != null ? readFile(inputFile) : readInput(day);
            return solve(newDay(classes.get(0)), input, expected);
        }
        if (inputFile != null) System.out.println("(this day reads its own input files; the given file is not used)");
        return runPrinting(classes, expected, quiet || Boolean.getBoolean("aoc.quiet"));
    }

    /** Solves both parts of a {@link Day} on the given input. */
    public static List<Result> solve(Day solution, List<String> input, List<String> expected) {
        List<Result> results = new ArrayList<>();
        for (int part = 1; part <= 2; part++) {
            long start = System.nanoTime();
            Object answer = part == 1 ? solution.part1(List.copyOf(input)) : solution.part2(List.copyOf(input));
            long millis = (System.nanoTime() - start) / 1_000_000;
            if (answer == null) continue;
            String known = expected != null && expected.size() >= part ? expected.get(part - 1) : null;
            Status status = known == null ? Status.UNKNOWN : known.equals(String.valueOf(answer)) ? Status.CORRECT : Status.WRONG;
            results.add(new Result(part, answer, status, millis));
        }
        return results;
    }

    /** Runs older days that print their answers, and looks for the accepted answers in the printed text. */
    private static List<Result> runPrinting(List<Class<?>> classes, List<String> expected, boolean quiet) {
        ByteArrayOutputStream printed = new ByteArrayOutputStream();
        PrintStream original = System.out;
        OutputStream target = quiet ? printed : new TeeStream(original, printed);
        System.setOut(new PrintStream(target, true, StandardCharsets.UTF_8));
        long start = System.nanoTime();
        try {
            for (Class<?> c : classes) {
                Method execute = c.getMethod("execute");
                execute.invoke(null);
            }
        } catch (NoSuchMethodException | IllegalAccessException e) {
            throw new IllegalStateException(e);
        } catch (InvocationTargetException e) {
            throw e.getCause() instanceof RuntimeException r ? r : new IllegalStateException(e.getCause());
        } finally {
            System.out.flush();
            System.setOut(original);
        }
        long millis = (System.nanoTime() - start) / 1_000_000;
        String text = printed.toString(StandardCharsets.UTF_8);
        List<Result> results = new ArrayList<>();
        if (expected == null || expected.isEmpty()) {
            results.add(new Result(1, "(printed above, no accepted answers known)", Status.UNKNOWN, millis));
            return results;
        }
        for (int part = 1; part <= expected.size(); part++) {
            String answer = expected.get(part - 1);
            boolean found = containsAnswer(text, answer) || containsAnswer(Letters.readAll(text), answer);
            results.add(new Result(part, found ? answer : "(" + answer + " not printed)", found ? Status.CORRECT : Status.WRONG, millis));
        }
        return results;
    }

    /** Whether {@code answer} appears in {@code text} as a whole word (not as part of a longer number or word). */
    static boolean containsAnswer(String text, String answer) {
        return Pattern.compile("(?<![\\w,=-])" + Pattern.quote(answer) + "(?![\\w,=-])").matcher(text).find();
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
    public static Map<Integer, List<String>> readAnswers() {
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
        for (int day = 25; day >= 1; day--) if (!dayClasses(day).isEmpty()) return day;
        throw new IllegalStateException("No days found");
    }

    /** {@code dayN.DayN} or {@code DayN}, or else the parts {@code DayNa} and {@code DayNb}. */
    static List<Class<?>> dayClasses(int day) {
        List<Class<?>> classes = new ArrayList<>();
        for (String suffix : new String[]{"", "a", "b"}) {
            findClass("day" + day + ".Day" + day + suffix).or(() -> findClass("Day" + day + suffix)).ifPresent(classes::add);
            if (suffix.isEmpty() && !classes.isEmpty()) break;
        }
        return classes;
    }

    private static Optional<Class<?>> findClass(String name) {
        try {
            return Optional.of(Class.forName(name));
        } catch (ClassNotFoundException e) {
            return Optional.empty();
        }
    }

    private static Day newDay(Class<?> c) {
        try {
            return (Day) c.getDeclaredConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException e) {
            throw new IllegalStateException(e);
        } catch (InvocationTargetException e) {
            throw e.getCause() instanceof RuntimeException r ? r : new IllegalStateException(e.getCause());
        }
    }

    private static String mark(Status status) {
        return switch (status) {
            case CORRECT -> "  ✓";
            case WRONG -> "  ✗ (accepted answer differs)";
            case UNKNOWN -> "";
        };
    }

    private static String cell(List<Result> results, int part) {
        return results.stream().filter(r -> r.part == part).findFirst().map(r -> {
            String s = String.valueOf(r.answer);
            if (s.length() > 20) s = s.substring(0, 17) + "...";
            return s + (r.status == Status.CORRECT ? " ✓" : r.status == Status.WRONG ? " ✗" : "");
        }).orElse("-");
    }

    private static final class TeeStream extends OutputStream {
        private final OutputStream first;
        private final OutputStream second;

        TeeStream(OutputStream first, OutputStream second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public void write(int b) throws IOException {
            first.write(b);
            second.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            first.write(b, off, len);
            second.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            first.flush();
            second.flush();
        }
    }
}
