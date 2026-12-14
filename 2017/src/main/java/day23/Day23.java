package day23;

import aoc.Day;
import aoc.Runner;

import drawing.Picture;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/** Coprocessor Conflagration: a small assembly program (set, sub, mul, jnz) on registers a to h. */
public class Day23 implements Day {

    public static void main(String[] args) {
        Runner.run(Day23.class, args);
    }

    @Override
    public Object part1(List<String> input) {
        return new Cpu(input).run(0, Long.MAX_VALUE).muls;
    }

    /**
     * With a = 1 the program counts, for b = start, start + step, ..., end, the b for which some d * e == b with
     * 2 <= d, e < b: the composite numbers. The setup (the first 8 instructions) is run to find start and end; the step
     * is the constant of the "sub b" just before the final jump.
     */
    @Override
    public Object part2(List<String> input) {
        Cpu cpu = new Cpu(input).run(1, 8);
        long start = cpu.reg[1], end = cpu.reg[2];
        String[] stepIns = cpu.program[cpu.program.length - 2];
        long step = -Long.parseLong(stepIns[2]);
        int composites = 0;
        List<Long> candidates = new ArrayList<>();
        for (long b = start; b <= end; b += step) {
            candidates.add(b);
            if (!isPrime(b)) composites++;
        }
        draw(cpu.program, candidates, (Long) part1(input), composites);
        return composites;
    }

    static boolean isPrime(long n) {
        if (n < 2) return false;
        for (long k = 2; k * k <= n; k++) if (n % k == 0) return false;
        return true;
    }

    static final class Cpu {
        final String[][] program;
        final long[] reg = new long[8];
        int pc;
        long muls, steps;

        Cpu(List<String> input) {
            program = input.stream().filter(l -> !l.isBlank()).map(l -> l.trim().split(" ")).toArray(String[][]::new);
        }

        long value(String operand) {
            char c = operand.charAt(0);
            return c >= 'a' && c <= 'h' ? reg[c - 'a'] : Long.parseLong(operand);
        }

        /** Run with register a set, until the program ends or stopAt instructions have run. */
        Cpu run(long a, long stopAt) {
            reg[0] = a;
            while (pc >= 0 && pc < program.length && steps < stopAt) {
                String[] ins = program[pc];
                int x = ins[1].charAt(0) - 'a';
                steps++;
                switch (ins[0]) {
                    case "set" -> reg[x] = value(ins[2]);
                    case "sub" -> reg[x] -= value(ins[2]);
                    case "mul" -> {
                        reg[x] *= value(ins[2]);
                        muls++;
                    }
                    case "jnz" -> {
                        if (value(ins[1]) != 0) {
                            pc += (int) value(ins[2]);
                            continue;
                        }
                    }
                    default -> throw new IllegalStateException(String.join(" ", ins));
                }
                pc++;
            }
            return this;
        }
    }

    /** The program with what each part of it does, and every candidate b, composite or prime. */
    private static void draw(String[][] program, List<Long> candidates, long muls, int composites) {
        if (!Runner.drawingEnabled()) return;
        int line = 22, codeW = 560, cols = 33, cell = 26, pad = 24;
        int rows = (candidates.size() + cols - 1) / cols;
        int width = codeW + cols * cell + 2 * pad, height = Math.max(program.length * line + 60, rows * cell + 60) + pad;
        BufferedImage image = Picture.canvas(width, height);
        Graphics2D g = Picture.graphics(image);
        String[] notes = new String[program.length];
        notes[0] = "b = 67, c = b";
        notes[2] = "if a != 0:";
        notes[4] = "  b = b*100 + 100000";
        notes[6] = "  c = b + 17000";
        notes[8] = "loop: f = 1";
        notes[9] = "  for d in 2..b-1:";
        notes[10] = "    for e in 2..b-1:";
        notes[11] = "      if d*e == b: f = 0";
        notes[24] = "  if f == 0: h += 1";
        notes[26] = "  if b == c: stop";
        notes[30] = "  b += 17";
        for (int i = 0; i < program.length; i++) {
            double y = pad + 30 + i * line;
            boolean inner = i >= 10 && i <= 19, middle = i >= 9 && i <= 23;
            Color colour = inner ? Picture.GOLD : middle ? new Color(255, 170, 60) : i < 8 ? Picture.SILVER : Picture.TEXT;
            Picture.text(g, String.format("%2d  %s", i, String.join(" ", program[i])), pad, y, 14, colour);
            if (notes[i] != null) Picture.text(g, notes[i], pad + 230, y, 14, Picture.GREEN);
        }
        Picture.text(g, "inner loops (gold/orange) run about b^2 times per b", pad, pad + 30 + program.length * line + 10, 13, Picture.TEXT);
        int x0 = codeW + pad, y0 = pad + 30;
        Picture.text(g, "b = " + candidates.get(0) + ", +17, ..., " + candidates.get(candidates.size() - 1) + ": composite (gold) or prime", x0, pad + 6, 14, Picture.TEXT);
        for (int i = 0; i < candidates.size(); i++) {
            int x = x0 + (i % cols) * cell, y = y0 + (i / cols) * cell;
            boolean prime = isPrime(candidates.get(i));
            g.setColor(prime ? new Color(40, 40, 72) : Picture.GOLD);
            g.fillRect(x, y, cell - 3, cell - 3);
            if (prime) {
                g.setColor(Picture.GREEN);
                g.drawRect(x, y, cell - 4, cell - 4);
            }
        }
        g.dispose();
        Picture.save(23, "Coprocessor Conflagration",
                "An assembly program (set, sub, mul, jnz on registers a-h) must be run: how many times does it execute mul with a = 0 (part 1), and what is register h at the end with a = 1, which is too slow to run and turns out to count the composite numbers among 1001 values of b (part 2)?",
                "Left: the program and what it does. Right: the 1001 values of b, gold when composite (h counts these), outlined when prime.",
                image, muls, composites);
    }
}
