package day23;

import algorithms.Dijkstra;
import aoc.Runner;
import com.google.common.primitives.Chars;
import drawUtils.DrawGrid;
import fileUtils.FileReader;
import grids.FiniteGrid;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

public class Day23 {

    public static void main(String[] args) {
        aoc.Runner.run(Day23.class, args);
    }

    public static void execute() {
        var lines = FileReader.getFileReader().readFile("input23.csv");
        var grid = getGrid(lines);
        var result = findLongestPath(grid);
        System.out.println();
        result.path().forEach(pointAndFacing -> {
            if (grid.getValue(pointAndFacing.point()).equals(PointType.PATH)) {
                grid.setValue(pointAndFacing.point(), PointType.ROUTE);
            }
        });
        grid.draw(p -> String.valueOf(p.character));
        System.out.printf("Maximal path length: %s%n", (result.path().size() - 1));

        //part 2
        System.out.println();
        var grid2 = getGrid(lines);
        var start = new Point(grid2.getRowPoints(0).stream()
                .filter(point -> grid2.getValue(point).equals(PointType.PATH))
                .findFirst().orElseThrow());
        var finish = new Point(grid2.getRowPoints(grid2.getHeight() - 1).stream()
                .filter(point -> grid2.getValue(point).equals(PointType.PATH))
                .toList().getLast());
        var maxLength = findLongestPathWithoutRevisiting(grid2, start, finish);
        System.out.println("Longest path without revisiting: " + maxLength);
    }

    /**
     * Walking cell by cell explodes on the real input, so first compress the maze into a graph of junctions
     * (cells with more than two open neighbours, plus start and finish) with the corridor lengths between them,
     * then search the longest simple path through that small graph.
     */
    public static int findLongestPathWithoutRevisiting(FiniteGrid<PointType> grid, Point start, Point finish) {
        List<Point> junctions = new ArrayList<>();
        for (int y = 0; y < grid.getHeight(); y++) {
            for (Point point : grid.getRowPoints(y)) {
                if (!isOpen(grid, point)) continue;
                if (point.equals(start) || point.equals(finish) || openNeighbours(grid, point).size() > 2) {
                    junctions.add(point);
                }
            }
        }
        Map<Point, Integer> index = new HashMap<>();
        junctions.forEach(junction -> index.put(junction, index.size()));
        List<List<Corridor>> corridors = new ArrayList<>();
        for (Point junction : junctions) {
            List<Corridor> edges = new ArrayList<>();
            for (Point next : openNeighbours(grid, junction)) {
                Point previous = junction;
                Point current = next;
                List<Point> cells = new ArrayList<>(List.of(next));
                while (!index.containsKey(current)) {
                    Point from = previous;
                    var forward = openNeighbours(grid, current).stream().filter(p -> !p.equals(from)).toList();
                    if (forward.isEmpty()) break;
                    previous = current;
                    current = forward.getFirst();
                    cells.add(current);
                }
                if (index.containsKey(current)) edges.add(new Corridor(index.get(current), cells));
            }
            corridors.add(edges);
        }
        var search = new LongestSearch(corridors, index.get(finish), junctions.size());
        search.run(index.get(start), 0);
        if (Runner.drawingEnabled()) drawRoute(grid, start, search.bestRoute, junctions);
        return search.bestLength;
    }

    private record Corridor(int to, List<Point> cells) {}

    private static class LongestSearch {
        private final List<List<Corridor>> corridors;
        private final int finish;
        private final boolean[] visited;
        private final Deque<Corridor> route = new ArrayDeque<>();
        private int bestLength = -1;
        private List<Corridor> bestRoute = List.of();

        LongestSearch(List<List<Corridor>> corridors, int finish, int size) {
            this.corridors = corridors;
            this.finish = finish;
            this.visited = new boolean[size];
        }

        void run(int current, int length) {
            if (current == finish) {
                if (length > bestLength) {
                    bestLength = length;
                    bestRoute = new ArrayList<>(route);
                }
                return;
            }
            visited[current] = true;
            for (Corridor corridor : corridors.get(current)) {
                if (visited[corridor.to()]) continue;
                route.addLast(corridor);
                run(corridor.to(), length + corridor.cells().size());
                route.removeLast();
            }
            visited[current] = false;
        }
    }

