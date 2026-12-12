package day23;

import fileUtils.FileReader;
import intCode.IntCode;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class Day23 {

    public static void main(String[] args) {
        aoc.Runner.run(Day23.class, args);
    }

    private static final int SIZE = 50;
    private static final int NAT = 255;

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input23.csv");
        long[] program = IntCode.parse(lines.get(0));
        Network network = new Network(program);
        network.run();
        System.out.println("Part 1: first Y value sent to address 255: " + network.firstNatY);
        System.out.println("Part 2: first Y value delivered by the NAT twice in a row: " + network.repeatedNatY);
    }

    private static class Network {
        private final List<IntCode> computers = new ArrayList<>();
        private final List<Queue<Long>> queues = new ArrayList<>();
        private final List<List<Long>> outputs = new ArrayList<>();
        private long[] natPacket;
        private Long firstNatY;
        private Long repeatedNatY;

        Network(long[] program) {
            for (int address = 0; address < SIZE; address++) {
                computers.add(new IntCode(program));
                Queue<Long> queue = new ArrayDeque<>();
                queue.add((long) address);
                queues.add(queue);
                outputs.add(new ArrayList<>());
            }
        }

        void run() {
            Long lastDeliveredY = null;
            while (repeatedNatY == null) {
                boolean idle = true;
                for (int address = 0; address < SIZE; address++) {
                    Queue<Long> queue = queues.get(address);
                    boolean[] askedEmpty = {false};
                    boolean[] active = {false};
                    int current = address;
                    computers.get(address).run(() -> {
                        if (!queue.isEmpty()) {
                            active[0] = true;
                            return queue.poll();
                        }
                        if (askedEmpty[0]) return null;
                        askedEmpty[0] = true;
                        return -1L;
                    }, value -> {
                        active[0] = true;
                        send(current, value);
                    });
                    if (active[0]) idle = false;
                }
                if (idle && natPacket != null && queues.stream().allMatch(Queue::isEmpty)) {
                    if (lastDeliveredY != null && lastDeliveredY == natPacket[1]) {
                        repeatedNatY = natPacket[1];
                    }
                    lastDeliveredY = natPacket[1];
                    queues.get(0).add(natPacket[0]);
                    queues.get(0).add(natPacket[1]);
                }
            }
        }

        private void send(int from, long value) {
            List<Long> buffer = outputs.get(from);
            buffer.add(value);
            if (buffer.size() < 3) return;
            int destination = buffer.get(0).intValue();
            long x = buffer.get(1);
            long y = buffer.get(2);
            buffer.clear();
            if (destination == NAT) {
                if (firstNatY == null) firstNatY = y;
                natPacket = new long[]{x, y};
            }
            else {
                queues.get(destination).add(x);
                queues.get(destination).add(y);
            }
        }
    }
}
