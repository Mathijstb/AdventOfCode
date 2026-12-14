package day4;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** High-Entropy Passphrases: count passphrases without repeated words, then without words that are anagrams. */
public class Day4 implements Day {

    public static void main(String[] args) {
        Runner.run(Day4.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        return input.stream().filter(line -> valid(line, Function.identity())).count();
    }

    @Override
    public Object part2(List<String> input) {
        long answer = input.stream().filter(line -> valid(line, Day4::sorted)).count();
        draw(input, (Long) part1(input), answer);
        return answer;
    }

    static boolean valid(String line, Function<String, String> key) {
        String[] words = line.trim().split("\\s+");
        return Arrays.stream(words).map(key).distinct().count() == words.length;
    }

    static String sorted(String word) {
        char[] c = word.toCharArray();
        Arrays.sort(c);
        return new String(c);
    }

    /** Every passphrase as a row of words: repeated words red, anagrams of another word orange, valid rows green. */
    private static void draw(List<String> input, long part1, long part2) {
        if (!Runner.drawingEnabled()) return;
        int columns = 4, rows = (input.size() + columns - 1) / columns, letter = 3, rowHeight = 7, gap = 3, columnWidth = 340;
        BufferedImage image = Picture.canvas(columns * columnWidth, rows * rowHeight + 8);
        Graphics2D g = Picture.graphics(image);
        Color repeated = new Color(255, 70, 70), anagram = new Color(255, 160, 40);
        for (int i = 0; i < input.size(); i++) {
            String[] words = input.get(i).trim().split("\\s+");
            Map<String, Integer> exact = count(words, Function.identity()), letters = count(words, Day4::sorted);
            boolean ok1 = exact.size() == words.length, ok2 = letters.size() == words.length;
            int x = (i / rows) * columnWidth + 6, y = (i % rows) * rowHeight + 4;
            for (String word : words) {
                Color color = exact.get(word) > 1 ? repeated
                        : letters.get(sorted(word)) > 1 ? anagram
                        : ok2 ? Picture.GREEN : Picture.alpha(Picture.SILVER, 255).darker();
                g.setColor(color);
                g.fillRect(x, y, word.length() * letter, rowHeight - 2);
                x += word.length() * letter + gap;
            }
            if (ok1 && ok2) Picture.dot(g, (i / rows + 1) * columnWidth - 8, y + rowHeight / 2.0 - 1, 2.5, Picture.GOLD);
        }
        g.dispose();
        Picture.save(4, "High-Entropy Passphrases",
                "Count the passphrases (lines of words) in which no word occurs twice (part 1), and in which no two words are anagrams of each other (part 2).",
                "Each row is a passphrase, each block a word: red repeats another word, orange is an anagram of another word, green rows (gold dot) are valid for both parts.",
                image, part1, part2);
    }

    private static Map<String, Integer> count(String[] words, Function<String, String> key) {
        Map<String, Integer> counts = new HashMap<>();
        for (String w : words) counts.merge(key.apply(w), 1, Integer::sum);
        return counts;
    }
}
