package day9;

import fileUtils.FileReader;
import java.util.*;

public class Day9 {

    public static void main(String[] args) {
        aoc.Runner.run(Day9.class, args);
    }

    // Directions: 0 up, 1 right, 2 down, 3 left.
    private static final int[] DR = {-1, 0, 1, 0};
    private static final int[] DC = {0, 1, 0, -1};
    private static final String SHAPES = "|-F7LJ";
    private static final int[][] CONNECTS = {{0, 2}, {1, 3}, {2, 1}, {2, 3}, {0, 1}, {0, 3}};
    private static final int[] COST = {2, 3, 5, 7, 11, 13};

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input9.csv");
        List<String> grid = lines.stream().filter(l -> !l.isBlank()).toList();

        Board deduced = new Board(grid, false);
        deduced.propagate();
        System.out.println("Print time of deduced traces: " + deduced.printTime());

        Board loop = new Board(grid, true);
        Board solved = loop.solve();
        System.out.println("Print time of repaired loop: " + solved.printTime());
    }

    // Every edge between two neighbouring cells is unknown (0), connected (1) or not connected (-1).
    // A trace has exactly two connections, so two known connections close the others and two known
    // non-connections open the others. With 'loop' set, an edge that would close a path into a loop
    // before every trace is used is not connected, and the rest is found by trying both options.
    private static class Board {
        final int h, w, n;
        final boolean[] blocked;
        final boolean loop;
        final int traces;
        byte[] edges;
        int[] pathEnd;
        int connected;
        final Deque<Integer> queue = new ArrayDeque<>();

        Board(List<String> grid, boolean loop) {
            h = grid.size();
            w = grid.get(0).length();
            n = h * w;
            this.loop = loop;
            blocked = new boolean[n];
            edges = new byte[2 * n];
            pathEnd = new int[n];
            int count = 0;
            for (int i = 0; i < n; i++) {
                pathEnd[i] = i;
                blocked[i] = grid.get(i / w).charAt(i % w) == '#';
                if (!blocked[i]) count++;
            }
            traces = count;
            for (int i = 0; i < n; i++) {
                char ch = grid.get(i / w).charAt(i % w);
                int shape = SHAPES.indexOf(ch);
                for (int d = 0; d < 4; d++) {
                    if (blocked[i]) {
                        set(edge(i, d), -1);
                    } else if (shape >= 0) {
                        int dir = d;
                        boolean yes = Arrays.stream(CONNECTS[shape]).anyMatch(x -> x == dir);
                        if (!set(edge(i, d), yes ? 1 : -1)) throw new IllegalStateException("Inconsistent input");
                    }
                }
                queue.add(i);
            }
        }

        Board(Board other) {
            h = other.h;
            w = other.w;
            n = other.n;
            loop = other.loop;
            blocked = other.blocked;
            traces = other.traces;
            edges = other.edges.clone();
            pathEnd = other.pathEnd.clone();
            connected = other.connected;
        }

        // Edge id: right edge of cell i is i, down edge is n + i; -1 is the board border.
        int edge(int i, int d) {
            int r = i / w, c = i % w;
            return switch (d) {
                case 0 -> r > 0 ? n + i - w : -1;
                case 1 -> c < w - 1 ? i : -1;
                case 2 -> r < h - 1 ? n + i : -1;
                default -> c > 0 ? i - 1 : -1;
            };
        }

        int state(int i, int d) {
            int e = edge(i, d);
            return e < 0 ? -1 : edges[e];
        }

        int neighbour(int i, int d) {
            return (i / w + DR[d]) * w + i % w + DC[d];
        }

        boolean set(int e, int value) {
            if (e < 0) return value == -1;
            if (edges[e] == value) return true;
            if (edges[e] != 0) return false;
            edges[e] = (byte) value;
            int u = e < n ? e : e - n;
            int v = e < n ? u + 1 : u + w;
            if (value == 1) {
                if (blocked[u] || blocked[v]) return false;
                if (loop && pathEnd[u] == v && u != v) {
                    if (connected + 1 != traces) return false;
                } else if (loop) {
                    int a = pathEnd[u], b = pathEnd[v];
                    pathEnd[a] = b;
                    pathEnd[b] = a;
                    queue.add(a);
                    queue.add(b);
                }
                connected++;
            }
            queue.add(u);
            queue.add(v);
            return true;
        }

        boolean propagate() {
            while (!queue.isEmpty()) {
                int i = queue.poll();
                if (blocked[i]) continue;
                int yes = 0, no = 0;
                for (int d = 0; d < 4; d++) {
                    int s = state(i, d);
                    if (s == 1) yes++;
                    else if (s == -1) no++;
                }
                if (yes > 2 || no > 2) return false;
                for (int d = 0; d < 4; d++) {
                    if (state(i, d) != 0) continue;
                    boolean ok = true;
                    if (yes == 2) ok = set(edge(i, d), -1);
                    else if (no == 2) ok = set(edge(i, d), 1);
                    else if (loop && yes == 1 && connected + 1 < traces && neighbour(i, d) == pathEnd[i]) ok = set(edge(i, d), -1);
                    if (!ok) return false;
                }
            }
            return true;
        }

        Board solve() {
            if (!propagate()) return null;
            if (connected == traces) return this;
            int cell = -1;
            for (int i = 0; i < n && cell < 0; i++) {
                if (blocked[i]) continue;
                for (int d = 0; d < 4; d++) if (state(i, d) == 0) cell = i;
            }
            if (cell < 0) return null;
            int d = 0;
            while (state(cell, d) != 0) d++;
            for (int value : new int[]{1, -1}) {
                Board copy = new Board(this);
                if (copy.set(edge(cell, d), value)) {
                    Board result = copy.solve();
                    if (result != null) return result;
                }
            }
            return null;
        }

        long printTime() {
            long total = 0;
            for (int i = 0; i < n; i++) {
                if (blocked[i]) continue;
                int shape = shapeOf(i);
                if (shape >= 0) total += (long) COST[shape] * (1 + i / w + 1000L * (i % w));
            }
            return total;
        }

        int shapeOf(int i) {
            for (int s = 0; s < CONNECTS.length; s++) {
                if (state(i, CONNECTS[s][0]) == 1 && state(i, CONNECTS[s][1]) == 1) return s;
            }
            return -1;
        }
    }
}