    private static void drawRoute(FiniteGrid<PointType> grid, Point start, List<Corridor> route, List<Point> junctions) {
        Map<Point, Color> colors = new HashMap<>();
        for (int y = 0; y < grid.getHeight(); y++) {
            for (Point point : grid.getRowPoints(y)) {
                colors.put(point, isOpen(grid, point) ? PATH_COLOR : FOREST_COLOR);
            }
        }
        colors.put(start, ROUTE_COLOR);
        route.forEach(corridor -> corridor.cells().forEach(cell -> colors.put(cell, ROUTE_COLOR)));
        junctions.forEach(junction -> colors.put(junction, JUNCTION_COLOR));
        Map<Color, Consumer<DrawGrid.DrawParameters>> paintMap = new HashMap<>();
        for (Color color : List.of(FOREST_COLOR, PATH_COLOR, ROUTE_COLOR, JUNCTION_COLOR)) {
            paintMap.put(color, dp -> {
                dp.g2d().setColor(color);
                dp.g2d().fillRect(dp.drawPoint().x, dp.drawPoint().y, dp.blockSize(), dp.blockSize());
            });
        }
        String fileName = System.getProperty("aoc.image", "images/2023-day23-longest-hike.png");
        DrawGrid.saveImage(fileName, Color.class, colors, FOREST_COLOR, paintMap, 6);
        System.out.println("Longest hike drawn to " + fileName);
    }

    private static final Color FOREST_COLOR = new Color(34, 85, 51);
    private static final Color PATH_COLOR = new Color(222, 205, 160);
    private static final Color ROUTE_COLOR = new Color(214, 64, 48);
    private static final Color JUNCTION_COLOR = new Color(250, 190, 40);

    private static boolean isOpen(FiniteGrid<PointType> grid, Point point) {
        return !grid.getValue(point).equals(PointType.FOREST);
    }

    private static List<Point> openNeighbours(FiniteGrid<PointType> grid, Point point) {
        return grid.getNeighbours(point, false, pointType -> !pointType.equals(PointType.FOREST));
    }

    private static Dijkstra.PathResult<PointAndFacing> findLongestPath(FiniteGrid<PointType> grid) {
        var start = new PointAndFacing(grid.getRowPoints(0).stream()
                .filter(point -> grid.getValue(point).equals(PointType.PATH))
                .findFirst().orElseThrow(),
                Facing.SOUTH);
        var finish = new PointAndFacing(grid.getRowPoints(grid.getHeight() - 1).stream()
                .filter(point -> grid.getValue(point).equals(PointType.PATH))
                .findFirst().orElseThrow(),
                Facing.SOUTH);
        return Dijkstra.calculateMaximalPath(
                start,
                pointAndFacing -> pointAndFacing.point().equals(finish.point()),
                pointAndFacing -> 1L,
                pointAndFacing -> getNeighbours(grid, pointAndFacing));
    }

    private static List<PointAndFacing> getNeighbours(FiniteGrid<PointType> grid, PointAndFacing pointAndFacing) {
        var point = pointAndFacing.point();
        var facing = pointAndFacing.facing();
        var neighbours = grid.getNeighbours(point, false, pointType -> !pointType.equals(PointType.FOREST));
        var result = new ArrayList<PointAndFacing>();
        var north = new Point(point.x, point.y - 1);
        var east = new Point(point.x + 1, point.y);
        var south = new Point(point.x, point.y + 1);
        var west = new Point(point.x - 1, point.y);
        if (facing != Facing.SOUTH && neighbours.contains(north) && grid.getValue(north) != PointType.SLOPE_DOWN) result.add(new PointAndFacing(north, Facing.NORTH));
        if (facing != Facing.WEST && neighbours.contains(east) && grid.getValue(east) != PointType.SLOPE_LEFT) result.add(new PointAndFacing(east, Facing.EAST));
        if (facing != Facing.NORTH && neighbours.contains(south) && grid.getValue(south) != PointType.SLOPE_UP) result.add(new PointAndFacing(south, Facing.SOUTH));
        if (facing != Facing.EAST && neighbours.contains(west) && grid.getValue(west) != PointType.SLOPE_RIGHT) result.add(new PointAndFacing(west, Facing.WEST));
        return result;
    }

    private static FiniteGrid<PointType> getGrid(List<String> lines) {
        var grid = new FiniteGrid<PointType>();
        lines.forEach(line -> grid.addRow(new ArrayList<>(Chars.asList(line.toCharArray()).stream().map(PointType::of).toList())));
        grid.draw(p -> String.valueOf(p.character));
        return grid;
    }

}
