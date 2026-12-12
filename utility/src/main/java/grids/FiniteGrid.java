package grids;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class FiniteGrid<T> {

    public static <T> FiniteGrid<T> initializeGrid(int width, int height, T defaultValue) {
        var result = new FiniteGrid<T>();
        for (int y = 0; y < height; y++) {
            List<T> row = IntStream.range(0, width).mapToObj(x -> defaultValue).collect(Collectors.toList());
            result.addRow(row);
        }
        return result;
    }

    /** One cell per character of each line, converted with {@code converter}. */
    public static <T> FiniteGrid<T> fromLines(List<String> lines, Function<Character, T> converter) {
        var result = new FiniteGrid<T>();
        for (String line : lines) {
            List<T> row = new ArrayList<>(line.length());
            for (int x = 0; x < line.length(); x++) row.add(converter.apply(line.charAt(x)));
            result.addRow(row);
        }
        return result;
    }

    /** One cell per character of each line. */
    public static FiniteGrid<Character> fromLines(List<String> lines) {
        return fromLines(lines, c -> c);
    }

    private final List<List<T>> points = new ArrayList<>();

    public int getWidth() {
        return points.getFirst().size();
    }

    public int getHeight() {
        return points.size();
    }

    public Map<Point, T> getPointMap() {
        return getAllPoints().stream().collect(Collectors.toMap(p -> p, this::getValue));
    }

    public FiniteGrid<T> copy() {
        var result = new FiniteGrid<T>();
        points.forEach(row -> result.addRow(new ArrayList<>(row)));
        return result;
    }

    public void addRow(List<T> row) {
        assert points.isEmpty() || getWidth() == row.size();
        points.add(row);
    }

    public void insertRow(int index, List<T> row) {
        assert points.isEmpty() || getWidth() == row.size();
        points.add(index, row);
    }

    public void addColumn(List<T> column) {
        assert points.isEmpty() || getHeight() == column.size();
        for (int y = 0; y < points.size(); y++) {
            var row = points.get(y);
            row.add(column.get(y));
        }
    }

    public void insertColumn(int index, List<T> column) {
        assert points.isEmpty() || getHeight() == column.size();
        for (int y = 0; y < points.size(); y++) {
            var row = points.get(y);
            row.add(index, column.get(y));
        }
    }

    public void draw(Function<T, String> toStringFunction) {
        System.out.print(toString(toStringFunction));
    }

    /** The grid as text, one line per row. */
    public String toString(Function<T, String> toStringFunction) {
        StringBuilder result = new StringBuilder();
        for (List<T> row : points) {
            for (T value : row) result.append(toStringFunction.apply(value));
            result.append('\n');
        }
        return result.toString();
    }

    /** The first point (row by row) holding {@code value}. */
    public Optional<Point> find(T value) {
        for (int y = 0; y < getHeight(); y++) {
            List<T> row = points.get(y);
            for (int x = 0; x < row.size(); x++) if (Objects.equals(row.get(x), value)) return Optional.of(new Point(x, y));
        }
        return Optional.empty();
    }

    public T getValue(Point point) {
        return points.get(point.y).get(point.x);
    }

    public void setValue(Point point, T value) {
        points.get(point.y).set(point.x, value);
    }

    public void updateValue(Point point, Function<T, T> updateFunction) {
        setValue(point, updateFunction.apply(getValue(point)));
    }

    /** All points, row by row. */
    public List<Point> getAllPoints() {
        return getPoints(value -> true);
    }

    /** The points whose value matches, row by row. */
    public List<Point> getPoints(Predicate<T> predicate) {
        List<Point> result = new ArrayList<>();
        for (int y = 0; y < getHeight(); y++) {
            List<T> row = points.get(y);
            for (int x = 0; x < row.size(); x++) if (predicate.test(row.get(x))) result.add(new Point(x, y));
        }
        return result;
    }

    public List<Point> getRowPoints(int y) {
        return IntStream.range(0, getWidth()).mapToObj(x -> new Point(x, y)).toList();
    }

    public List<Point> getColPoints(int x) {
        return IntStream.range(0, getHeight()).mapToObj(y -> new Point(x, y)).toList();
    }

    public List<T> getRow(int y) {
        return points.get(y);
    }

    public List<T> getCol(int x) {
        return points.stream().map(row -> row.get(x)).toList();
    }

    private static final int[][] NEIGHBOUR_DIFFS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {-1, -1}, {1, -1}, {-1, 1}, {1, 1}};

    /** Neighbours inside the grid: left, right, up, down, then (optionally) the four diagonals. */
    public List<Point> getNeighbours(Point point, boolean includeDiagonals) {
        int count = includeDiagonals ? 8 : 4, width = getWidth(), height = getHeight();
        List<Point> neighbours = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int x = point.x + NEIGHBOUR_DIFFS[i][0], y = point.y + NEIGHBOUR_DIFFS[i][1];
            if (x >= 0 && y >= 0 && x < width && y < height) neighbours.add(new Point(x, y));
        }
        return neighbours;
    }

    public List<Point> getNeighbours(Point point, boolean includeDiagonals, Predicate<T> predicate) {
        return getNeighbours(point, includeDiagonals).stream().filter(p -> predicate.test(getValue(p))).toList();
    }

    public List<T> getNeighbourValues(Point point, boolean includeDiagonals) {
        List<Point> neighbours = getNeighbours(point, includeDiagonals);
        return neighbours.stream().map(n -> points.get(n.y).get(n.x)).collect(Collectors.toList());
    }

    public Optional<Point> getPoint(Point p) {
        return containsPoint(p) ? Optional.of(p) : Optional.empty();
    }

    public boolean containsPoint(Point p) {
        return p.x >= 0 && p.y >= 0 && p.y < getHeight() && p.x < getWidth();
    }

    public Optional<Point> getNeighbour(Point point, NeighbourType type) {
        return switch (type) {
            case UP -> getPoint(new Point(point.x, point.y - 1));
            case DOWN -> getPoint(new Point(point.x, point.y + 1));
            case LEFT -> getPoint(new Point(point.x - 1, point.y));
            case RIGHT -> getPoint(new Point(point.x + 1, point.y));
        };
    }

    /** All points from the neighbour in this direction up to the edge of the grid, nearest first. */
    public List<Point> getAllNeighboursInDirection(Point point, NeighbourType type) {
        var result = new ArrayList<Point>();
        for (var next = getNeighbour(point, type); next.isPresent(); next = getNeighbour(next.get(), type)) {
            result.add(next.get());
        }
        return result;
    }
}
