package grids;

import java.awt.Point;

/** The four grid directions with y pointing down, as in the puzzle maps. Listed clockwise from up. */
public enum Direction {
    UP(0, -1), RIGHT(1, 0), DOWN(0, 1), LEFT(-1, 0);

    public final int dx;
    public final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public Direction turnRight() {
        return values()[(ordinal() + 1) % 4];
    }

    public Direction turnLeft() {
        return values()[(ordinal() + 3) % 4];
    }

    public Direction opposite() {
        return values()[(ordinal() + 2) % 4];
    }

    /** The point {@code steps} steps from {@code point} in this direction. */
    public Point move(Point point, int steps) {
        return new Point(point.x + dx * steps, point.y + dy * steps);
    }

    public Point move(Point point) {
        return move(point, 1);
    }

    /** Parses U/D/L/R, N/E/S/W and the arrows ^ v &lt; &gt;. */
    public static Direction of(char c) {
        return switch (Character.toUpperCase(c)) {
            case 'U', 'N', '^' -> UP;
            case 'R', 'E', '>' -> RIGHT;
            case 'D', 'S', 'V' -> DOWN;
            case 'L', 'W', '<' -> LEFT;
            default -> throw new IllegalArgumentException("Not a direction: " + c);
        };
    }

    public NeighbourType toNeighbourType() {
        return NeighbourType.valueOf(name());
    }
}
