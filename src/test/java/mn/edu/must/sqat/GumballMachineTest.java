package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    @Test
    void constructorWithGumballsStartsIdle() {
        GumballMachine machine = new GumballMachine(3);
        assertAll(() -> assertEquals(GumballMachine.State.IDLE, machine.getState()),
                () -> assertFalse(machine.hasCoin()), () -> assertEquals(3, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed()));
    }

    @Test
    void constructorWithoutGumballsStartsSoldOut() {
        GumballMachine machine = new GumballMachine(0);
        assertAll(() -> assertEquals(GumballMachine.State.SOLD_OUT, machine.getState()),
                () -> assertFalse(machine.hasCoin()), () -> assertEquals(0, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed()));
    }

    @Test
    void idleInsertCoinMovesToReady() {
        GumballMachine machine = new GumballMachine(2);
        assertTrue(machine.insertCoin());
        assertAll(() -> assertEquals(GumballMachine.State.READY, machine.getState()),
                () -> assertTrue(machine.hasCoin()), () -> assertEquals(2, machine.getGumballs()));
    }

    @Test
    void idleEjectCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(2);
        assertFalse(machine.ejectCoin());
        assertAll(() -> assertEquals(GumballMachine.State.IDLE, machine.getState()),
                () -> assertFalse(machine.hasCoin()), () -> assertEquals(2, machine.getGumballs()));
    }

    @Test
    void idleTurnCrankIsIgnored() {
        GumballMachine machine = new GumballMachine(2);
        assertFalse(machine.turnCrank());
        assertAll(() -> assertEquals(GumballMachine.State.IDLE, machine.getState()),
                () -> assertEquals(2, machine.getGumballs()), () -> assertEquals(0, machine.getDispensed()));
    }

    @Test
    void idleRefillAddsGumballs() {
        GumballMachine machine = new GumballMachine(2);
        assertTrue(machine.refill(3));
        assertAll(() -> assertEquals(GumballMachine.State.IDLE, machine.getState()),
                () -> assertEquals(5, machine.getGumballs()), () -> assertEquals(0, machine.getDispensed()));
    }

    @Test
    void readyInsertCoinReturnsExtraCoin() {
        GumballMachine machine = readyMachine(3);
        assertFalse(machine.insertCoin());
        assertAll(() -> assertEquals(GumballMachine.State.READY, machine.getState()),
                () -> assertTrue(machine.hasCoin()), () -> assertEquals(3, machine.getGumballs()));
    }

    @Test
    void readyEjectCoinReturnsToIdle() {
        GumballMachine machine = readyMachine(3);
        assertTrue(machine.ejectCoin());
        assertAll(() -> assertEquals(GumballMachine.State.IDLE, machine.getState()),
                () -> assertFalse(machine.hasCoin()), () -> assertEquals(3, machine.getGumballs()));
    }

    @Test
    void readyTurnCrankWithMoreThanOneGumballReturnsToIdle() {
        GumballMachine machine = readyMachine(2);
        assertTrue(machine.turnCrank());
        assertAll(() -> assertEquals(GumballMachine.State.IDLE, machine.getState()),
                () -> assertEquals(1, machine.getGumballs()), () -> assertEquals(1, machine.getDispensed()));
    }

    @Test
    void readyTurnCrankWithLastGumballMovesToSoldOut() {
        GumballMachine machine = readyMachine(1);
        assertTrue(machine.turnCrank());
        assertAll(() -> assertEquals(GumballMachine.State.SOLD_OUT, machine.getState()),
                () -> assertEquals(0, machine.getGumballs()), () -> assertEquals(1, machine.getDispensed()));
    }

    @Test
    void regressionLastGumballMustClearCoinFlag() {
        GumballMachine machine = new GumballMachine(1);
        assertTrue(machine.insertCoin());
        assertTrue(machine.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin(), "The final vend must clear the coin flag");
    }

    @Test
    void readyRefillAddsGumballsAndKeepsReadyState() {
        GumballMachine machine = readyMachine(2);
        assertTrue(machine.refill(3));
        assertAll(() -> assertEquals(GumballMachine.State.READY, machine.getState()),
                () -> assertTrue(machine.hasCoin()), () -> assertEquals(5, machine.getGumballs()));
    }

    @Test
    void soldOutInsertCoinReturnsCoin() {
        GumballMachine machine = new GumballMachine(0);
        assertFalse(machine.insertCoin());
        assertAll(() -> assertEquals(GumballMachine.State.SOLD_OUT, machine.getState()),
                () -> assertFalse(machine.hasCoin()), () -> assertEquals(0, machine.getGumballs()));
    }

    @Test
    void soldOutEjectCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(0);
        assertFalse(machine.ejectCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
    }

    @Test
    void soldOutTurnCrankIsIgnored() {
        GumballMachine machine = new GumballMachine(0);
        assertFalse(machine.turnCrank());
        assertAll(() -> assertEquals(GumballMachine.State.SOLD_OUT, machine.getState()),
                () -> assertEquals(0, machine.getGumballs()), () -> assertEquals(0, machine.getDispensed()));
    }

    @Test
    void soldOutRefillReturnsToIdle() {
        GumballMachine machine = new GumballMachine(0);
        assertTrue(machine.refill(2));
        assertAll(() -> assertEquals(GumballMachine.State.IDLE, machine.getState()),
                () -> assertEquals(2, machine.getGumballs()), () -> assertEquals(0, machine.getDispensed()));
    }

    @Test
    void refillRejectsNonPositiveAmountWithoutChangingMachine() {
        for (int amount : new int[]{0, -1}) {
            GumballMachine machine = readyMachine(2);
            assertFalse(machine.refill(amount));
            assertAll(() -> assertEquals(GumballMachine.State.READY, machine.getState()),
                    () -> assertTrue(machine.hasCoin()), () -> assertEquals(2, machine.getGumballs()));
        }
    }

    private static GumballMachine readyMachine(int gumballs) {
        GumballMachine machine = new GumballMachine(gumballs);
        assertTrue(machine.insertCoin());
        return machine;
    }
}
