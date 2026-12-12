package il.cshaifasweng.OCSFMediatorExample.server;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameTest {
    @Test void rejectsInvalidMovesAndStopsAtWin() {
        for (char first : new char[]{'X', 'O'}) {
            Game game = new Game(first);
            assertFalse(game.move(first == 'X' ? 'O' : 'X', 0));
            assertFalse(game.move(first, -1));
            assertFalse(game.move(first, 9));
            assertTrue(game.move(first, 0));
            assertFalse(game.move(game.turn(), 0));
            for (int i : new int[]{1, 4, 2, 8}) assertTrue(game.move(game.turn(), i));
            assertEquals(first, game.result());
            assertFalse(game.move(game.turn(), 3));
        }
    }

    @Test void drawRequiresNineValidMoves() {
        Game game = new Game('O');
        for (int i : new int[]{0,1,2,4,3,5,7,6,8}) {
            assertEquals('-', game.result());
            assertTrue(game.move(game.turn(), i));
        }
        assertEquals('D', game.result());
    }
}
