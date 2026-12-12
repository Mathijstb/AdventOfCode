package utility;

import algorithms.Bfs;
import algorithms.ChineseRemainder;
import algorithms.Dijkstra;
import algorithms.LCM;
import aoc.Letters;
import aoc.Parse;
import drawUtils.GridDrawing;
import grids.Direction;
import grids.FiniteGrid;
import grids.InfiniteGrid;
import org.junit.Test;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class UtilityTest {

    private static final List<String> MAZE = List.of(
            "#########",
            "#S..#...#",
            "#.#.#.#.#",
            "#.#...#E#",
            "#########");

    @Test
    public void lettersReadsTheSixPixelFont() {
        List<String> drawing = List.of(
                "####.###...##..###..#..#.####..##..#..#.",
                "#....#..#.#..#.#..#.#..#.#....#..#.#..#.",
                "###..#..#.#....#..#.####.###..#....####.",
                "#....###..#.##.###..#..#.#....#.##.#..#.",
                "#....#....#..#.#....#..#.#....#..#.#..#.",
                "#....#.....###.#....#..#.#.....###.#..#.");
        assertEquals("FPGPHFGH", Letters.read(drawing));
        assertEquals("FPGPHFGH\n", Letters.readAll("noise\n" + String.join("\n", drawing) + "\nmore noise"));
    }

    @Test
    public void lettersSplitsTouchingLetters() {
        List<String> drawing = List.of(
                "#...#####",
                "#...##...",
                ".#.#.###.",
                "..#..#...",
                "..#..#...",
                "..#..#...");
        assertEquals("YF", Letters.read(drawing));
    }

    @Test
    public void parseFindsSignedNumbers() {
        assertEquals(List.of(-3L, 12L, 7L), Parse.longs("x=-3, y=12 (7)"));
        assertArrayEquals(new int[]{1, 2, 3}, Parse.digits("1a2b3"));
    }

    @Test
    public void bfsAndDijkstraFindTheShortestPath() {
        FiniteGrid<Character> grid = FiniteGrid.fromLines(MAZE);
        Point start = grid.find('S').orElseThrow();
        Point end = grid.find('E').orElseThrow();
        var open = (java.util.function.Function<Point, List<Point>>) p -> grid.getNeighbours(p, false, c -> c != '#');
        assertEquals(12, Bfs.steps(start, end::equals, open).orElseThrow());
        assertEquals(12, (int) Bfs.distances(start, open).get(end));
        var result = Dijkstra.calculateMinimalPath(start, end::equals, p -> 1L, open);
        assertEquals(12, result.cost());
        assertEquals(13, result.path().size());
        assertEquals(0, Dijkstra.calculateMinimalPath(start, start::equals, p -> 1L, open).cost());
    }

    @Test
    public void dijkstraMaximalPathReturnsThePositiveLength() {
        // a DAG: 0 -> 1 -> 3 and 0 -> 2 -> 3 where the path through 2 is longer
        var edges = List.of(List.of(1, 2), List.of(3), List.of(3), List.<Integer>of());
        var result = Dijkstra.calculateMaximalPath(0, n -> n == 3, n -> n == 2 ? 5L : 1L, edges::get);
        assertEquals(6, result.cost());
        assertEquals(List.of(0, 2, 3), result.path());
    }

    @Test
    public void chineseRemainderDoesNotOverflow() {
        assertEquals(23, ChineseRemainder.execute(List.of(3, 5, 7), List.of(2, 3, 2)));
        // moduli whose product (about 3.3e17) overflows int and whose partial sums overflow long
        List<Integer> moduli = List.of(1_000_003, 999_983, 333_331);
        long x = 123_456_789_012_345L;
        List<Integer> remainders = moduli.stream().map(m -> (int) (x % m)).toList();
        assertEquals(x, ChineseRemainder.execute(moduli, remainders));
    }

    @Test
    public void lcmAndGcd() {
        assertEquals(6, LCM.gcd(54, 24));
        assertEquals(36, LCM.lcm(12, 18));
        assertEquals(60, LCM.lcm(List.of(3L, 4L, 5L)));
    }

    @Test
    public void directionsTurnAndMove() {
        assertEquals(Direction.RIGHT, Direction.UP.turnRight());
        assertEquals(Direction.LEFT, Direction.UP.turnLeft());
        assertEquals(Direction.DOWN, Direction.UP.opposite());
        assertEquals(new Point(2, 5), Direction.DOWN.move(new Point(2, 3), 2));
        assertEquals(Direction.LEFT, Direction.of('<'));
    }

    @Test
    public void finiteGridHelpers() {
        FiniteGrid<Character> grid = FiniteGrid.fromLines(List.of("ab", "cd"));
        assertEquals("ab\ncd\n", grid.toString(String::valueOf));
        assertEquals(List.of(new Point(1, 0), new Point(0, 1)), grid.getNeighbours(new Point(0, 0), false));
        assertEquals(3, grid.getNeighbours(new Point(0, 0), true).size());
        assertEquals(4, grid.getAllPoints().size());
    }

    @Test
    public void infiniteGridDrawsRowsInOrder() {
        InfiniteGrid<Character> grid = new InfiniteGrid<>();
        grid.setValue(new Point(-1, 0), '#');
        grid.setValue(new Point(1, 1), '#');
        assertEquals("#..\n..#\n", grid.toString(String::valueOf, "."));
        assertEquals(new ArrayList<>(List.of()), new ArrayList<>(grid.getNeighbours(new Point(5, 5), true)));
    }

    @Test
    public void gridDrawingRendersEveryCell() {
        BufferedImage image = GridDrawing.ofLines(List.of("#.", ".#"))
                .colors(c -> c == '#' ? Color.RED : Color.BLUE).cellSize(3).render();
        assertEquals(6, image.getWidth());
        assertEquals(Color.RED.getRGB(), image.getRGB(0, 0));
        assertEquals(Color.BLUE.getRGB(), image.getRGB(4, 1));
    }
}
