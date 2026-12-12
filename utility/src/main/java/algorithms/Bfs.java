package algorithms;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

/** Breadth-first search, for graphs where every step costs 1 (use {@link Dijkstra} for weighted steps). */
public final class Bfs {

    private Bfs() {
    }

    /** The fewest steps from {@code start} to a node matching {@code goal}, or empty when none is reachable. */
    public static <T> OptionalInt steps(T start, Predicate<T> goal, Function<T, ? extends Collection<T>> neighbours) {
        Optional<List<T>> path = path(start, goal, neighbours);
        return path.map(p -> OptionalInt.of(p.size() - 1)).orElse(OptionalInt.empty());
    }

    /** A shortest path from {@code start} (first) to a node matching {@code goal} (last). */
    public static <T> Optional<List<T>> path(T start, Predicate<T> goal, Function<T, ? extends Collection<T>> neighbours) {
        Map<T, T> cameFrom = new HashMap<>();
        cameFrom.put(start, start);
        Deque<T> queue = new ArrayDeque<>();
        queue.add(start);
        while (!queue.isEmpty()) {
            T current = queue.poll();
            if (goal.test(current)) {
                List<T> path = new ArrayList<>();
                for (T node = current; !node.equals(start); node = cameFrom.get(node)) path.add(node);
                path.add(start);
                Collections.reverse(path);
                return Optional.of(path);
            }
            for (T next : neighbours.apply(current)) {
                if (cameFrom.putIfAbsent(next, current) == null) queue.add(next);
            }
        }
        return Optional.empty();
    }

    /** The number of steps to every node reachable from {@code start}. */
    public static <T> Map<T, Integer> distances(T start, Function<T, ? extends Collection<T>> neighbours) {
        Map<T, Integer> distance = new HashMap<>();
        distance.put(start, 0);
        Deque<T> queue = new ArrayDeque<>();
        queue.add(start);
        while (!queue.isEmpty()) {
            T current = queue.poll();
            int d = distance.get(current);
            for (T next : neighbours.apply(current)) {
                if (distance.putIfAbsent(next, d + 1) == null) queue.add(next);
            }
        }
        return distance;
    }
}
