package day24;

import aoc.Day;
import aoc.Runner;
import drawing.Picture;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Arithmetic Logic Unit: MONAD is 14 blocks of 18 instructions, one per digit, that differ only in three numbers.
 * Seven blocks push {@code digit + c} onto a base-26 stack held in z; the other seven pop and only avoid pushing
 * again when {@code digit == popped + b}. z ends at 0 exactly when every pop matches, which pairs the digits up.
 */
public class Day24 implements Day {

    public static void main(String[] args) {
        Runner.run(Day24.class, args);
    }

    /** The three numbers of a block: {@code div z} (1 pushes, 26 pops), {@code add x} and {@code add y}. */
    record Block(int div, int b, int c) {
    }

    /** Digit {@code later} must equal digit {@code earlier} plus {@code offset}. */
    record Pair(int earlier, int later, int offset) {
    }

    static List<Block> blocks(List<String> program) {
        List<Block> blocks = new ArrayList<>();
        for (int i = 0; i < program.size(); i += 18)
            blocks.add(new Block(arg(program.get(i + 4)), arg(program.get(i + 5)), arg(program.get(i + 15))));
        return blocks;
    }

    private static int arg(String line) {
        return Integer.parseInt(line.substring(line.lastIndexOf(' ') + 1));
    }

    static List<Pair> pairs(List<Block> blocks) {
        List<Pair> pairs = new ArrayList<>();
        Deque<Integer> stack = new ArrayDeque<>();
        for (int i = 0; i < blocks.size(); i++) {
            if (blocks.get(i).div == 1) stack.push(i);
            else {
                int earlier = stack.pop();
                pairs.add(new Pair(earlier, i, blocks.get(earlier).c + blocks.get(i).b));
            }
        }
        return pairs;
    }

    /** The largest or smallest digits that satisfy every pair. */
    static long modelNumber(List<Pair> pairs, boolean largest) {
        int[] digits = new int[14];
        for (Pair p : pairs) {
            int earlier = largest ? Math.min(9, 9 - p.offset) : Math.max(1, 1 - p.offset);
            digits[p.earlier] = earlier;
            digits[p.later] = earlier + p.offset;
        }
        long number = 0;
        for (int d : digits) number = number * 10 + d;
        return number;
    }

    /** Runs an ALU program on the digits of a number and returns the registers w, x, y, z. */
    static long[] run(List<String> program, String inputs) {
        long[] reg = new long[4];
        int next = 0;
        for (String line : program) {
            String[] p = line.split(" ");
            int a = p[1].charAt(0) - 'w';
            long b = p.length < 3 ? 0 : Character.isLetter(p[2].charAt(0)) ? reg[p[2].charAt(0) - 'w'] : Long.parseLong(p[2]);
            switch (p[0]) {
                case "inp" -> reg[a] = inputs.charAt(next++) - '0';
                case "add" -> reg[a] += b;
                case "mul" -> reg[a] *= b;
                case "div" -> reg[a] /= b;
                case "mod" -> reg[a] %= b;
                case "eql" -> reg[a] = reg[a] == b ? 1 : 0;
                default -> throw new IllegalArgumentException(line);
            }
        }
        return reg;
    }

    private List<String> program;
    private List<Pair> pairs;

    private long checked(long number) {
        if (run(program, String.valueOf(number))[3] != 0) throw new IllegalStateException(number + " is not accepted by MONAD");
        return number;
    }

    @Override
    public Object part1(List<String> input) {
        program = input.stream().filter(s -> !s.isBlank()).toList();
        pairs = pairs(blocks(program));
        return checked(modelNumber(pairs, true));
    }

    @Override
    public Object part2(List<String> input) {
        long smallest = checked(modelNumber(pairs, false));
        if (Runner.drawingEnabled()) draw(modelNumber(pairs, true), smallest);
        return smallest;
    }

