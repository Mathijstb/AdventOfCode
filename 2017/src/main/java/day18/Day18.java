package day18;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Duet: a small assembly language with snd and rcv; as sound (part 1) and as messages between two programs (part 2). */
public class Day18 implements Day {

    public static void main(String[] args) {
        Runner.run(Day18.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        String[][] code = parse(input);
        Map<String, Long> reg = new HashMap<>();
        long sound = 0;
        for (int pc = 0; pc >= 0 && pc < code.length; pc++) {
            String[] in = code[pc];
            switch (in[0]) {
                case "snd" -> sound = value(reg, in[1]);
                case "rcv" -> {
                    if (value(reg, in[1]) != 0) return sound;
                }
                case "jgz" -> {
                    if (value(reg, in[1]) > 0) pc += (int) value(reg, in[2]) - 1;
                }
                default -> arithmetic(reg, in);
            }
        }
        throw new IllegalStateException("No sound recovered");
    }

    @Override
    public Object part2(List<String> input) {
        String[][] code = parse(input);
        Program p0 = new Program(code, 0), p1 = new Program(code, 1);
        p0.partner = p1;
        p1.partner = p0;
        while (p0.run() | p1.run()) {
            // keep going while either program makes progress
        }
        if (Runner.drawingEnabled()) draw(p0.sent, p1.sent, (Long) part1(input), p1.sent.size());
        return p1.sent.size();
    }

    /** One of the two programs of part 2, with its own registers and a queue of received values. */
    private static final class Program {
        final String[][] code;
        final Map<String, Long> reg = new HashMap<>();
        final Deque<Long> queue = new ArrayDeque<>();
        final List<Long> sent = new ArrayList<>();
        Program partner;
        int pc;

        Program(String[][] code, long id) {
            this.code = code;
            reg.put("p", id);
        }

        /** Runs until it waits for a value or ends; returns whether it executed anything. */
        boolean run() {
            boolean progress = false;
            while (pc >= 0 && pc < code.length) {
                String[] in = code[pc];
                switch (in[0]) {
                    case "snd" -> {
                        long v = value(reg, in[1]);
                        sent.add(v);
                        partner.queue.add(v);
                    }
                    case "rcv" -> {
                        if (queue.isEmpty()) return progress;
                        reg.put(in[1], queue.poll());
                    }
                    case "jgz" -> {
                        if (value(reg, in[1]) > 0) pc += (int) value(reg, in[2]) - 1;
                    }
                    default -> arithmetic(reg, in);
                }
                pc++;
                progress = true;
            }
            return progress;
        }
    }

    private static String[][] parse(List<String> input) {
        return input.stream().filter(s -> !s.isBlank()).map(s -> s.trim().split("\\s+")).toArray(String[][]::new);
    }

    private static long value(Map<String, Long> reg, String operand) {
        return Character.isLetter(operand.charAt(0)) ? reg.getOrDefault(operand, 0L) : Long.parseLong(operand);
    }

    private static void arithmetic(Map<String, Long> reg, String[] in) {
        long a = reg.getOrDefault(in[1], 0L), b = value(reg, in[2]);
        reg.put(in[1], switch (in[0]) {
            case "set" -> b;
            case "add" -> a + b;
            case "mul" -> a * b;
            case "mod" -> Math.floorMod(a, b);
            default -> throw new IllegalArgumentException(in[0]);
        });
    }

    /**
     * The messages as rows of one pass each, alternating program 0 and program 1: the program turns out to be a
     * bubble sort, so the colours sort themselves from top to bottom.
     */
    private static void draw(List<Long> sent0, List<Long> sent1, long part1, int part2) {
        if (!Runner.drawingEnabled()) return;
        int pass = 127;
        List<List<Long>> rows = new ArrayList<>();
        for (int k = 0; k * pass < Math.max(sent0.size(), sent1.size()); k++) {
            for (List<Long> sent : List.of(sent0, sent1)) {
                if (k * pass < sent.size()) rows.add(sent.subList(k * pass, Math.min(sent.size(), (k + 1) * pass)));
            }
        }
        long max = sent0.stream().mapToLong(Long::longValue).max().orElse(1);
        int cell = 9, rowH = 7, pad = 20;
        BufferedImage image = Picture.canvas(pass * cell + 2 * pad, rows.size() * rowH + 2 * pad);
        Graphics2D g = Picture.graphics(image);
        for (int r = 0; r < rows.size(); r++) {
            List<Long> row = rows.get(r);
            for (int i = 0; i < row.size(); i++) {
                g.setColor(Picture.heat((double) row.get(i) / max));
                g.fillRect(pad + i * cell, pad + r * rowH, cell - 1, rowH - 1);
            }
        }
        g.dispose();
        Picture.save(18, "Duet",
                "Run an assembly program with snd/rcv: as sound, what is the last frequency played when a rcv first fires (part 1); and as two copies sending values to each other until both wait forever, how many values does program 1 send (part 2)?",
                "Each row is one pass of " + pass + " values sent by program 0 or 1 in turn (colour = value): the two programs bubble-sort the numbers between them until a pass finds nothing to swap.",
                image, part1, part2);
    }
}
