package day3;

import fileUtils.FileReader;
import java.util.*;

public class Day3 {

    public static void main(String[] args) {
        aoc.Runner.run(Day3.class, args);
    }

    private record Tree(int row, int col) {}

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input3.csv");
        List<String> grid = lines.stream().filter(s -> !s.isBlank()).toList();
        System.out.println("Grid-aligned squares: " + countSquares(grid, false));
        System.out.println("Squares at any rotation: " + countSquares(grid, true));
    }

    // Every square has exactly one edge vector (dx, dy) with dx > 0 and dy >= 0 when walked around in one direction,
    // so counting each tree with each such vector counts every square once. Grid-aligned squares only use dy = 0.
    private static long countSquares(List<String> grid, boolean rotated) {
        int size = Math.max(grid.size(), grid.stream().mapToInt(String::length).max().orElse(0));
        long squares = 0;
        for (Tree tree : trees(grid)) {
            for (int dx = 1; dx <= size; dx++) {
                for (int dy = 0; dy <= (rotated ? size : 0); dy++) {
                    int r = tree.row(), c = tree.col();
                    if (isTree(grid, r + dy, c + dx) && isTree(grid, r + dy + dx, c + dx - dy) && isTree(grid, r + dx, c - dy)) squares++;
                }
            }
        }
        return squares;
    }

    private static List<Tree> trees(List<String> grid) {
        List<Tree> trees = new ArrayList<>();
        for (int r = 0; r < grid.size(); r++) {
            for (int c = 0; c < grid.get(r).length(); c++) {
                if (grid.get(r).charAt(c) == '#') trees.add(new Tree(r, c));
            }
        }
        return trees;
    }

    private static boolean isTree(List<String> grid, int row, int col) {
        return row >= 0 && row < grid.size() && col >= 0 && col < grid.get(row).length() && grid.get(row).charAt(col) == '#';
    }
}
