package aoc;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Small helpers for reading numbers out of puzzle lines. */
public final class Parse {

    private static final Pattern INTEGER = Pattern.compile("-?\\d+");

    private Parse() {
    }

    /** All integers in the text, with their sign: {@code "x=-3, y=12"} gives [-3, 12]. */
    public static List<Long> longs(String text) {
        List<Long> result = new ArrayList<>();
        Matcher m = INTEGER.matcher(text);
        while (m.find()) result.add(Long.parseLong(m.group()));
        return result;
    }

    /** All integers in the text, with their sign. */
    public static List<Integer> ints(String text) {
        return longs(text).stream().map(Math::toIntExact).toList();
    }

    /** All integers in the text as an array, handy for destructuring: {@code int[] n = Parse.intArray(line);}. */
    public static int[] intArray(String text) {
        return longs(text).stream().mapToInt(Math::toIntExact).toArray();
    }

    /** The digits of a line, e.g. {@code "1234"} gives [1, 2, 3, 4]. */
    public static int[] digits(String text) {
        return text.chars().filter(Character::isDigit).map(c -> c - '0').toArray();
    }
}
