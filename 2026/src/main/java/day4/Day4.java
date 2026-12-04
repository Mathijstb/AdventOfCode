package day4;

import fileUtils.FileReader;
import java.util.*;

public class Day4 {

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input4.csv");
        List<String> barcodes = lines.stream().map(String::trim).filter(s -> !s.isEmpty()).toList();
        System.out.println("Instructions per barcode: " + barcodes.stream().mapToLong(Day4::shortestPeriod).sum());
        System.out.println("Instructions for the joined barcode: " + shortestPeriod(String.join("", barcodes)));
    }

    // The instructions repeat with period p, so every position i must match instruction i % p:
    // p works when the known colors within each residue class mod p all agree.
    private static int shortestPeriod(String barcode) {
        for (int p = 1; p < barcode.length(); p++) {
            if (fits(barcode, p)) return p;
        }
        return barcode.length();
    }

    private static boolean fits(String barcode, int period) {
        for (int r = 0; r < period; r++) {
            char color = '?';
            for (int i = r; i < barcode.length(); i += period) {
                char c = barcode.charAt(i);
                if (c == '?') continue;
                if (color == '?') color = c;
                else if (color != c) return false;
            }
        }
        return true;
    }
}
