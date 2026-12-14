package day21;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Dirac Dice: a race around a ten-space track, first with a deterministic die, then with one that splits the universe. */
public class Day21 implements Day {

    public static void main(String[] args) {
        Runner.run(Day21.class, args);
    }

    private int start1, start2;
    /** The scores of both players after each of their turns in the practice game. */
    private final List<int[]> race = new ArrayList<>();
    private long practice;

    @Override
    public Object part1(List<String> input) {
        start1 = Integer.parseInt(input.get(0).substring(input.get(0).lastIndexOf(' ') + 1));
        start2 = Integer.parseInt(input.get(1).substring(input.get(1).lastIndexOf(' ') + 1));
        int[] position = {start1, start2}, score = new int[2];
        int rolls = 0, player = 0;
        while (true) {
            int move = 0;
            for (int i = 0; i < 3; i++) move += rolls++ % 100 + 1;
            position[player] = (position[player] + move - 1) % 10 + 1;
            score[player] += position[player];
            race.add(score.clone());
            if (score[player] >= 1000) return practice = (long) score[1 - player] * rolls;
            player = 1 - player;
        }
    }

    /** How many of the 27 universes of three rolls of the Dirac die give each total 3..9. */
    static final int[] WAYS = {0, 0, 0, 1, 3, 6, 7, 6, 3, 1};

    /** wins[p1][p2][s1][s2]: the universes won by the player to move and by the other one, from this state. */
    private long[][][][][] memo;

    @Override
    public Object part2(List<String> input) {
        memo = new long[11][11][21][21][];
        long[] wins = wins(start1, start2, 0, 0);
        if (Runner.drawingEnabled()) draw(wins);
        return Math.max(wins[0], wins[1]);
    }

    /** Left: the practice race to 1000. Right: player 1's share of the Dirac universes for every pair of starting spaces. */
    private void draw(long[] wins) {
        int chartW = 520, chartH = 460, cell = 46, gap = 30;
        BufferedImage image = Picture.canvas(chartW + 10 * cell + 3 * gap + 20, 10 * cell + 60 + 2 * gap);
        Graphics2D g = Picture.graphics(image);
        int left = gap + 30, top = gap, bottom = gap + chartH - 30, right = gap + chartW;
        Picture.line(g, left, bottom, right, bottom, Picture.SILVER, 1f);
        Picture.line(g, left, top, left, bottom, Picture.SILVER, 1f);
        Color[] colors = {Picture.GOLD, new Color(120, 170, 255)};
        double xs = (double) (right - left) / race.size(), ys = (double) (bottom - top) / 1000;
        for (int p = 0; p < 2; p++)
            for (int i = 1; i < race.size(); i++)
                Picture.line(g, left + (i - 1) * xs, bottom - race.get(i - 1)[p] * ys, left + i * xs, bottom - race.get(i)[p] * ys, colors[p], 2f);
        Picture.line(g, left, bottom - 1000 * ys, right, bottom - 1000 * ys, Picture.alpha(Color.WHITE, 90), 1f);
        Picture.text(g, "1000", left - 34, top + 4, 11, Picture.TEXT);
        Picture.text(g, "practice game: score per turn", left, bottom + 20, 12, Picture.TEXT);
        Picture.text(g, "player 1", left + 10, top + 20, 12, colors[0]);
        Picture.text(g, "player 2", left + 10, top + 36, 12, colors[1]);
        int gx = right + gap + 20, gy = gap + 20;
        for (int a = 1; a <= 10; a++)
            for (int b = 1; b <= 10; b++) {
                memo = new long[11][11][21][21][];
                long[] w = wins(a, b, 0, 0);
                double share = (double) w[0] / (w[0] + w[1]);
                int x = gx + (a - 1) * cell, y = gy + (b - 1) * cell;
                g.setColor(Picture.heat((share - 0.4) / 0.35));
                g.fillRect(x, y, cell - 2, cell - 2);
                Picture.centeredText(g, String.format(Locale.ROOT, "%.0f", share * 100), x + cell / 2.0 - 1, y + cell / 2.0 - 1, 13, Picture.NIGHT);
                if (a == start1 && b == start2) {
                    g.setColor(Color.WHITE);
                    g.setStroke(new BasicStroke(3f));
                    g.drawRect(x - 1, y - 1, cell, cell);
                }
            }
        for (int i = 1; i <= 10; i++) {
            Picture.centeredText(g, String.valueOf(i), gx + (i - 1) * cell + cell / 2.0, gy - 10, 11, Picture.TEXT);
            Picture.centeredText(g, String.valueOf(i), gx - 12, gy + (i - 1) * cell + cell / 2.0, 11, Picture.TEXT);
        }
        Picture.text(g, "player 1 start →, player 2 start ↓", gx, gy + 10 * cell + 16, 12, Picture.TEXT);
        g.dispose();
        Picture.save(21, "Dirac Dice",
                "Two pawns race around a track of 10 spaces, scoring the space they land on: what is the loser's score times the number of rolls when a deterministic 1..100 die reaches 1000 (part 1), "
                        + "and with a three-sided die that splits the universe on every roll, in how many universes does the more successful player reach 21 first (part 2)?",
                "Left: both scores in the practice game, turn by turn. Right: % of Dirac universes won by player 1 for every pair of starting spaces (colder = fewer, warmer = more; white box = this input, "
                        + start1 + " and " + start2 + ": " + String.format(Locale.ROOT, "%,d", wins[0]) + " vs " + String.format(Locale.ROOT, "%,d", wins[1]) + ").",
                image, practice, Math.max(wins[0], wins[1]));
    }

    private long[] wins(int position, int otherPosition, int score, int otherScore) {
        long[] known = memo[position][otherPosition][score][otherScore];
        if (known != null) return known;
        long[] result = new long[2];
        for (int total = 3; total <= 9; total++) {
            int next = (position + total - 1) % 10 + 1;
            if (score + next >= 21) result[0] += WAYS[total];
            else {
                long[] then = wins(otherPosition, next, otherScore, score + next);
                result[0] += WAYS[total] * then[1];
                result[1] += WAYS[total] * then[0];
            }
        }
        memo[position][otherPosition][score][otherScore] = result;
        return result;
    }
}
