package day25;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The Halting Problem: run a Turing machine from its blueprint and count the ones on the tape. */
public class Day25 implements Day {

    public static void main(String[] args) {
        Runner.run(Day25.class, args);
    }

    /** For a value 0 or 1 under the cursor: the value to write, the move (-1 or +1) and the next state. */
    record Rule(int write, int move, char next) {
    }

    record Blueprint(char start, long steps, Map<Character, Rule[]> states) {
    }

    @Override
    public Object part1(List<String> input) {
        Blueprint blueprint = parse(input);
        Machine machine = new Machine(blueprint, null);
        machine.run();
        if (Runner.drawingEnabled()) draw(blueprint, machine);
        return machine.ones;
    }

    static Blueprint parse(List<String> input) {
        char start = 0, state = 0;
        long steps = 0;
        int value = 0;
        Map<Character, Rule[]> states = new HashMap<>();
        int write = 0, move = 0;
        for (String raw : input) {
            String line = raw.trim();
            String last = line.isEmpty() ? "" : line.substring(0, line.length() - 1);
            if (line.startsWith("Begin in state")) start = last.charAt(last.length() - 1);
            else if (line.startsWith("Perform")) steps = Long.parseLong(line.replaceAll("\\D", ""));
            else if (line.startsWith("In state")) {
                state = last.charAt(last.length() - 1);
                states.put(state, new Rule[2]);
            } else if (line.startsWith("If the current value is")) value = last.charAt(last.length() - 1) - '0';
            else if (line.startsWith("- Write the value")) write = last.charAt(last.length() - 1) - '0';
            else if (line.startsWith("- Move")) move = line.contains("right") ? 1 : -1;
            else if (line.startsWith("- Continue with state"))
                states.get(state)[value] = new Rule(write, move, last.charAt(last.length() - 1));
        }
        return new Blueprint(start, steps, states);
    }

    /** The machine on a tape that grows on demand; with a sampler it hands over the tape every so many steps. */
    static final class Machine {
        final Blueprint blueprint;
        final Sampler sampler;
        byte[] tape = new byte[1 << 16];
        int offset = tape.length / 2, cursor, min, max;
        long ones;

        interface Sampler {
            void sample(long step, Machine machine);
        }

        Machine(Blueprint blueprint, Sampler sampler) {
            this.blueprint = blueprint;
            this.sampler = sampler;
        }

        int at(int position) {
            int i = position + offset;
            return i >= 0 && i < tape.length ? tape[i] : 0;
        }

        void run() {
            char state = blueprint.start;
            for (long step = 0; step < blueprint.steps; step++) {
                if (sampler != null) sampler.sample(step, this);
                int i = cursor + offset;
                if (i < 0 || i >= tape.length) {
                    byte[] bigger = new byte[tape.length * 2];
                    System.arraycopy(tape, 0, bigger, tape.length / 2, tape.length);
                    offset += tape.length / 2;
                    tape = bigger;
                    i = cursor + offset;
                }
                Rule rule = blueprint.states.get(state)[tape[i]];
                ones += rule.write - tape[i];
                tape[i] = (byte) rule.write;
                cursor += rule.move;
                min = Math.min(min, cursor);
                max = Math.max(max, cursor);
                state = rule.next;
            }
        }
    }

    /** A space-time diagram: one row of the tape per sample, time going down, with the cursor's track. */
    private static void draw(Blueprint blueprint, Machine done) {
        int rows = 700, min = done.min, width = done.max - done.min + 1;
        int cols = Math.min(width, 1400), scale = (width + cols - 1) / cols;
        cols = (width + scale - 1) / scale;
        long every = Math.max(1, blueprint.steps / rows);
        BufferedImage image = Picture.canvas(cols, rows);
        int[] cursorAt = new int[rows];
        int finalCols = cols;
        Machine machine = new Machine(blueprint, (step, m) -> {
            if (step % every != 0 || step / every >= rows) return;
            int row = (int) (step / every);
            for (int c = 0; c < finalCols; c++) {
                int on = 0;
                for (int k = 0; k < scale; k++) on += m.at(min + c * scale + k);
                if (on > 0) {
                    double f = (double) on / scale;
                    image.setRGB(c, row, new Color((int) (15 + f * 240), (int) (15 + f * 240), (int) (35 + f * 67)).getRGB());
                }
            }
            cursorAt[row] = (m.cursor - min) / scale;
        });
        machine.run();
        Graphics2D g = Picture.graphics(image);
        for (int row = 0; row < rows; row += 3) Picture.dot(g, cursorAt[row], row, 2.2, new Color(255, 80, 80));
        g.dispose();
        Picture.save(25, "The Halting Problem",
                "A Turing machine with " + blueprint.states.size() + " states (A-" + (char) ('A' + blueprint.states.size() - 1) + ") runs " + String.format(Locale.ROOT, "%,d", blueprint.steps) + " steps on an endless tape of zeros, each state saying what to write, which way to move and which state comes next for a 0 or a 1 under the cursor: how many 1s are on the tape at the end (part 1; day 25 has no part 2)?",
                "Space-time diagram: each row is the tape (" + width + " cells from position " + min + ", " + scale + " cell(s) per pixel) at a moment, time going down over all steps; gold = 1s, red dots show where the cursor is.",
                image, done.ones);
    }
}
