package day10;

import fileUtils.FileReader;
import java.util.*;

public class Day10 {

    public static void main(String[] args) {
        aoc.Runner.run(Day10.class, args);
    }

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input10.csv");
        List<List<String>> regions = new ArrayList<>();
        List<String> current = new ArrayList<>();
        for (String line : lines) {
            if (line.isBlank()) {
                if (!current.isEmpty()) regions.add(current);
                current = new ArrayList<>();
            } else {
                current.add(line);
            }
        }
        if (!current.isEmpty()) regions.add(current);

        long single = 1, broadcast = 1;
        for (List<String> grid : regions) {
            Region region = new Region(grid);
            single *= region.singleInstructions();
            broadcast *= region.broadcastInstructions();
        }
        System.out.println("Product of instructions per robot: " + single);
        System.out.println("Product of broadcast instructions: " + broadcast);
    }

    private static class Region {
        final int h, w;
        final boolean[] open;
        final List<Integer> robots = new ArrayList<>();
        final List<Integer> shelters = new ArrayList<>();
        final int[] steps;

        Region(List<String> grid) {
            h = grid.size();
            w = grid.get(0).length();
            open = new boolean[h * w];
            steps = new int[]{-w, 1, w, -1};
            for (int i = 0; i < h * w; i++) {
                char ch = grid.get(i / w).charAt(i % w);
                open[i] = ch != '#';
                if (ch == '@') robots.add(i);
                if (ch == 'S') shelters.add(i);
            }
        }

        int move(int cell, int dir) {
            int next = cell + steps[dir];
            return open[next] ? next : cell;
        }

        int[] distances(int from) {
            int[] dist = new int[h * w];
            Arrays.fill(dist, -1);
            dist[from] = 0;
            Deque<Integer> queue = new ArrayDeque<>(List.of(from));
            while (!queue.isEmpty()) {
                int cell = queue.poll();
                for (int d = 0; d < 4; d++) {
                    int next = move(cell, d);
                    if (dist[next] < 0) {
                        dist[next] = dist[cell] + 1;
                        queue.add(next);
                    }
                }
            }
            return dist;
        }

        // Cheapest assignment of robots to shelters (bitmask DP). Robots never have to wait for
        // each other here: an exact search over all robot positions gave the same numbers.
        long singleInstructions() {
            int n = robots.size();
            int[][] dist = shelters.stream().map(this::distances).toArray(int[][]::new);
            long[] best = new long[1 << n];
            Arrays.fill(best, Long.MAX_VALUE);
            best[0] = 0;
            for (int mask = 0; mask < 1 << n; mask++) {
                if (best[mask] == Long.MAX_VALUE) continue;
                int robot = Integer.bitCount(mask);
                if (robot == n) continue;
                for (int s = 0; s < n; s++) {
                    int d = dist[s][robots.get(robot)];
                    if ((mask >> s & 1) == 0 && d >= 0) {
                        best[mask | 1 << s] = Math.min(best[mask | 1 << s], best[mask] + d);
                    }
                }
            }
            return best[(1 << n) - 1];
        }

        // Every robot has its own walled-off area with one shelter, so a state is the tuple of robot
        // positions. A* over these tuples; the heuristic is the exact remaining distance of the worst
        // group of three robots, precomputed by a backward search on their combined positions.
        long broadcastInstructions() {
            int n = robots.size();
            int[][] cells = new int[n][];
            int[][][] next = new int[n][][];
            int[] goal = new int[n];
            for (int r = 0; r < n; r++) {
                List<Integer> list = new ArrayList<>(List.of(robots.get(r)));
                Map<Integer, Integer> index = new HashMap<>(Map.of(robots.get(r), 0));
                for (int i = 0; i < list.size(); i++) {
                    for (int d = 0; d < 4; d++) {
                        int cell = move(list.get(i), d);
                        if (!index.containsKey(cell)) {
                            index.put(cell, list.size());
                            list.add(cell);
                        }
                    }
                }
                cells[r] = list.stream().mapToInt(Integer::intValue).toArray();
                next[r] = new int[cells[r].length][4];
                for (int i = 0; i < cells[r].length; i++) {
                    for (int d = 0; d < 4; d++) next[r][i][d] = index.get(move(cells[r][i], d));
                }
                goal[r] = shelters.stream().filter(index::containsKey).findFirst().map(index::get).orElseThrow();
            }

            List<Group> groups = new ArrayList<>();
            int k = Math.min(3, n);
            combinations(n, k, 0, new int[k], 0, members -> groups.add(new Group(members, cells, next, goal)));

            int[] start = new int[n];
            Map<String, Integer> best = new HashMap<>();
            List<Deque<int[]>> buckets = new ArrayList<>();
            int h0 = estimate(groups, start);
            add(buckets, h0, start);
            best.put(Arrays.toString(start), 0);
            for (int f = h0; f < buckets.size(); f++) {
                Deque<int[]> bucket = buckets.get(f);
                while (bucket != null && !bucket.isEmpty()) {
                    int[] state = bucket.pop();
                    int cost = f - estimate(groups, state);
                    if (best.get(Arrays.toString(state)) < cost) continue;
                    if (Arrays.equals(state, goal)) return cost;
                    for (int d = 0; d < 4; d++) {
                        int[] moved = new int[n];
                        for (int r = 0; r < n; r++) moved[r] = next[r][state[r]][d];
                        String key = Arrays.toString(moved);
                        Integer old = best.get(key);
                        int h = estimate(groups, moved);
                        if ((old != null && old <= cost + 1) || h == Integer.MAX_VALUE) continue;
                        best.put(key, cost + 1);
                        add(buckets, cost + 1 + h, moved);
                    }
                }
            }
            throw new IllegalStateException("No solution");
        }

        static void add(List<Deque<int[]>> buckets, int f, int[] state) {
            while (buckets.size() <= f) buckets.add(null);
            if (buckets.get(f) == null) buckets.set(f, new ArrayDeque<>());
            buckets.get(f).push(state);
        }

        static int estimate(List<Group> groups, int[] state) {
            int max = 0;
            for (Group group : groups) max = Math.max(max, group.remaining(state));
            return max;
        }

        static void combinations(int n, int k, int from, int[] chosen, int size, java.util.function.Consumer<int[]> out) {
            if (size == k) {
                out.accept(chosen.clone());
                return;
            }
            for (int i = from; i < n; i++) {
                chosen[size] = i;
                combinations(n, k, i + 1, chosen, size + 1, out);
            }
        }
    }

    private static class Group {
        final int[] members;
        final int[] sizes;
        final int[] dist;

        Group(int[] members, int[][] cells, int[][][] next, int[] goal) {
            this.members = members;
            sizes = Arrays.stream(members).map(m -> cells[m].length).toArray();
            int total = Arrays.stream(sizes).reduce(1, (a, b) -> a * b);
            List<List<Integer>> previous = new ArrayList<>();
            for (int i = 0; i < total; i++) previous.add(new ArrayList<>());
            int[] positions = new int[members.length];
            for (int code = 0; code < total; code++) {
                decode(code, positions);
                for (int d = 0; d < 4; d++) {
                    int to = 0;
                    for (int j = 0; j < members.length; j++) to = to * sizes[j] + next[members[j]][positions[j]][d];
                    previous.get(to).add(code);
                }
            }
            dist = new int[total];
            Arrays.fill(dist, -1);
            int target = 0;
            for (int j = 0; j < members.length; j++) target = target * sizes[j] + goal[members[j]];
            dist[target] = 0;
            Deque<Integer> queue = new ArrayDeque<>(List.of(target));
            while (!queue.isEmpty()) {
                int code = queue.poll();
                for (int p : previous.get(code)) {
                    if (dist[p] < 0) {
                        dist[p] = dist[code] + 1;
                        queue.add(p);
                    }
                }
            }
        }

        void decode(int code, int[] positions) {
            for (int j = members.length - 1; j >= 0; j--) {
                positions[j] = code % sizes[j];
                code /= sizes[j];
            }
        }

        int remaining(int[] state) {
            int code = 0;
            for (int j = 0; j < members.length; j++) code = code * sizes[j] + state[members[j]];
            return dist[code] < 0 ? Integer.MAX_VALUE : dist[code];
        }
    }
}
