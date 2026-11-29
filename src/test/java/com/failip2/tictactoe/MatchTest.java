package com.failip2.tictactoe;

import com.failip2.tictactoe.framework.*;
import com.failip2.tictactoe.standard.StandardMatch;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MatchTest {
    private Match match;
    private Player player1;
    private Player player2;

    @BeforeEach
    void setUp() {
        // Player 1 always starts, and plays with piece X
        player1 = new Player("Player 1", Piece.X);
        player2 = new Player("Player 2", Piece.O);
        match = new StandardMatch(player1, player2);
    }

    @Test
    void player1ShouldStartMatch() {
        // Given a new match
        // Then Player 1 should be in turn
        assertEquals(player1, match.getPlayerInTurn());
    }

    @Test
    void turnShouldPassToPlayer2AfterMove() {
        // When Player 1 makes a move
        match.playMove(1, 1);

        // Then Player 2 should be in turn
        assertEquals(player2, match.getPlayerInTurn());
    }

    @Test
    void shouldFindPlayerFromPiece() {
        // Given a new match
        // Then each piece should belong to the right player
        assertEquals(player1, match.getPlayer(Piece.X));
        assertEquals(player2, match.getPlayer(Piece.O));
    }

    @Test
    void newMatchShouldHaveNoWinner() {
        // Given a new match
        // Then there should be no winner
        assertNull(match.getWinner());
    }

    @Test
    void player1ShouldWinWhenMiddleRowFullOfX() {
        // Given a match where Player 1 places 2 X's in the middle row
        makeMoves(
                new Position(0, 1), // X
                new Position(0, 0), // O
                new Position(1, 1), // X
                new Position(1, 0)  // O
        );

        // When Player 1 places the last X in the middle row
        makeMoves(
                new Position(2, 1)
        );

        // Then Player 1 should be winner
        assertEquals(player1, match.getWinner());
    }

    // Helper function to chain multiple moves together
    private void makeMoves(Position... positions) {
        for (Position position : positions) {
            match.playMove(position.x(), position.y());
        }
    }
}