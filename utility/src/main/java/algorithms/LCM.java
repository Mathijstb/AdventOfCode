package algorithms;

import java.math.BigInteger;
import java.util.List;

public class LCM {

    public static BigInteger findLeastCommonMultiple(List<Long> numbers) {
        BigInteger result = BigInteger.ONE;
        for (Long number : numbers) {
            result = lcm(result, BigInteger.valueOf(number));
        }
        return result;
    }

    public static long gcd(long a, long b) {
        while (b != 0) {
            long t = a % b;
            a = b;
            b = t;
        }
        return Math.abs(a);
    }

    /** Least common multiple; throws on overflow. */
    public static long lcm(long a, long b) {
        return a == 0 || b == 0 ? 0 : Math.abs(Math.multiplyExact(a / gcd(a, b), b));
    }

    public static long lcm(List<Long> numbers) {
        return numbers.stream().reduce(1L, LCM::lcm);
    }

    private static BigInteger gcd(BigInteger a, BigInteger b)
    {
        if (a.equals(BigInteger.ZERO)) return b;
        return gcd(b.mod(a), a);
    }

    private static BigInteger lcm(BigInteger a, BigInteger b)
    {
        return a.multiply(b.divide(gcd(a, b)));
    }
}
