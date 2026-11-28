package com.failip2.tictactoe;


import com.failip2.tictactoe.framework.Game;
import com.failip2.tictactoe.framework.Piece;
import com.failip2.tictactoe.framework.Position;
import com.failip2.tictactoe.standard.StandardGame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameTest {
    private Game game;

    @BeforeEach
    void setUp() {
        // Player 1 always starts, and plays with piece X
        game = new StandardGame(Piece.X);
    }

    @Test
    void XShouldWinWhenMiddleRowFullOfX() {
        // Given a game where Player 1 places 2 X's in the middle row
        makeMoves(
                new Position(0, 1), // X
                new Position(0, 0), // O
                new Position(1, 1), // X
                new Position(1,0) // O
        );

        // There should be no winner yet
        assertNull(game.getWinner());

        // When Player 1, places the last X in the middle row
        makeMoves(
                new Position(2, 1)
        );
        // Then X should be winner
        assertEquals(Piece.X, game.getWinner());
    }

    @Test
    void XShouldWinWhenMiddleColumnFullOfX() {
        // Given a game where Player 1 places 2 X's in the middle column
        makeMoves(
                new Position(1, 0), // X
                new Position(0, 0), // O
                new Position(1, 1), // X
                new Position(0,1) // O
        );

        // There should be no winner yet
        assertNull(game.getWinner());

        // When Player 1, places the last X in the middle column
        makeMoves(
                new Position(1, 2)
        );
        // Then X should be winner
        assertEquals(Piece.X, game.getWinner());
    }



    // Helper function to chain multiple moves together
    private void makeMoves(Position... positions) {
        for (Position position : positions) {
            game.playMove(position.x(), position.y());
        }
    }

}
