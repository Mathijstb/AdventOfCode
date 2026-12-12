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

    private static char recognise(int height, int from, int to, BiPredicate<Integer, Integer> lit) {
        List<String> rows = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            StringBuilder row = new StringBuilder();
            for (int x = from; x < to; x++) row.append(lit.test(x, y) ? '#' : '.');
            rows.add(row.toString());
        }
        while (!rows.isEmpty() && !rows.get(0).contains("#")) rows.remove(0);
        while (!rows.isEmpty() && !rows.get(rows.size() - 1).contains("#")) rows.remove(rows.size() - 1);
        Character c = FONT.get(String.join("\n", rows));
        if (c == null) throw new IllegalArgumentException("Unknown letter:\n" + String.join("\n", rows));
        return c;
    }

    private static boolean columnEmpty(int height, int x, BiPredicate<Integer, Integer> lit) {
        for (int y = 0; y < height; y++) if (lit.test(x, y)) return false;
        return true;
    }

    private static Map.Entry<String, Character> glyph(char c, String... rows) {
        return Map.entry(String.join("\n", rows), c);
    }
}
