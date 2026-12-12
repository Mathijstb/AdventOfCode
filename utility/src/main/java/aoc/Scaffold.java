package aoc;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Creates year modules and day skeletons, used by {@link NewDay}, {@link NewYear} and {@code ./aoc init}.
 * <p>
 * If a session cookie is available ({@code $AOC_SESSION} or {@code ~/.config/aoc/session}), a new day's input is
 * downloaded as well, once the puzzle has unlocked.
 */
public final class Scaffold {

    private static final Pattern YEAR = Pattern.compile("\\d{4}");
    private static final Pattern DAY_PACKAGE = Pattern.compile("day(\\d+)");

    private final Path root;

    public Scaffold(Path root) {
        this.root = root;
    }

    /** The repository: the folder above this class whose pom.xml lists the modules (or the working directory's). */
    public static Scaffold forRepository() {
        try {
            Path start = Path.of(Scaffold.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Optional<Path> found = findRoot(start).or(() -> findRoot(Path.of("").toAbsolutePath()));
            return new Scaffold(found.orElseThrow(() -> new IllegalStateException("Cannot find the repository root")));
        } catch (java.net.URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Optional<Path> findRoot(Path from) {
        for (Path p = from; p != null; p = p.getParent()) {
            Path pom = p.resolve("pom.xml");
            try {
                if (Files.isRegularFile(pom) && Files.readString(pom).contains("<modules>")) return Optional.of(p);
            } catch (IOException ignored) {
                // keep looking
            }
        }
        return Optional.empty();
    }

    /** The highest year that has a module. */
    public int latestYear() {
        return years().max(Comparator.naturalOrder()).orElseThrow(() -> new IllegalStateException("No year modules"));
    }

    public boolean yearExists(int year) {
        return Files.isRegularFile(root.resolve(year + "/pom.xml"));
    }

    /** The day after the highest existing day of the year (1 for a new year). */
    public int nextDay(int year) {
        Path java = root.resolve(year + "/src/main/java");
        if (!Files.isDirectory(java)) return 1;
        try (Stream<Path> files = Files.list(java)) {
            return files.map(p -> p.getFileName().toString())
                    .map(name -> name.startsWith("Day") ? name.replaceAll("^Day(\\d+).*", "day$1") : name)
                    .map(DAY_PACKAGE::matcher).filter(Matcher::matches)
                    .mapToInt(m -> Integer.parseInt(m.group(1))).max().orElse(0) + 1;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Creates the module of a year: pom, Application and resources, and adds it to the root pom. */
    public void createYear(int year) {
        if (yearExists(year)) {
            System.out.println("Year " + year + " already exists");
            return;
        }
        Path dir = root.resolve(String.valueOf(year));
        write(dir.resolve("pom.xml"), """
                <?xml version="1.0" encoding="UTF-8"?>
                <project xmlns="http://maven.apache.org/POM/4.0.0"
                         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
                    <modelVersion>4.0.0</modelVersion>
                    <artifactId>%d</artifactId>

                    <parent>
                        <artifactId>AdventOfCode</artifactId>
                        <groupId>groupId</groupId>
                        <version>1.0-SNAPSHOT</version>
                    </parent>

                    <dependencies>
                        <dependency>
                            <artifactId>utility</artifactId>
                            <groupId>groupId</groupId>
                        </dependency>
                    </dependencies>
                </project>
                """.formatted(year));
        write(dir.resolve("src/main/java/Application.java"), """
                import aoc.Runner;

                /** Runs a day of %d: no arguments for the latest day, a day number, a day number and an input file, or "all". */
                public class Application {

                    public static void main(String[] args) {
                        Runner.run(%d, args);
                    }
                }
                """.formatted(year, year));
        write(dir.resolve("src/main/resources/answers.txt"), "");
        addModule(year);
        System.out.println("Created module " + year + " (reload Maven in IntelliJ to see it)");
    }

    /** Creates {@code dayN/DayN.java} and {@code inputN.csv} (creating the year if needed), and downloads the input. */
    public void createDay(int year, int day) {
        if (!yearExists(year)) createYear(year);
        Path java = root.resolve(year + "/src/main/java/day" + day + "/Day" + day + ".java");
        if (Files.exists(java)) {
            System.out.println("Day " + day + " of " + year + " already exists: " + root.relativize(java));
        } else {
            write(java, """
                    package day%1$d;

                    import aoc.Day;
                    import aoc.Runner;

                    import java.util.List;

                    public class Day%1$d implements Day {

                        public static void main(String[] args) {
                            Runner.run(Day%1$d.class, args);
                        }

                        @Override
                        public Object part1(List<String> input) {
                            return null;
                        }

                        @Override
                        public Object part2(List<String> input) {
                            return null;
                        }
                    }
                    """.formatted(day));
            System.out.println("Created " + root.relativize(java));
        }
        Path input = root.resolve(year + "/src/main/resources/input" + day + ".csv");
        if (!Files.exists(input)) write(input, "");
        downloadInput(year, day, input);
    }

    private void downloadInput(int year, int day, Path input) {
        try {
            if (Files.size(input) > 0) return;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Optional<String> session = session();
        if (session.isEmpty()) {
            System.out.println(root.relativize(input) + " is empty: paste the input there, or put your session cookie in"
                    + " ~/.config/aoc/session to download inputs");
            return;
        }
        ZonedDateTime unlock = ZonedDateTime.of(year, 12, day, 5, 0, 0, 0, ZoneOffset.UTC);
        if (ZonedDateTime.now(ZoneOffset.UTC).isBefore(unlock)) {
            System.out.println("Day " + day + " unlocks at " + unlock.withZoneSameInstant(java.time.ZoneId.systemDefault())
                    + "; download the input later with ./aoc input " + year + " " + day);
            return;
        }
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://adventofcode.com/" + year + "/day/" + day + "/input"))
                    .header("Cookie", "session=" + session.get())
                    .header("User-Agent", System.getenv().getOrDefault("AOC_USER_AGENT", "AdventOfCode Java solutions (aoc helper)"))
                    .build();
            HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.out.println("Could not download the input (HTTP " + response.statusCode() + "); is the session cookie still valid?");
                return;
            }
            Files.writeString(input, response.body());
            System.out.println("Downloaded the input to " + root.relativize(input) + " (" + response.body().lines().count() + " lines)");
        } catch (IOException e) {
            System.out.println("Could not download the input: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static Optional<String> session() {
        String env = System.getenv("AOC_SESSION");
        if (env != null && !env.isBlank()) return Optional.of(env.trim());
        Path file = Path.of(System.getProperty("user.home"), ".config/aoc/session");
        try {
            return Files.isRegularFile(file) ? Optional.of(Files.readString(file).trim()).filter(s -> !s.isEmpty()) : Optional.empty();
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private Stream<Integer> years() {
        try (Stream<Path> dirs = Files.list(root)) {
            return dirs.filter(d -> YEAR.matcher(d.getFileName().toString()).matches() && Files.isRegularFile(d.resolve("pom.xml")))
                    .map(d -> Integer.parseInt(d.getFileName().toString())).toList().stream();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Adds {@code <module>year</module>} to the root pom, keeping the years in order. */
    private void addModule(int year) {
        Path pom = root.resolve("pom.xml");
        String text = read(pom);
        if (text.contains("<module>" + year + "</module>")) return;
        Matcher modules = Pattern.compile("([ \\t]*)<module>(\\w+)</module>\\R").matcher(text);
        int insertAt = -1;
        String indent = "        ";
        while (modules.find()) {
            indent = modules.group(1);
            String name = modules.group(2);
            if (YEAR.matcher(name).matches() && Integer.parseInt(name) > year) {
                insertAt = modules.start();
                break;
            }
            insertAt = modules.end();
        }
        if (insertAt < 0) throw new IllegalStateException("No <modules> in " + pom);
        write(pom, text.substring(0, insertAt) + indent + "<module>" + year + "</module>\n" + text.substring(insertAt));
    }

    private static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void write(Path file, String text) {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, text);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Parses an optional argument, or uses the default. */
    static int argument(List<String> args, int index, int defaultValue) {
        return args.size() > index ? Integer.parseInt(args.get(index)) : defaultValue;
    }
}
