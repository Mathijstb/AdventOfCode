package day11;

import fileUtils.FileReader;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day11 {

    public static void main(String[] args) {
        aoc.Runner.run(Day11.class, args);
    }

    private static final Pattern INSTRUCTION =
            Pattern.compile("acc = (?:acc \\+ (-?\\d+)|(-?\\d+) - acc)(?: if acc ([<>]) (-?\\d+))?");
    private static final long ITEM = 2026;

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input11.csv");
        List<Instruction> program = lines.stream().filter(l -> !l.isBlank()).map(Instruction::parse).toList();

        long location = ITEM;
        for (Instruction instruction : program) location = instruction.apply(location);
        System.out.println("Location of item " + ITEM + ": " + location);
        System.out.println("Locations producing item " + ITEM + ": " + countPreimage(program, ITEM));
    }

    // Walk the program backwards, keeping the set of accumulator values (as disjoint intervals)
    // that still end up at the target. Every instruction is a bijection on the values it runs on,
    // so the preimage is (values it skips) plus (inverse image restricted to values it runs on).
    private static long countPreimage(List<Instruction> program, long target) {
        List<long[]> set = List.of(new long[]{target, target});
        for (int i = program.size() - 1; i >= 0; i--) {
            Instruction ins = program.get(i);
            List<long[]> next = new ArrayList<>();
            for (long[] iv : set) {
                long[] skipped = ins.skipRange();
                if (skipped != null) addIntersection(next, iv, skipped);
                long[] inverse = ins.add ? new long[]{iv[0] - ins.x, iv[1] - ins.x} : new long[]{ins.x - iv[1], ins.x - iv[0]};
                addIntersection(next, inverse, ins.runRange());
            }
            set = merge(next);
        }
        return set.stream().mapToLong(iv -> iv[1] - iv[0] + 1).sum();
    }

    private static void addIntersection(List<long[]> out, long[] a, long[] b) {
        long lo = Math.max(a[0], b[0]), hi = Math.min(a[1], b[1]);
        if (lo <= hi) out.add(new long[]{lo, hi});
    }

    private static List<long[]> merge(List<long[]> intervals) {
        intervals.sort(Comparator.comparingLong(iv -> iv[0]));
        List<long[]> merged = new ArrayList<>();
        for (long[] iv : intervals) {
            long[] last = merged.isEmpty() ? null : merged.get(merged.size() - 1);
            if (last != null && iv[0] <= last[1] + 1) last[1] = Math.max(last[1], iv[1]);
            else merged.add(iv.clone());
        }
        return merged;
    }

    private record Instruction(boolean add, long x, char cmp, long y) {

        static Instruction parse(String line) {
            Matcher m = INSTRUCTION.matcher(line.trim());
            if (!m.matches()) throw new IllegalArgumentException(line);
            boolean add = m.group(1) != null;
            long x = Long.parseLong(add ? m.group(1) : m.group(2));
            return m.group(3) == null
                    ? new Instruction(add, x, ' ', 0)
                    : new Instruction(add, x, m.group(3).charAt(0), Long.parseLong(m.group(4)));
        }

        boolean runs(long acc) {
            return cmp == ' ' || (cmp == '<' ? acc < y : acc > y);
        }

        long apply(long acc) {
            return !runs(acc) ? acc : add ? acc + x : x - acc;
        }

        long[] runRange() {
            return switch (cmp) {
                case '<' -> new long[]{Long.MIN_VALUE / 4, y - 1};
                case '>' -> new long[]{y + 1, Long.MAX_VALUE / 4};
                default -> new long[]{Long.MIN_VALUE / 4, Long.MAX_VALUE / 4};
            };
        }

        long[] skipRange() {
            return switch (cmp) {
                case '<' -> new long[]{y, Long.MAX_VALUE / 4};
                case '>' -> new long[]{Long.MIN_VALUE / 4, y};
                default -> null;
            };
        }
    }
}
