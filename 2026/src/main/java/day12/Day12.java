package day12;

import aoc.Runner;
import drawUtils.DrawGrid;
import fileUtils.FileReader;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

public class Day12 {

    public static void main(String[] args) {
        aoc.Runner.run(Day12.class, args);
    }

    private static final long INF = Long.MAX_VALUE / 4;
    private static final int EXPANSIONS = 8;
    // Ports of a block: its four doorways (always in the middle of each side), plus "anywhere on the
    // left column" (S) and "anywhere on the right column" (E).
    private static final int L = 0, R = 1, T = 2, B = 3, S = 4, E = 5;

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input12.csv");
        Map<Character, Room> rooms = parse(lines);

        // Level 0 is a mundane room; a level k block is a recursive room filled with level k-1 blocks.
        // Starting from recursive room T with 8 expansions gives a level 9 block.
        Map<Character, long[][]> dist = new HashMap<>();
        rooms.forEach((name, room) -> dist.put(name, mundaneDistances(room.mundane)));
        for (int level = 1; level <= EXPANSIONS + 1; level++) {
            Map<Character, long[][]> next = new HashMap<>();
            for (Map.Entry<Character, Room> e : rooms.entrySet()) next.put(e.getKey(), compose(e.getValue().recursive, dist));
            dist.clear();
            dist.putAll(next);
        }
        System.out.println("Fewest steps through the workshop: " + dist.get('T')[S][E]);
        if (Runner.drawingEnabled()) drawUnexpandedWorkshop(rooms);
    }

    private static final Color WALL_COLOR = new Color(40, 44, 62);
    private static final Color WALL_ALT_COLOR = new Color(58, 64, 88);
    private static final Color FLOOR_COLOR = new Color(236, 226, 200);
    private static final Color ROUTE_COLOR = new Color(214, 64, 48);
    private static final Color END_COLOR = new Color(250, 190, 40);

    // The full map is far too big to draw, so draw the workshop without recursive expansions
    // (room T's diagram deployed in mundane mode) with its shortest route from left to right.
    private static void drawUnexpandedWorkshop(Map<Character, Room> rooms) {
        List<String> names = rooms.get('T').recursive;
        int m = rooms.get('T').mundane.size(), size = names.size() * m;
        boolean[][] open = new boolean[size][size];
        for (int r = 0; r < size; r++)
            for (int c = 0; c < size; c++)
                open[r][c] = rooms.get(names.get(r / m).charAt(c / m)).mundane.get(r % m).charAt(c % m) == '.';

        int[][] previous = new int[size][size];
        for (int[] row : previous) Arrays.fill(row, -2);
        Deque<Integer> queue = new ArrayDeque<>();
        for (int r = 0; r < size; r++) if (open[r][0]) { previous[r][0] = -1; queue.add(r * size); }
        int end = -1;
        while (!queue.isEmpty() && end < 0) {
            int cell = queue.poll(), r = cell / size, c = cell % size;
            if (c == size - 1) { end = cell; break; }
            for (int[] mv : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int nr = r + mv[0], nc = c + mv[1];
                if (nr < 0 || nc < 0 || nr >= size || nc >= size || !open[nr][nc] || previous[nr][nc] != -2) continue;
                previous[nr][nc] = cell;
                queue.add(nr * size + nc);
            }
        }

        Map<Point, Color> colors = new HashMap<>();
        for (int r = 0; r < size; r++)
            for (int c = 0; c < size; c++)
                colors.put(new Point(c, r), open[r][c] ? FLOOR_COLOR : ((r / m + c / m) % 2 == 0 ? WALL_COLOR : WALL_ALT_COLOR));
        int steps = 0;
        for (int cell = end; cell >= 0; cell = previous[cell / size][cell % size], steps++)
            colors.put(new Point(cell % size, cell / size), ROUTE_COLOR);
        colors.put(new Point(end % size, end / size), END_COLOR);

        Map<Color, Consumer<DrawGrid.DrawParameters>> paintMap = new HashMap<>();
        for (Color color : List.of(WALL_COLOR, WALL_ALT_COLOR, FLOOR_COLOR, ROUTE_COLOR, END_COLOR)) {
            paintMap.put(color, dp -> {
                dp.g2d().setColor(color);
                dp.g2d().fillRect(dp.drawPoint().x, dp.drawPoint().y, dp.blockSize(), dp.blockSize());
            });
        }
        String fileName = System.getProperty("aoc.image", "images/2026-day12-workshop.png");
        DrawGrid.saveImage(fileName, Color.class, colors, WALL_COLOR, paintMap, 3);
        System.out.println("Unexpanded workshop (" + size + "x" + size + ", " + (steps - 1) + " steps) drawn to " + fileName);
    }

    private static Map<Character, Room> parse(List<String> lines) {
        Map<Character, Room> rooms = new LinkedHashMap<>();
        int i = 0;
        while (i < lines.size()) {
            String line = lines.get(i++);
            if (!line.startsWith("Room \"")) continue;
            char name = line.charAt(6);
            while (lines.get(i).isBlank()) i++;
            List<String> recursive = new ArrayList<>();
            while (i < lines.size() && !lines.get(i).isBlank()) recursive.add(lines.get(i++));
            while (lines.get(i).isBlank()) i++;
            List<String> mundane = new ArrayList<>();
            while (i < lines.size() && !lines.get(i).isBlank()) mundane.add(lines.get(i++));
            rooms.put(name, new Room(recursive, mundane));
        }
        return rooms;
    }

    private static long[][] mundaneDistances(List<String> grid) {
        int m = grid.size(), mid = m / 2;
        int[][] doors = {{mid, 0}, {mid, m - 1}, {0, mid}, {m - 1, mid}};
        List<int[]> left = new ArrayList<>();
        for (int r = 0; r < m; r++) if (grid.get(r).charAt(0) == '.') left.add(new int[]{r, 0});

        long[][] result = new long[6][];
        for (int d = 0; d < 4; d++) result[d] = bfs(grid, List.of(doors[d]), doors);
        result[S] = bfs(grid, left, doors);
        result[E] = new long[6];
        for (int p = 0; p < 6; p++) result[E][p] = result[p][E];
        result[E][E] = 0;
        return result;
    }

    private static long[] bfs(List<String> grid, List<int[]> sources, int[][] doors) {
        int m = grid.size();
        long[][] d = new long[m][m];
        for (long[] row : d) Arrays.fill(row, INF);
        Deque<int[]> queue = new ArrayDeque<>();
        for (int[] s : sources) {
            d[s[0]][s[1]] = 0;
            queue.add(s);
        }
        int[][] moves = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty()) {
            int[] p = queue.poll();
            for (int[] mv : moves) {
                int r = p[0] + mv[0], c = p[1] + mv[1];
                if (r < 0 || c < 0 || r >= m || c >= m || grid.get(r).charAt(c) != '.' || d[r][c] != INF) continue;
                d[r][c] = d[p[0]][p[1]] + 1;
                queue.add(new int[]{r, c});
            }
        }
        long[] result = new long[6];
        for (int i = 0; i < 4; i++) result[i] = d[doors[i][0]][doors[i][1]];
        result[S] = INF;
        result[E] = INF;
        for (int r = 0; r < m; r++) {
            if (grid.get(r).charAt(0) == '.') result[S] = Math.min(result[S], d[r][0]);
            if (grid.get(r).charAt(m - 1) == '.') result[E] = Math.min(result[E], d[r][m - 1]);
        }
        return result;
    }

    // Build the port distances of a recursive room from the port distances of its sub-blocks:
    // a graph whose nodes are the doorways of all sub-blocks plus S and E.
    private static long[][] compose(List<String> grid, Map<Character, long[][]> sub) {
        int n = grid.size(), mid = n / 2, size = n * n * 4 + 2, s = size - 2, e = size - 1;
        List<List<long[]>> adj = new ArrayList<>();
        for (int i = 0; i < size; i++) adj.add(new ArrayList<>());
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                long[][] d = sub.get(grid.get(r).charAt(c));
                for (int a = 0; a < 4; a++) for (int b = a + 1; b < 4; b++) addEdge(adj, node(n, r, c, a), node(n, r, c, b), d[a][b]);
                if (c + 1 < n) addEdge(adj, node(n, r, c, R), node(n, r, c + 1, L), 1);
                if (r + 1 < n) addEdge(adj, node(n, r, c, B), node(n, r + 1, c, T), 1);
                if (c == 0) for (int a = 0; a < 4; a++) addEdge(adj, s, node(n, r, c, a), d[S][a]);
                if (c == n - 1) for (int a = 0; a < 4; a++) addEdge(adj, node(n, r, c, a), e, d[a][E]);
                if (n == 1) addEdge(adj, s, e, d[S][E]);
            }
        }
        int[] ports = {node(n, mid, 0, L), node(n, mid, n - 1, R), node(n, 0, mid, T), node(n, n - 1, mid, B), s, e};
        long[][] result = new long[6][6];
        for (int p = 0; p < 5; p++) {
            long[] d = dijkstra(adj, ports[p]);
            for (int q = 0; q < 6; q++) result[p][q] = d[ports[q]];
        }
        for (int q = 0; q < 5; q++) result[E][q] = result[q][E];
        result[E][E] = 0;
        return result;
    }

    private static int node(int n, int r, int c, int door) {
        return (r * n + c) * 4 + door;
    }

    private static void addEdge(List<List<long[]>> adj, int a, int b, long w) {
        if (w >= INF) return;
        adj.get(a).add(new long[]{b, w});
        adj.get(b).add(new long[]{a, w});
    }

    private static long[] dijkstra(List<List<long[]>> adj, int source) {
        long[] d = new long[adj.size()];
        Arrays.fill(d, INF);
        d[source] = 0;
        PriorityQueue<long[]> pq = new PriorityQueue<>(Comparator.comparingLong(x -> x[0]));
        pq.add(new long[]{0, source});
        while (!pq.isEmpty()) {
            long[] cur = pq.poll();
            int u = (int) cur[1];
            if (cur[0] > d[u]) continue;
            for (long[] edge : adj.get(u)) {
                int v = (int) edge[0];
                long nd = cur[0] + edge[1];
                if (nd < d[v]) {
                    d[v] = nd;
                    pq.add(new long[]{nd, v});
                }
            }
        }
        return d;
    }

    private record Room(List<String> recursive, List<String> mundane) {
    }
}
