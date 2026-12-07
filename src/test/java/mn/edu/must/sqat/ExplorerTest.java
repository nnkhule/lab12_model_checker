package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {
    private static final int MAX_DEPTH = 5;
    private static final int[] INITIAL_GUMBALLS = {0, 1, 3};
    private static final Event[] EVENTS = Event.values();

    @Test
    void allSequencesThroughDepthFivePreserveInvariants() {
        int checked = 0;
        int violatingSequences = 0;
        Counterexample shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            int sequenceCount = power(EVENTS.length, depth);
            for (int initial : INITIAL_GUMBALLS) {
                for (int encoded = 0; encoded < sequenceCount; encoded++) {
                    List<Event> sequence = decode(encoded, depth);
                    GumballMachine machine = new GumballMachine(initial);
                    for (Event event : sequence) {
                        event.apply(machine);
                    }
                    checked++;

                    String failedInvariant = failedInvariant(machine);
                    if (failedInvariant != null) {
                        violatingSequences++;
                        if (shortest == null) {
                            shortest = new Counterexample(initial, sequence, failedInvariant);
                        }
                    }
                }
            }
        }

        System.out.println("MAX DEPTH: " + MAX_DEPTH);
        System.out.println("CHECKED EXECUTIONS (including empty sequences): " + checked);
        System.out.println("VIOLATING SEQUENCES: " + violatingSequences);
        System.out.println("SHORTEST COUNTEREXAMPLE: " + (shortest == null ? "none" : shortest));

        assertEquals(4095, checked, "The complete bounded state space must be explored");
        assertEquals(0, violatingSequences,
                "Invariant violation found: " + (shortest == null ? "unknown" : shortest));
    }

    private static String failedInvariant(GumballMachine machine) {
        if (machine.getGumballs() < 0) {
            return "I1: gumballs >= 0";
        }
        if ((machine.getState() == GumballMachine.State.SOLD_OUT) != (machine.getGumballs() == 0)) {
            return "I2: SOLD_OUT iff gumballs == 0";
        }
        if (machine.hasCoin() != (machine.getState() == GumballMachine.State.READY)) {
            return "I3: hasCoin iff state == READY";
        }
        return null;
    }

    private static List<Event> decode(int encoded, int depth) {
        Event[] result = new Event[depth];
        for (int i = depth - 1; i >= 0; i--) {
            result[i] = EVENTS[encoded % EVENTS.length];
            encoded /= EVENTS.length;
        }
        return List.of(result);
    }

    private static int power(int base, int exponent) {
        int result = 1;
        for (int i = 0; i < exponent; i++) {
            result *= base;
        }
        return result;
    }

    private enum Event {
        INSERT_COIN("insertCoin") {
            @Override void apply(GumballMachine machine) { machine.insertCoin(); }
        },
        EJECT_COIN("ejectCoin") {
            @Override void apply(GumballMachine machine) { machine.ejectCoin(); }
        },
        TURN_CRANK("turnCrank") {
            @Override void apply(GumballMachine machine) { machine.turnCrank(); }
        },
        REFILL_TWO("refill(2)") {
            @Override void apply(GumballMachine machine) { machine.refill(2); }
        };

        private final String label;

        Event(String label) { this.label = label; }

        abstract void apply(GumballMachine machine);

        @Override public String toString() { return label; }
    }

    private record Counterexample(int initialGumballs, List<Event> sequence, String invariant) {
        @Override public String toString() {
            return "initial=" + initialGumballs + ", events=" + sequence + ", invariant=" + invariant;
        }
    }
}
