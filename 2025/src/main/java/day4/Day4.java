package day4;

import fileUtils.FileReader;
import java.util.*;

public class Day4 {

    private static final char ROLL = '@';

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input4.csv");
        char[][] grid = lines.stream().filter(s -> !s.isBlank()).map(String::toCharArray).toArray(char[][]::new);
        System.out.println("Accessible rolls: " + findAccessibleRolls(grid).size());
    }

    private static List<int[]> findAccessibleRolls(char[][] grid) {
        List<int[]> accessible = new ArrayList<>();
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                if (grid[y][x] == ROLL && countNeighbourRolls(grid, x, y) < 4) {
                    accessible.add(new int[]{x, y});
                }
            }
        }
        return accessible;
    }

    private static int countNeighbourRolls(char[][] grid, int x, int y) {
        int count = 0;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;
                int nx = x + dx, ny = y + dy;
                if (ny >= 0 && ny < grid.length && nx >= 0 && nx < grid[ny].length && grid[ny][nx] == ROLL) count++;
            }
        }
        return count;
    }
}
