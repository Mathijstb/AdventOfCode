package day7;

import fileUtils.FileReader;
import java.math.BigInteger;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day7 {

    public static void main(String[] args) {
        aoc.Runner.run(Day7.class, args);
    }

    private static final Pattern AT = Pattern.compile("([A-Z]+) is at (-?\\d+),(-?\\d+)");
    private static final Pattern FROM = Pattern.compile("([A-Z]+) is ([+-]\\d+),([+-]\\d+) from ([A-Z]+)");
    private static final Pattern BETWEEN = Pattern.compile("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)");

    // Every instruction is a linear equation: sum(coefficient * location) = (x, y).
    private record Equation(Map<String, BigInteger> terms, BigInteger x, BigInteger y) {
    }

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input7.csv");
        List<Equation> equations = parse(lines);
        System.out.println("Coordinates of the SHOVEL: " + format(followInstructions(equations).get("SHOVEL")));
        System.out.println("Coordinates of the X: " + format(solve(equations).get("X")));
    }

    private static List<Equation> parse(List<String> lines) {
        List<Equation> equations = new ArrayList<>();
        for (String line : lines) {
            if (line.isBlank()) continue;
            Map<String, BigInteger> terms = new HashMap<>();
            Matcher m;
            if ((m = AT.matcher(line)).matches()) {
                terms.put(m.group(1), BigInteger.ONE);
                equations.add(new Equation(terms, new BigInteger(m.group(2)), new BigInteger(m.group(3))));
            } else if ((m = FROM.matcher(line)).matches()) {
                terms.put(m.group(1), BigInteger.ONE);
                terms.merge(m.group(4), BigInteger.ONE.negate(), BigInteger::add);
                equations.add(new Equation(terms, new BigInteger(m.group(2).replace("+", "")), new BigInteger(m.group(3).replace("+", ""))));
            } else if ((m = BETWEEN.matcher(line)).matches()) {
                terms.put(m.group(1), BigInteger.TWO);
                terms.merge(m.group(2), BigInteger.ONE.negate(), BigInteger::add);
                terms.merge(m.group(3), BigInteger.ONE.negate(), BigInteger::add);
                equations.add(new Equation(terms, BigInteger.ZERO, BigInteger.ZERO));
            } else {
                throw new IllegalArgumentException("Unknown instruction: " + line);
            }
            equations.getLast().terms().values().removeIf(c -> c.signum() == 0);
        }
        return equations;
    }

    // Part 1: follow the instructions forwards, resolving a location once everything it refers to is known.
    private static Map<String, double[]> followInstructions(List<Equation> equations) {
        Map<String, double[]> known = new HashMap<>();
        boolean changed = true;
        while (changed) {
            changed = false;
            for (Equation e : equations) {
                String target = e.terms().entrySet().stream().filter(t -> t.getValue().signum() > 0).findFirst().orElseThrow().getKey();
                if (known.containsKey(target)) continue;
                double x = e.x().doubleValue(), y = e.y().doubleValue();
                boolean resolvable = true;
                for (Map.Entry<String, BigInteger> t : e.terms().entrySet()) {
                    if (t.getKey().equals(target)) continue;
                    double[] p = known.get(t.getKey());
                    if (p == null) {
                        resolvable = false;
                        break;
                    }
                    x -= t.getValue().doubleValue() * p[0];
                    y -= t.getValue().doubleValue() * p[1];
                }
                if (resolvable) {
                    double c = e.terms().get(target).doubleValue();
                    known.put(target, new double[]{x / c, y / c});
                    changed = true;
                }
            }
        }
        return known;
    }

    // Part 2: use all instructions as a linear system (also backwards) and reduce it with exact Gauss-Jordan
    // elimination. A location is determined when its pivot row contains no other unknown.
    private static Map<String, double[]> solve(List<Equation> equations) {
        Map<String, Equation> pivots = new LinkedHashMap<>();
        for (Equation equation : equations) {
            Equation row = equation;
            Optional<String> reducible;
            while ((reducible = row.terms().keySet().stream().filter(pivots::containsKey).findFirst()).isPresent()) {
                row = eliminate(row, pivots.get(reducible.get()), reducible.get());
            }
            if (row.terms().isEmpty()) {
                if (row.x().signum() != 0 || row.y().signum() != 0) throw new IllegalStateException("Contradicting instructions");
                continue;
            }
            String pivot = row.terms().keySet().iterator().next();
            for (Map.Entry<String, Equation> other : pivots.entrySet()) {
                if (other.getValue().terms().containsKey(pivot)) other.setValue(eliminate(other.getValue(), row, pivot));
            }
            pivots.put(pivot, row);
        }
        Map<String, double[]> solved = new HashMap<>();
        pivots.forEach((name, row) -> {
            if (row.terms().size() == 1) {
                double c = row.terms().get(name).doubleValue();
                solved.put(name, new double[]{row.x().doubleValue() / c, row.y().doubleValue() / c});
            }
        });
        return solved;
    }

    // Returns row * c(pivot row) - pivot row * c(row), which no longer contains the variable.
    private static Equation eliminate(Equation row, Equation pivotRow, String variable) {
        BigInteger a = pivotRow.terms().get(variable), b = row.terms().get(variable);
        Map<String, BigInteger> terms = new LinkedHashMap<>();
        row.terms().forEach((k, v) -> terms.put(k, v.multiply(a)));
        pivotRow.terms().forEach((k, v) -> terms.merge(k, v.multiply(b).negate(), BigInteger::add));
        terms.values().removeIf(c -> c.signum() == 0);
        BigInteger x = row.x().multiply(a).subtract(pivotRow.x().multiply(b));
        BigInteger y = row.y().multiply(a).subtract(pivotRow.y().multiply(b));
        BigInteger gcd = terms.values().stream().reduce(x.gcd(y), BigInteger::gcd);
        if (gcd.compareTo(BigInteger.ONE) > 0) {
            terms.replaceAll((k, v) -> v.divide(gcd));
            x = x.divide(gcd);
            y = y.divide(gcd);
        }
        return new Equation(terms, x, y);
    }

    private static String format(double[] p) {
        if (p == null) return "unknown";
        return (p[0] == Math.rint(p[0]) ? String.valueOf((long) p[0]) : String.valueOf(p[0])) + ","
                + (p[1] == Math.rint(p[1]) ? String.valueOf((long) p[1]) : String.valueOf(p[1]));
    }
}
