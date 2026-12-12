package intCode;

import java.util.Arrays;
import java.util.function.LongConsumer;
import java.util.function.Supplier;

public class IntCode {

    public enum State { WAITING, HALTED, STEP_LIMIT }

    private long[] memory;
    private int pointer = 0;
    private long relativeBase = 0;

    public IntCode(long[] program) {
        memory = Arrays.copyOf(program, program.length * 4);
    }

    public IntCode copy() {
        IntCode copy = new IntCode(new long[0]);
        copy.memory = memory.clone();
        copy.pointer = pointer;
        copy.relativeBase = relativeBase;
        return copy;
    }

    public static long[] parse(String line) {
        return Arrays.stream(line.trim().split(",")).mapToLong(Long::parseLong).toArray();
    }

    /** Runs until the program halts or input returns null (no input available yet). */
    public State run(Supplier<Long> input, LongConsumer output) {
        return run(input, output, Long.MAX_VALUE);
    }

    /** Same as run, but gives up after maxSteps instructions (for programs that may loop forever). */
    public State run(Supplier<Long> input, LongConsumer output, long maxSteps) {
        for (long step = 0; step < maxSteps; step++) {
            int instruction = (int) memory[pointer];
            int opCode = instruction % 100;
            switch (opCode) {
                case 1 -> { write(3, read(1) + read(2)); pointer += 4; }
                case 2 -> { write(3, Math.multiplyExact(read(1), read(2))); pointer += 4; }
                case 3 -> {
                    Long value = input.get();
                    if (value == null) return State.WAITING;
                    write(1, value);
                    pointer += 2;
                }
                case 4 -> { output.accept(read(1)); pointer += 2; }
                case 5 -> pointer = read(1) != 0 ? (int) read(2) : pointer + 3;
                case 6 -> pointer = read(1) == 0 ? (int) read(2) : pointer + 3;
                case 7 -> { write(3, read(1) < read(2) ? 1 : 0); pointer += 4; }
                case 8 -> { write(3, read(1) == read(2) ? 1 : 0); pointer += 4; }
                case 9 -> { relativeBase += read(1); pointer += 2; }
                case 99 -> { return State.HALTED; }
                default -> throw new IllegalStateException("Invalid opCode " + opCode + " at " + pointer);
            }
        }
        return State.STEP_LIMIT;
    }

    private int address(int parameter) {
        int mode = (int) (memory[pointer] / (parameter == 1 ? 100 : parameter == 2 ? 1000 : 10000) % 10);
        long value = memory[pointer + parameter];
        long address = switch (mode) {
            case 0 -> value;
            case 1 -> pointer + parameter;
            case 2 -> relativeBase + value;
            default -> throw new IllegalStateException("Invalid parameter mode " + mode);
        };
        if (address >= memory.length) memory = Arrays.copyOf(memory, (int) address * 2);
        return (int) address;
    }

    private long read(int parameter) {
        return memory[address(parameter)];
    }

    private void write(int parameter, long value) {
        memory[address(parameter)] = value;
    }
}
