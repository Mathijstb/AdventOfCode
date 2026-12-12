package day24;

import fileUtils.FileReader;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Day24 {

    public static void main(String[] args) {
        aoc.Runner.run(Day24.class, args);
    }

    private record Hailstone(BigInteger[] position, BigInteger[] velocity) {}

    public static void execute() {
        var lines = FileReader.getFileReader().readFile("input24.csv");
        var hailstones = lines.stream().filter(line -> !line.isBlank()).map(Day24::parse).toList();
        boolean example = hailstones.size() < 10;
        var low = BigInteger.valueOf(example ? 7 : 200_000_000_000_000L);
        var high = BigInteger.valueOf(example ? 27 : 400_000_000_000_000L);
        System.out.printf("Part 1: future path crossings inside the test area: %s%n", countCrossings(hailstones, low, high));
        var rock = findRock(hailstones);
        System.out.printf("Rock position %s, velocity %s%n", Arrays.toString(Arrays.copyOfRange(rock, 0, 3)), Arrays.toString(Arrays.copyOfRange(rock, 3, 6)));
        System.out.printf("Part 2: sum of the rock's start coordinates: %s%n", rock[0].add(rock[1]).add(rock[2]));
    }

    private static Hailstone parse(String line) {
        var numbers = Arrays.stream(line.split("[,@]")).map(String::trim).map(BigInteger::new).toArray(BigInteger[]::new);
        return new Hailstone(Arrays.copyOfRange(numbers, 0, 3), Arrays.copyOfRange(numbers, 3, 6));
    }

    /** Exact: a + ta * va = b + tb * vb in x and y, solved with Cramer's rule without dividing. */
    private static int countCrossings(List<Hailstone> hailstones, BigInteger low, BigInteger high) {
        int count = 0;
        for (int i = 0; i < hailstones.size(); i++) {
            for (int j = i + 1; j < hailstones.size(); j++) {
                var a = hailstones.get(i);
                var b = hailstones.get(j);
                var det = a.velocity[0].multiply(b.velocity[1]).subtract(a.velocity[1].multiply(b.velocity[0]));
                if (det.signum() == 0) continue;
                var dx = b.position[0].subtract(a.position[0]);
                var dy = b.position[1].subtract(a.position[1]);
                var ta = dx.multiply(b.velocity[1]).subtract(dy.multiply(b.velocity[0]));
                var tb = dx.multiply(a.velocity[1]).subtract(dy.multiply(a.velocity[0]));
                if (det.signum() < 0) {
                    det = det.negate();
                    ta = ta.negate();
                    tb = tb.negate();
                }
                if (ta.signum() < 0 || tb.signum() < 0) continue;
                // crossing point times det, compared with the test area times det
                var x = a.position[0].multiply(det).add(ta.multiply(a.velocity[0]));
                var y = a.position[1].multiply(det).add(ta.multiply(a.velocity[1]));
                var lowScaled = low.multiply(det);
                var highScaled = high.multiply(det);
                if (x.compareTo(lowScaled) >= 0 && x.compareTo(highScaled) <= 0 && y.compareTo(lowScaled) >= 0 && y.compareTo(highScaled) <= 0) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * The rock (P, V) hits hailstone i when (P - p_i) x (V - v_i) = 0. The term P x V is the same for every
     * hailstone, so subtracting the equations of hailstone 0 and hailstones 1 and 2 leaves 6 linear equations.
     */
    private static BigInteger[] findRock(List<Hailstone> hailstones) {
        var first = hailstones.get(0);
        List<Fraction[]> rows = new ArrayList<>();
        for (int j = 1; j <= 2; j++) {
            var other = hailstones.get(j);
            var dv = subtract(other.velocity, first.velocity);
            var dp = subtract(other.position, first.position);
            var rhs = subtract(cross(other.position, other.velocity), cross(first.position, first.velocity));
            BigInteger zero = BigInteger.ZERO;
            rows.add(row(zero, dv[2], dv[1].negate(), zero, dp[2].negate(), dp[1], rhs[0]));
            rows.add(row(dv[2].negate(), zero, dv[0], dp[2], zero, dp[0].negate(), rhs[1]));
            rows.add(row(dv[1], dv[0].negate(), zero, dp[1].negate(), dp[0], zero, rhs[2]));
        }
        var solution = solve(rows);
        var rock = new BigInteger[6];
        for (int i = 0; i < 6; i++) {
            if (!solution[i].denominator.equals(BigInteger.ONE)) throw new IllegalStateException("No integer solution");
            rock[i] = solution[i].numerator;
        }
        verify(hailstones, rock);
        return rock;
    }

    private static void verify(List<Hailstone> hailstones, BigInteger[] rock) {
        for (var hailstone : hailstones) {
            int axis = 0;
            while (hailstone.velocity[axis].equals(rock[3 + axis])) axis++;
            var time = rock[axis].subtract(hailstone.position[axis]).divide(hailstone.velocity[axis].subtract(rock[3 + axis]));
            for (int k = 0; k < 3; k++) {
                var rockAt = rock[k].add(time.multiply(rock[3 + k]));
                var hailAt = hailstone.position[k].add(time.multiply(hailstone.velocity[k]));
                if (time.signum() < 0 || !rockAt.equals(hailAt)) throw new IllegalStateException("Rock misses a hailstone");
            }
        }
    }

    private static Fraction[] solve(List<Fraction[]> rows) {
        int n = rows.size();
        for (int column = 0; column < n; column++) {
            int pivot = column;
            while (rows.get(pivot)[column].isZero()) pivot++;
            var swap = rows.get(column);
            rows.set(column, rows.get(pivot));
            rows.set(pivot, swap);
            for (int r = 0; r < n; r++) {
                if (r == column || rows.get(r)[column].isZero()) continue;
                var factor = rows.get(r)[column].divide(rows.get(column)[column]);
                for (int c = 0; c <= n; c++) {
                    rows.get(r)[c] = rows.get(r)[c].subtract(factor.multiply(rows.get(column)[c]));
                }
            }
        }
        var solution = new Fraction[n];
        for (int i = 0; i < n; i++) solution[i] = rows.get(i)[n].divide(rows.get(i)[i]);
        return solution;
    }

    private static Fraction[] row(BigInteger... values) {
        return Arrays.stream(values).map(Fraction::of).toArray(Fraction[]::new);
    }

    private static BigInteger[] subtract(BigInteger[] a, BigInteger[] b) {
        return new BigInteger[]{a[0].subtract(b[0]), a[1].subtract(b[1]), a[2].subtract(b[2])};
    }

    private static BigInteger[] cross(BigInteger[] a, BigInteger[] b) {
        return new BigInteger[]{
                a[1].multiply(b[2]).subtract(a[2].multiply(b[1])),
                a[2].multiply(b[0]).subtract(a[0].multiply(b[2])),
                a[0].multiply(b[1]).subtract(a[1].multiply(b[0]))};
    }

    private record Fraction(BigInteger numerator, BigInteger denominator) {
        static Fraction of(BigInteger value) {
            return new Fraction(value, BigInteger.ONE);
        }

        static Fraction reduced(BigInteger numerator, BigInteger denominator) {
            if (denominator.signum() < 0) {
                numerator = numerator.negate();
                denominator = denominator.negate();
            }
            var gcd = numerator.gcd(denominator);
            return gcd.signum() == 0 ? new Fraction(numerator, denominator) : new Fraction(numerator.divide(gcd), denominator.divide(gcd));
        }

        boolean isZero() {
            return numerator.signum() == 0;
        }

        Fraction subtract(Fraction other) {
            return reduced(numerator.multiply(other.denominator).subtract(other.numerator.multiply(denominator)), denominator.multiply(other.denominator));
        }

        Fraction multiply(Fraction other) {
            return reduced(numerator.multiply(other.numerator), denominator.multiply(other.denominator));
        }

        Fraction divide(Fraction other) {
            return reduced(numerator.multiply(other.denominator), denominator.multiply(other.numerator));
        }
    }
}
