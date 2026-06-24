package game;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DuelTest {

    @Test
    void testIsDuelling() {
        Player p1 = new Player();
        Player p2 = new Player();
        Duel duel = new Duel(p1, p2);

        assertTrue(p1.isDuelling());
        assertTrue(p2.isDuelling());
    }

    @Test
    void testEvaluateWin() {
        Player p1 = new Player();
        Player p2 = new Player();
        Duel duel = new Duel(p1, p2);

        duel.handleGesture(p1, Gesture.ROCK);
        duel.handleGesture(p2, Gesture.SCISSORS);
        Duel.Result result = duel.evaluate();

        assertNotNull(result);
        assertEquals(p1, result.winner());
        assertEquals(p2, result.loser());
        assertFalse(p1.isDuelling());
        assertFalse(p2.isDuelling());
    }

    @Test
    void testEvaluateTie() {
        Player p1 = new Player();
        Player p2 = new Player();
        Duel duel = new Duel(p1, p2);

        duel.handleGesture(p1, Gesture.PAPER);
        duel.handleGesture(p2, Gesture.PAPER);
        Duel.Result result = duel.evaluate();

        assertNull(result);
        assertFalse(p1.isDuelling());
        assertFalse(p2.isDuelling());
    }
}