    /** The digit pairs as arcs over both model numbers, and the base-26 stack in z after every digit of the largest one. */
    private void draw(long largest, long smallest) {
        int cell = 64, left = 40, width = 14 * cell + 2 * left;
        List<Block> blocks = blocks(program);
        String big = String.valueOf(largest), small = String.valueOf(smallest);
        int rowBig = 250, rowSmall = rowBig + cell + 20, stackTop = rowSmall + cell + 60, unit = 34;
        List<List<Integer>> stacks = new ArrayList<>();
        int levels = 1;
        for (int i = 0; i < 14; i++) {
            long z = run(program.subList(0, 18 * (i + 1)), big.substring(0, i + 1))[3];
            List<Integer> stack = new ArrayList<>();
            for (long rest = z; rest > 0; rest /= 26) stack.add(0, (int) (rest % 26));
            stacks.add(stack);
            levels = Math.max(levels, stack.size());
        }
        BufferedImage image = Picture.canvas(width, stackTop + levels * unit + 60);
        Graphics2D g = Picture.graphics(image);
        for (Pair p : pairs) {
            double x1 = left + p.earlier * cell + cell / 2.0, x2 = left + p.later * cell + cell / 2.0, h = (x2 - x1) * 0.9;
            g.setColor(Picture.alpha(Picture.GREEN, 200));
            g.setStroke(new BasicStroke(2f));
            g.draw(new Arc2D.Double(x1, rowBig - 10 - h / 2, x2 - x1, h, 0, 180, Arc2D.OPEN));
            String label = (p.offset >= 0 ? "+" : "") + p.offset;
            Picture.centeredText(g, label, (x1 + x2) / 2, rowBig - 18 - h / 2, 14, Picture.GREEN);
        }
        for (int i = 0; i < 14; i++) {
            int x = left + i * cell;
            boolean push = blocks.get(i).div == 1;
            g.setColor(push ? new Color(40, 40, 80) : new Color(70, 35, 50));
            g.fillRect(x + 4, rowBig, cell - 8, cell - 8);
            g.fillRect(x + 4, rowSmall, cell - 8, cell - 8);
            Picture.centeredText(g, String.valueOf(big.charAt(i)), x + cell / 2.0 - 2, rowBig + cell / 2.0 - 4, 30, Picture.GOLD);
            Picture.centeredText(g, String.valueOf(small.charAt(i)), x + cell / 2.0 - 2, rowSmall + cell / 2.0 - 4, 30, Picture.SILVER);
            Picture.centeredText(g, push ? "push" : "pop", x + cell / 2.0 - 2, rowBig - 12, 11, Picture.TEXT);
        }
        Picture.text(g, "largest", 4, rowBig + cell + 6, 11, Picture.GOLD);
        Picture.text(g, "smallest", 4, rowSmall + cell + 6, 11, Picture.SILVER);
        for (int i = 0; i < 14; i++) {
            List<Integer> stack = stacks.get(i);
            int x = left + i * cell;
            for (int depth = 0; depth < stack.size(); depth++) {
                int y = stackTop + (levels - 1) * unit - depth * unit, value = stack.get(depth);
                g.setColor(Picture.heat(value / 25.0));
                g.fillRect(x + 8, y, cell - 16, unit - 4);
                Picture.centeredText(g, String.valueOf(value), x + cell / 2.0, y + unit / 2.0 - 2, 13, Picture.NIGHT);
            }
        }
        Picture.text(g, "z as a base-26 stack after each digit of the largest number (top = last pushed), empty at the end", left, stackTop + levels * unit + 20, 13, Picture.TEXT);
        g.dispose();
        Picture.save(24, "Arithmetic Logic Unit",
                "MONAD, a program of " + program.size() + " ALU instructions, accepts a 14-digit model number (digits 1-9) when it leaves 0 in register z: what is the largest (part 1) and the smallest (part 2) accepted model number?",
                "The program is 14 nearly identical blocks: 7 push digit + c onto a base-26 stack in z, 7 pop it and push again unless the digit equals popped + b. "
                        + "Arcs pair each push with its pop: the later digit must be the earlier digit plus the number on the arc.",
                image, largest, smallest);
    }
}
