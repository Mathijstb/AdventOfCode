package day23;

import aoc.Day;
import aoc.Runner;
import drawUtils.GridDrawing;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/** Amphipod: sort the amphipods into their side rooms with the least energy (Dijkstra over burrow states). */
public class Day23 implements Day {

    public static void main(String[] args) {
        Runner.run(Day23.class, args);
    }

    static final int HALL = 11;
    static final int[] DOORS = {2, 4, 6, 8};
    static final int[] ENERGY = {1, 10, 100, 1000};

    /**
     * A burrow as a string: the 11 hallway spaces, then each room from top to bottom (room 0 first).
     * The cheapest way from the start to the sorted burrow, with every state on the way.
     */
    record Solution(long energy, List<String> states, List<Long> energies, int depth) {
    }

    static Solution solve(List<String> rooms) {
        int depth = rooms.size();
        StringBuilder start = new StringBuilder(".".repeat(HALL));
        for (int r = 0; r < 4; r++) for (String row : rooms) start.append(row.charAt(r));
        StringBuilder goal = new StringBuilder(".".repeat(HALL));
        for (int r = 0; r < 4; r++) goal.append(String.valueOf((char) ('A' + r)).repeat(depth));
        String target = goal.toString();
        Map<String, Long> best = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        record Entry(long energy, String state) {
        }
        PriorityQueue<Entry> queue = new PriorityQueue<>((a, b) -> Long.compare(a.energy, b.energy));
        queue.add(new Entry(0, start.toString()));
        best.put(start.toString(), 0L);
        while (!queue.isEmpty()) {
            Entry e = queue.poll();
            if (e.energy > best.get(e.state)) continue;
            if (e.state.equals(target)) {
                List<String> path = new ArrayList<>();
                List<Long> energies = new ArrayList<>();
                for (String s = target; s != null; s = previous.get(s)) {
                    path.add(0, s);
                    energies.add(0, best.get(s));
                }
                return new Solution(e.energy, path, energies, depth);
            }
            for (Entry next : moves(e.state, depth, Entry::new, e.energy)) {
                Long known = best.get(next.state);
                if (known == null || next.energy < known) {
                    best.put(next.state, next.energy);
                    previous.put(next.state, e.state);
                    queue.add(next);
                }
            }
        }
        throw new IllegalStateException("No solution");
    }

    interface Maker<E> {
        E make(long energy, String state);
    }

    private static <E> List<E> moves(String state, int depth, Maker<E> maker, long energy) {
        List<E> result = new ArrayList<>();
        char[] s = state.toCharArray();
        // From the hallway into the own room, if that room holds only its own kind.
        for (int h = 0; h < HALL; h++) {
            if (s[h] == '.') continue;
            int kind = s[h] - 'A', door = DOORS[kind];
            if (!clear(s, h, door)) continue;
            int slot = -1;
            boolean ok = true;
            for (int d = 0; d < depth; d++) {
                char c = s[HALL + kind * depth + d];
                if (c == '.') slot = d;
                else if (c != s[h]) ok = false;
            }
            if (!ok || slot < 0) continue;
            char[] n = s.clone();
            n[HALL + kind * depth + slot] = n[h];
            n[h] = '.';
            result.add(maker.make(energy + (long) (Math.abs(h - door) + slot + 1) * ENERGY[kind], new String(n)));
        }
        // From the top of a room into the hallway, unless the room is already done below it.
        for (int r = 0; r < 4; r++) {
            int top = -1;
            for (int d = 0; d < depth && top < 0; d++) if (s[HALL + r * depth + d] != '.') top = d;
            if (top < 0) continue;
            boolean settled = true;
            for (int d = top; d < depth; d++) if (s[HALL + r * depth + d] != 'A' + r) settled = false;
            if (settled) continue;
            char amphipod = s[HALL + r * depth + top];
            for (int h = 0; h < HALL; h++) {
                if (h == 2 || h == 4 || h == 6 || h == 8 || s[h] != '.' || !clear(s, DOORS[r], h)) continue;
                char[] n = s.clone();
                n[h] = amphipod;
                n[HALL + r * depth + top] = '.';
                result.add(maker.make(energy + (long) (Math.abs(h - DOORS[r]) + top + 1) * ENERGY[amphipod - 'A'], new String(n)));
            }
        }
        return result;
    }

