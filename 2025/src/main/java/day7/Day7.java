package day7;

import fileUtils.FileReader;
import java.util.*;

public class Day7 {

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input7.csv").stream().filter(s -> !s.isBlank()).toList();
        System.out.println("Beam splits: " + countSplits(lines));
    }

    private static int countSplits(List<String> lines) {
        Set<Integer> beams = new HashSet<>(List.of(lines.getFirst().indexOf('S')));
        int splits = 0;
        for (String line : lines.subList(1, lines.size())) {
            Set<Integer> next = new HashSet<>();
            for (int x : beams) {
                if (line.charAt(x) == '^') {
                    splits++;
                    if (x > 0) next.add(x - 1);
                    if (x < line.length() - 1) next.add(x + 1);
                } else {
                    next.add(x);
                }
            }
            beams = next;
        }
        return splits;
    }
}
