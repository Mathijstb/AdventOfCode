package algorithms;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

public class Dijkstra {

    public record PathResult<T>(List<T> path, long cost) {
    }

    private record Entry<T>(T node, long cost) {
    }

    /**
     * Longest path by negating the costs. Only valid when the state graph has no cycles that can be
     * repeated (for example when the state contains the visited nodes, or the graph is a DAG).
     */
    public static <T> PathResult<T> calculateMaximalPath(T start, Predicate<T> goalCondition,
                                                         Function<T, Long> getCost,
                                                         Function<T, List<T>> getNeighbours) {
        PathResult<T> result = calculatePath(start, goalCondition, getCost.andThen(x -> -x), getNeighbours, false);
        return new PathResult<>(result.path(), -result.cost());
    }

    public static <T> PathResult<T> calculateMinimalPath(T start, Predicate<T> goalCondition,
                                                         Function<T, Long> getCost,
                                                         Function<T, List<T>> getNeighbours) {
        return calculatePath(start, goalCondition, getCost, getNeighbours, true);
    }

    /**
     * @param getCost the cost of stepping onto a node
     * @param stopOnGoal stop at the first goal taken from the queue (correct for non-negative costs);
     *                   otherwise keep relaxing until nothing improves and take the cheapest goal
     */
    private static <T> PathResult<T> calculatePath(T start, Predicate<T> goalCondition,
                                                   Function<T, Long> getCost,
                                                   Function<T, List<T>> getNeighbours, boolean stopOnGoal) {
        Map<T, T> cameFrom = new HashMap<>();
        Map<T, Long> costSoFar = new HashMap<>();
        costSoFar.put(start, 0L);
        PriorityQueue<Entry<T>> frontier = new PriorityQueue<>(Comparator.comparingLong(Entry::cost));
        frontier.add(new Entry<>(start, 0L));
        T goal = null;
        while (!frontier.isEmpty()) {
            Entry<T> current = frontier.remove();
            if (current.cost() > costSoFar.get(current.node())) continue; // stale queue entry
            if (goalCondition.test(current.node())) {
                if (goal == null || current.cost() < costSoFar.get(goal)) goal = current.node();
                if (stopOnGoal) break;
                continue;
            }
            for (T next : getNeighbours.apply(current.node())) {
                long newCost = current.cost() + getCost.apply(next);
                Long oldCost = costSoFar.get(next);
                if (oldCost == null || newCost < oldCost) {
                    costSoFar.put(next, newCost);
                    cameFrom.put(next, current.node());
                    frontier.add(new Entry<>(next, newCost));
                }
            }
        }
        if (!stopOnGoal) {
            goal = costSoFar.keySet().stream().filter(goalCondition)
                    .min(Comparator.comparingLong(costSoFar::get)).orElse(null);
        }
        if (goal == null) throw new NoSuchElementException("Goal is not reachable");
        return new PathResult<>(getPath(cameFrom, start, goal), costSoFar.get(goal));
    }

    private static <T> List<T> getPath(Map<T, T> cameFrom, T start, T goal) {
        List<T> path = new ArrayList<>();
        for (T current = goal; !current.equals(start); current = cameFrom.get(current)) path.add(current);
        path.add(start);
        Collections.reverse(path);
        return path;
    }
}
