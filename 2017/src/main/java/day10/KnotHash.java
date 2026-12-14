package day10;

import java.nio.charset.StandardCharsets;

/** The knot hash of 2017 day 10, also used on day 14. */
public final class KnotHash {

    private static final int[] SUFFIX = {17, 31, 73, 47, 23};

    private KnotHash() {
    }

    /** Ties the knots of the lengths into the list for the given number of rounds; returns the list. */
    public static int[] knot(int size, int[] lengths, int rounds) {
        int[] list = new int[size];
        for (int i = 0; i < size; i++) list[i] = i;
        int position = 0, skip = 0;
        for (int round = 0; round < rounds; round++) {
            for (int length : lengths) {
                for (int i = 0; i < length / 2; i++) {
                    int a = (position + i) % size, b = (position + length - 1 - i) % size;
                    int t = list[a];
                    list[a] = list[b];
                    list[b] = t;
                }
                position = (position + length + skip++) % size;
            }
        }
        return list;
    }

    /** The 16 bytes of the knot hash of a text. */
    public static int[] dense(String text) {
        byte[] bytes = text.getBytes(StandardCharsets.US_ASCII);
        int[] lengths = new int[bytes.length + SUFFIX.length];
        for (int i = 0; i < bytes.length; i++) lengths[i] = bytes[i];
        System.arraycopy(SUFFIX, 0, lengths, bytes.length, SUFFIX.length);
        int[] sparse = knot(256, lengths, 64);
        int[] dense = new int[16];
        for (int i = 0; i < 256; i++) dense[i / 16] ^= sparse[i];
        return dense;
    }

    /** The knot hash of a text as 32 hexadecimal digits. */
    public static String hex(String text) {
        StringBuilder sb = new StringBuilder();
        for (int b : dense(text)) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
