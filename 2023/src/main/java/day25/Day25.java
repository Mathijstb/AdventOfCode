package day25;

import fileUtils.FileReader;

import java.util.*;

public class Day25 {

    public static void main(String[] args) {
        aoc.Runner.run(Day25.class, args);
    }

    private static final int WIRES_TO_CUT = 3;

    private record Wire(int from, int to) {}

    public static void execute() {
        var lines = FileReader.getFileReader().readFile("input25.csv");
        Map<String, Integer> ids = new LinkedHashMap<>();
        List<Wire> wires = new ArrayList<>();
        for (var line : lines) {
            if (line.isBlank()) continue;
            var parts = line.split(": ");
            for (var other : parts[1].trim().split(" ")) {
                wires.add(new Wire(id(ids, parts[0]), id(ids, other)));
            }
        }
        List<String> names = new ArrayList<>(ids.keySet());
        List<List<Integer>> wiresPerComponent = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) wiresPerComponent.add(new ArrayList<>());
        for (int w = 0; w < wires.size(); w++) {
            wiresPerComponent.get(wires.get(w).from()).add(w);
            wiresPerComponent.get(wires.get(w).to()).add(w);
        }

        // Every wire has capacity 1, so the max flow between two components on different sides of the cut is exactly 3.
        for (int sink = 1; sink < names.size(); sink++) {
            var group = sourceSideIfFlowIs(WIRES_TO_CUT, 0, sink, wires, wiresPerComponent);
            if (group == null) continue;
            var cut = wires.stream().filter(wire -> group.contains(wire.from()) != group.contains(wire.to()))
                    .map(wire -> names.get(wire.from()) + "/" + names.get(wire.to())).sorted().toList();
            int other = names.size() - group.size();
            System.out.printf("Wires to disconnect: %s%n", cut);
            System.out.printf("Part 1: group sizes %s and %s multiplied: %s%n", group.size(), other, group.size() * other);
            return;
        }
        throw new IllegalStateException("No cut of " + WIRES_TO_CUT + " wires found");
    }

    private static int id(Map<String, Integer> ids, String name) {
        return ids.computeIfAbsent(name, n -> ids.size());
    }

    /**
     * Edmonds-Karp with unit capacities on undirected wires. Returns the components still reachable from the source
     * after the flow is maxed out (one side of the minimal cut), or null when the max flow is not exactly the target.
     */
    private static Set<Integer> sourceSideIfFlowIs(int target, int source, int sink, List<Wire> wires, List<List<Integer>> wiresPerComponent) {
        int[] flow = new int[wires.size()]; // +1: flows from -> to, -1: flows to -> from
        int total = 0;
        while (true) {
            int[] arrivedBy = new int[wiresPerComponent.size()];
            Arrays.fill(arrivedBy, -2);
            arrivedBy[source] = -1;
            Deque<Integer> queue = new ArrayDeque<>(List.of(source));
            while (!queue.isEmpty() && arrivedBy[sink] == -2) {
                int current = queue.poll();
                for (int w : wiresPerComponent.get(current)) {
                    var wire = wires.get(w);
                    boolean forward = wire.from() == current;
                    int next = forward ? wire.to() : wire.from();
                    int used = forward ? flow[w] : -flow[w];
                    if (arrivedBy[next] != -2 || used >= 1) continue;
                    arrivedBy[next] = w;
                    queue.add(next);
                }
            }
            if (arrivedBy[sink] == -2) {
                if (total != target) return null;
                Set<Integer> reachable = new HashSet<>();
                for (int c = 0; c < arrivedBy.length; c++) if (arrivedBy[c] != -2) reachable.add(c);
                return reachable;
            }
            if (++total > target) return null;
            for (int current = sink; current != source; ) {
                int w = arrivedBy[current];
                var wire = wires.get(w);
                int previous = wire.to() == current ? wire.from() : wire.to();
                flow[w] += wire.from() == previous ? 1 : -1;
                current = previous;
            }
        }
    }
}
