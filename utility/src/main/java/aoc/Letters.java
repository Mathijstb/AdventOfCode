package aoc;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;

/**
 * Reads the 6 pixel high capital letters that some puzzles draw as their answer, so a day can return
 * the answer as text instead of printing a picture.
 */
public final class Letters {

    private static final Map<String, Character> FONT = Map.ofEntries(
            glyph('A', ".##.", "#..#", "#..#", "####", "#..#", "#..#"),
            glyph('B', "###.", "#..#", "###.", "#..#", "#..#", "###."),
            glyph('C', ".##.", "#..#", "#...", "#...", "#..#", ".##."),
            glyph('E', "####", "#...", "###.", "#...", "#...", "####"),
            glyph('F', "####", "#...", "###.", "#...", "#...", "#..."),
            glyph('G', ".##.", "#..#", "#...", "#.##", "#..#", ".###"),
            glyph('H', "#..#", "#..#", "####", "#..#", "#..#", "#..#"),
            glyph('I', "###", ".#.", ".#.", ".#.", ".#.", "###"),
            glyph('J', "..##", "...#", "...#", "...#", "#..#", ".##."),
            glyph('K', "#..#", "#.#.", "##..", "#.#.", "#.#.", "#..#"),
            glyph('L', "#...", "#...", "#...", "#...", "#...", "####"),
            glyph('O', ".##.", "#..#", "#..#", "#..#", "#..#", ".##."),
            glyph('P', "###.", "#..#", "#..#", "###.", "#...", "#..."),
            glyph('R', "###.", "#..#", "#..#", "###.", "#.#.", "#..#"),
            glyph('S', ".###", "#...", "#...", ".##.", "...#", "###."),
            glyph('U', "#..#", "#..#", "#..#", "#..#", "#..#", ".##."),
            glyph('Y', "#...#", "#...#", ".#.#.", "..#..", "..#..", "..#.."),
            glyph('Z', "####", "...#", "..#.", ".#..", "#...", "####"));

    private Letters() {
    }

    /** Reads text drawn with '#' (any other character is background). */
    public static String read(List<String> rows) {
        return read(rows.size(), rows.stream().mapToInt(String::length).max().orElse(0),
                (x, y) -> x < rows.get(y).length() && rows.get(y).charAt(x) == '#');
    }

    /**
     * Finds every 6 line high drawing of letters in printed text (runs of exactly 6 lines containing '#' or '█')
     * and returns what could be read, one line per drawing.
     */
    public static String readAll(String text) {
        List<String> lines = text.lines().map(l -> l.replace('█', '#')).toList();
        StringBuilder found = new StringBuilder();
        int i = 0;
        while (i < lines.size()) {
            int start = i;
            while (i < lines.size() && lines.get(i).contains("#")) i++;
            if (i - start == 6) {
                try {
                    found.append(read(lines.subList(start, i))).append('\n');
                } catch (IllegalArgumentException ignored) {
                    // not a drawing of letters
                }
            }
            if (i == start) i++;
        }
        return found.toString();
    }

    /** Reads text from a lit-pixel predicate over {@code width x height} pixels (x to the right, y down). */
    public static String read(int height, int width, BiPredicate<Integer, Integer> lit) {
        StringBuilder text = new StringBuilder();
        int x = 0;
        while (x < width) {
            if (columnEmpty(height, x, lit)) {
                x++;
                continue;
            }
            int start = x;
            while (x < width && !columnEmpty(height, x, lit)) x++;
            text.append(recognise(height, start, x, lit));
        }
        return text.toString();
    }

    /** Reads the letters between columns {@code from} and {@code to}; letters may touch, so try each known width. */
    private static String recognise(int height, int from, int to, BiPredicate<Integer, Integer> lit) {
        Character whole = FONT.get(glyphKey(height, from, to, lit));
        if (whole != null) return String.valueOf(whole);
        for (int width = 5; width >= 3; width--) {
            if (from + width >= to) continue;
            Character first = FONT.get(glyphKey(height, from, from + width, lit));
            if (first == null) continue;
            try {
                return first + recognise(height, from + width, to, lit);
            } catch (IllegalArgumentException ignored) {
                // try another width
            }
        }
        throw new IllegalArgumentException("Unknown letter:\n" + glyphKey(height, from, to, lit));
    }

    private static String glyphKey(int height, int from, int to, BiPredicate<Integer, Integer> lit) {
        List<String> rows = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            StringBuilder row = new StringBuilder();
            for (int x = from; x < to; x++) row.append(lit.test(x, y) ? '#' : '.');
            rows.add(row.toString());
        }
        while (!rows.isEmpty() && !rows.get(0).contains("#")) rows.remove(0);
        while (!rows.isEmpty() && !rows.get(rows.size() - 1).contains("#")) rows.remove(rows.size() - 1);
        return String.join("\n", rows);
    }

    private static boolean columnEmpty(int height, int x, BiPredicate<Integer, Integer> lit) {
        for (int y = 0; y < height; y++) if (lit.test(x, y)) return false;
        return true;
    }

    private static Map.Entry<String, Character> glyph(char c, String... rows) {
        return Map.entry(String.join("\n", rows), c);
    }
}
