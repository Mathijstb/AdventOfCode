package day9;

import fileUtils.FileReader;
import java.util.*;

public class Day9 {

    private record Tile(long x, long y) {}

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input9.csv");
        List<Tile> redTiles = lines.stream().filter(s -> !s.isBlank()).map(line -> {
            var parts = line.split(",");
            return new Tile(Long.parseLong(parts[0]), Long.parseLong(parts[1]));
        }).toList();
        System.out.println("Largest rectangle: " + largestRectangle(redTiles));
    }

    private static long area(Tile a, Tile b) {
        return (Math.abs(a.x() - b.x()) + 1) * (Math.abs(a.y() - b.y()) + 1);
    }

    private static long largestRectangle(List<Tile> redTiles) {
        long largest = 0;
        for (int i = 0; i < redTiles.size(); i++) {
            for (int j = i + 1; j < redTiles.size(); j++) {
                largest = Math.max(largest, area(redTiles.get(i), redTiles.get(j)));
            }
        }
        return largest;
    }
}
