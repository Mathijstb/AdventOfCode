package day22;

import fileUtils.FileReader;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Day22 {

    public static void main(String[] args) {
        aoc.Runner.run(Day22.class, args);
    }

    private enum Type {
        REVERSE,
        CUT,
        DEAL
    }

    private record Instruction(Type type, long value) {}

    /** Card at position x moves to position (a * x + b) mod size. */
    private record Linear(BigInteger a, BigInteger b, BigInteger size) {

        static Linear identity(long size) {
            return new Linear(BigInteger.ONE, BigInteger.ZERO, BigInteger.valueOf(size));
        }

        /** First this, then next. */
        Linear then(Linear next) {
            return new Linear(next.a.multiply(a).mod(size), next.a.multiply(b).add(next.b).mod(size), size);
        }

        Linear repeat(long times) {
            Linear result = identity(size.longValueExact());
            Linear square = this;
            for (long remaining = times; remaining > 0; remaining >>= 1) {
                if ((remaining & 1) == 1) result = result.then(square);
                square = square.then(square);
            }
            return result;
        }

        long apply(long position) {
            return a.multiply(BigInteger.valueOf(position)).add(b).mod(size).longValueExact();
        }

        /** The position a card came from: x = (y - b) / a, using that the deck size is prime. */
        long applyInverse(long position) {
            return BigInteger.valueOf(position).subtract(b).multiply(a.modInverse(size)).mod(size).longValueExact();
        }
    }

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input22.csv");
        List<Instruction> instructions = readInstructions(lines);

        long smallDeck = 10007;
        long position = shuffle(instructions, smallDeck).apply(2019);
        long simulated = simulate(instructions, smallDeck).indexOf(2019L);
        if (position != simulated) throw new IllegalStateException("Formula and simulation disagree");
        System.out.printf("Part 1: position of card 2019: %s%n", position);

        long bigDeck = 119_315_717_514_047L;
        long shuffles = 101_741_582_076_661L;
        long card = shuffle(instructions, bigDeck).repeat(shuffles).applyInverse(2020);
        System.out.printf("Part 2: card that ends up in position 2020: %s%n", card);
    }

    private static Linear shuffle(List<Instruction> instructions, long size) {
        Linear result = Linear.identity(size);
        BigInteger n = BigInteger.valueOf(size);
        for (Instruction instruction : instructions) {
            BigInteger value = BigInteger.valueOf(instruction.value());
            Linear step = switch (instruction.type()) {
                case REVERSE -> new Linear(BigInteger.ONE.negate().mod(n), n.subtract(BigInteger.ONE), n);
                case CUT -> new Linear(BigInteger.ONE, value.negate().mod(n), n);
                case DEAL -> new Linear(value.mod(n), BigInteger.ZERO, n);
            };
            result = result.then(step);
        }
        return result;
    }

    /** Shuffles a real deck card by card, as an independent check of the formula. */
    private static List<Long> simulate(List<Instruction> instructions, long size) {
        List<Long> cards = new ArrayList<>();
        for (long i = 0; i < size; i++) cards.add(i);
        for (Instruction instruction : instructions) {
            switch (instruction.type()) {
                case REVERSE -> Collections.reverse(cards);
                case CUT -> Collections.rotate(cards, (int) -instruction.value());
                case DEAL -> {
                    Long[] dealt = new Long[cards.size()];
                    for (int i = 0; i < cards.size(); i++) {
                        dealt[(int) ((long) i * instruction.value() % cards.size())] = cards.get(i);
                    }
                    cards = new ArrayList<>(List.of(dealt));
                }
            }
        }
        return cards;
    }

    private static List<Instruction> readInstructions(List<String> lines) {
        return lines.stream().filter(line -> !line.isBlank()).map(line -> {
            if (line.equals("deal into new stack")) {
                return new Instruction(Type.REVERSE, 0);
            }
            else if (line.startsWith("cut ")) {
                return new Instruction(Type.CUT, Long.parseLong(line.substring("cut ".length())));
            }
            else if (line.startsWith("deal with increment ")) {
                return new Instruction(Type.DEAL, Long.parseLong(line.substring("deal with increment ".length())));
            }
            else
                throw new IllegalStateException("can not read line: " + line);
        }).toList();
    }
}