    /** Whether the hallway between from (exclusive) and to (inclusive) is empty. */
    private static boolean clear(char[] s, int from, int to) {
        int step = Integer.signum(to - from);
        for (int x = from + step; x != to + step; x += step) if (s[x] != '.') return false;
        return true;
    }

    static List<String> rooms(List<String> input) {
        List<String> rooms = new ArrayList<>();
        for (String line : input.subList(2, input.size())) {
            String letters = line.replaceAll("[^A-D]", "");
            if (letters.length() == 4) rooms.add(letters);
        }
        return rooms;
    }

    Solution folded, unfolded;

    @Override
    public Object part1(List<String> input) {
        folded = solve(rooms(input));
        return folded.energy;
    }

    @Override
    public Object part2(List<String> input) {
        List<String> rooms = new ArrayList<>(rooms(input));
        rooms.add(1, "DCBA");
        rooms.add(2, "DBAC");
        unfolded = solve(rooms);
        if (Runner.drawingEnabled()) draw();
        return unfolded.energy;
    }

    private static final Color[] KINDS = {new Color(255, 191, 0), new Color(205, 127, 50), new Color(72, 209, 204), new Color(230, 90, 60)};

    /** Every burrow on the cheapest way to sort the unfolded diagram, left to right and top to bottom. */
    private void draw() {
        int cell = 18, columns = 6, depth = unfolded.depth;
        int tileW = 13 * cell, tileH = (depth + 3) * cell + 18, gap = 14;
        List<String> states = unfolded.states;
        int rows = (states.size() + columns - 1) / columns;
        BufferedImage image = Picture.canvas(columns * (tileW + gap) + gap, rows * (tileH + gap) + gap);
        Graphics2D g = Picture.graphics(image);
        for (int i = 0; i < states.size(); i++) {
            String state = states.get(i), before = i > 0 ? states.get(i - 1) : state;
            Map<Point, Character> cells = new HashMap<>();
            for (int x = 0; x < 13; x++)
                for (int y = 0; y < depth + 3; y++) cells.put(new Point(x, y), '#');
            for (int h = 0; h < HALL; h++) cells.put(new Point(h + 1, 1), state.charAt(h));
            for (int r = 0; r < 4; r++)
                for (int d = 0; d < depth; d++) cells.put(new Point(3 + 2 * r, 2 + d), state.charAt(HALL + r * depth + d));
            Map<Point, Boolean> moved = new HashMap<>();
            for (int h = 0; h < HALL; h++) if (state.charAt(h) != before.charAt(h)) moved.put(new Point(h + 1, 1), true);
            for (int r = 0; r < 4; r++)
                for (int d = 0; d < depth; d++)
                    if (state.charAt(HALL + r * depth + d) != before.charAt(HALL + r * depth + d)) moved.put(new Point(3 + 2 * r, 2 + d), true);
            GridDrawing<Character> drawing = GridDrawing.of(cells).cellSize(cell).background(Picture.NIGHT)
                    .colors(c -> c == '#' ? new Color(45, 45, 80) : new Color(22, 22, 45));
            for (char k = 'A'; k <= 'D'; k++) {
                Color color = KINDS[k - 'A'];
                drawing.painter(k, c -> {
                    c.fill(new Color(22, 22, 45));
                    c.g().setColor(color);
                    c.g().fillOval(c.x() + 1, c.y() + 1, c.size() - 2, c.size() - 2);
                    c.text(String.valueOf(c.value()), Picture.NIGHT);
                });
            }
            int left = gap + (i % columns) * (tileW + gap), top = gap + (i / columns) * (tileH + gap);
            g.drawImage(drawing.render(), left, top + 18, null);
            g.setColor(Color.WHITE);
            for (Point p : moved.keySet()) g.drawRect(left + p.x * cell, top + 18 + p.y * cell, cell - 1, cell - 1);
            Picture.text(g, (i == 0 ? "start" : "move " + i) + "  " + unfolded.energies.get(i), left, top + 13, 12, Picture.TEXT);
        }
        g.dispose();
        Picture.save(23, "Amphipod",
                "Amphipods A, B, C and D (1, 10, 100 and 1000 energy per step) must be sorted into their own side rooms, moving out to the hallway once and then straight into a room that holds only their own kind: "
                        + "what is the least energy needed for the 2-deep rooms (part 1) and for the unfolded 4-deep rooms (part 2)?",
                "The " + (states.size() - 1) + " moves of the cheapest solution of part 2, with the energy used so far; white squares mark the two spaces that changed.",
                image, folded.energy, unfolded.energy);
    }
}
