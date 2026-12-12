package fileUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Reads puzzle inputs from the classpath (a year's {@code src/main/resources}). */
public class FileReader {

    public static FileReader getFileReader() {
        return new FileReader();
    }

    /** The lines of a resource file, e.g. {@code readFile("input12.csv")}, as a modifiable list. */
    public List<String> readFile(String filename) {
        return new ArrayList<>(readText(filename).lines().toList());
    }

    /** The whole content of a resource file. */
    public String readText(String filename) {
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        if (loader == null) loader = FileReader.class.getClassLoader();
        try (InputStream in = loader.getResourceAsStream(filename)) {
            if (in == null) throw new IllegalArgumentException("Resource not found on the classpath: " + filename);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + filename, e);
        }
    }

    /** The lines of a resource file split into blocks at blank lines. */
    public List<List<String>> readBlocks(String filename) {
        return splitLines(readFile(filename), String::isBlank);
    }

    /** Splits lines into groups at separator lines (which are left out). */
    public static List<List<String>> splitLines(List<String> lines, Predicate<String> separatorPredicate) {
        var result = new ArrayList<List<String>>();
        var subList = new ArrayList<String>();
        for (String line : lines) {
            if (separatorPredicate.test(line)) {
                result.add(subList);
                subList = new ArrayList<>();
            } else {
                subList.add(line);
            }
        }
        if (!subList.isEmpty()) result.add(subList);
        return result;
    }
}
