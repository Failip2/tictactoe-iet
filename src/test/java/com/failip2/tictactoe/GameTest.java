package com.failip2.tictactoe;


import com.failip2.tictactoe.framework.*;
import com.failip2.tictactoe.standard.StandardGame;
import com.failip2.tictactoe.utility.GameConstants;
import net.jqwik.api.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameTest {
    private Game game;

    //-- Unit tests using JUnit --//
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

    @Test
    void newGameShouldHaveNoWinnerAndBeInProgress() {
        // Given a new game
        // Then there should be no winner, and the game should be in progress
        assertNull(game.getWinner());
        assertEquals(GameState.IN_PROGRESS, game.getGameState());
    }

    @Test
    void XShouldStartAndTurnsShouldAlternate() {
        // Given a new game, X should be in turn
        assertEquals(Piece.X, game.getPieceInTurn());

        // When X places a piece
        makeMoves(
                new Position(1, 1) // X
        );

        // Then it should be O's turn
        assertEquals(Piece.O, game.getPieceInTurn());
    }

    @Test
    void moveOnOccupiedSquareShouldBeRejected() {
        // Given a game where X has placed a piece in the center
        makeMoves(
                new Position(1, 1) // X
        );

        // When O tries to place on the same square
        Status result = game.playMove(1, 1);

        // Then the move should be rejected, and it should still be O's turn
        assertEquals(Status.ALREADY_OCCUPIED, result);
        assertEquals(Piece.O, game.getPieceInTurn());
    }

    @Test
    void moveOutsideBoardShouldBeRejected() {
        // Given a new game
        // When X tries to place outside the board
        // Then the moves should be rejected
        assertEquals(Status.NOT_ON_BOARD, game.playMove(-1, 0));
        assertEquals(Status.NOT_ON_BOARD, game.playMove(0, GameConstants.GAME_BOARD_SIZE));
    }

    @Test
    void XShouldWinWhenMainDiagonalFullOfX() {
        // Given a game where Player 1 places 2 X's on the bot-left to top-right diagonal
        makeMoves(
                new Position(1, 1), // X
                new Position(1, 0), // O
                new Position(2, 2), // X
                new Position(2, 0)  // O
        );

        // There should be no winner yet
        assertNull(game.getWinner());

        // When Player 1 places the last X in the corner
        makeMoves(
                new Position(0, 0)
        );

        // Then X should be winner
        assertEquals(Piece.X, game.getWinner());
    }

    @Test
    void XShouldWinWhenAntiDiagonalFullOfX() {
        // Given a game where Player 1 places 2 X's on the top-left to bot-right diagonal
        makeMoves(
                new Position(1, 1), // X
                new Position(1, 0), // O
                new Position(0, 2), // X
                new Position(0, 0)  // O
        );

        // There should be no winner yet
        assertNull(game.getWinner());

        // When Player 1 places the last X in the corner
        makeMoves(
                new Position(2, 0)
        );

        // Then X should be winner
        assertEquals(Piece.X, game.getWinner());
    }

    @Test
    void OShouldWinWhenTopRowFullOfO() {
        // Given a game where Player 2 places 2 O's in the top row
        makeMoves(
                new Position(1, 1), // X
                new Position(2, 2), // O
                new Position(1, 0), // X
                new Position(0, 2), // O
                new Position(0, 0)  // X
        );

        // There should be no winner yet
        assertNull(game.getWinner());

        // When Player 2 places the last O in the top row (not on a diagonal)
        makeMoves(
                new Position(1, 2)
        );

        // Then O should be winner
        assertEquals(Piece.O, game.getWinner());
    }

    @Test
    void gameShouldBeDrawWhenBoardFullWithNoWinner() {
        // Given a game where 8 squares are filled without a winner
        makeMoves(
                new Position(0, 2), // X
                new Position(1, 1), // O
                new Position(2, 2), // X
                new Position(1, 2), // O
                new Position(1, 0), // X
                new Position(0, 0), // O
                new Position(2, 0), // X
                new Position(2, 1)  // O
        );

        // When Player 1 fills the last square
        Status result = game.playMove(0, 1);

        // Then the game should be a draw, with no winner
        assertEquals(Status.DRAW, result);
        assertEquals(GameState.DRAW, game.getGameState());
        assertNull(game.getWinner());
    }

    @Test
    void noMovesShouldBeAcceptedAfterWin() {
        // Given a game where X has won with the middle row
        makeMoves(
                new Position(0, 1), // X
                new Position(0, 0), // O
                new Position(1, 1), // X
                new Position(1, 0), // O
                new Position(2, 1)  // X wins
        );

        // When O tries to place a piece
        Status result = game.playMove(2, 2);

        // Then the move should be rejected, and X should still be winner
        assertEquals(Status.GAME_NOT_IN_PROGRESS, result);
        assertEquals(Piece.X, game.getWinner());
    }


    //-- Property Based Testing -- //
    @Provide
    Arbitrary<List<Position>> allSquaresShuffled() {
        List<Position> all = new ArrayList<>();
        // add all the squares to a list in order
        for (int x = 0; x < GameConstants.GAME_BOARD_SIZE; x++) {
            for (int y = 0; y < GameConstants.GAME_BOARD_SIZE; y++) {
                all.add(new Position(x, y));
            }
        }
        // return a shuffled version of the squares
        return Arbitraries.shuffle(all);
    }

    /** Test that a game never plays more moves, than there are squares.
     *
     */
    @Property
    void gameNeverHasMoreMovesThanSquares(@ForAll("allSquaresShuffled") List<Position> moves) {
        // Given a new game
        Game game = new StandardGame(Piece.X);

        // When playing the moves until the game is over
        int acceptedMoves = 0;
        for (Position move : moves) {
            if (game.getGameState() != GameState.IN_PROGRESS) { break; }

            if (isMoveAccepted(move.x(), move.y(), game)) { acceptedMoves++; }
        }

        // Then the game should be over, and should never be more than board size x board size amt of moves
        int size = GameConstants.GAME_BOARD_SIZE;
        assertTrue(acceptedMoves<=size*size);
        assertNotEquals(GameState.IN_PROGRESS, game.getGameState());
    }

    // small helper for property based testing to check if a move is accepted
    private boolean isMoveAccepted(int x, int y, Game game) {
        Status result = game.playMove(x, y);

        return (result == Status.OK || result == Status.DRAW || result == Status.WINNER_FOUND);
    }

    // Helper function to chain multiple moves together
    private void makeMoves(Position... positions) {
        for (Position position : positions) {
            game.playMove(position.x(), position.y());
        }
    }

}
