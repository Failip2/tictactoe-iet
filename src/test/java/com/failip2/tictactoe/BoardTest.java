package com.failip2.tictactoe;

import com.failip2.tictactoe.framework.Board;
import com.failip2.tictactoe.framework.Piece;
import com.failip2.tictactoe.framework.Position;
import com.failip2.tictactoe.standard.StandardBoard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class BoardTest {
    private Board board;

    @BeforeEach
    void setUp() {
        // Get a board
        board = new StandardBoard();
    }

    @Test
    void ShouldHave0XPiecesInitially() {
        // Given our empty board
        // When we check the amount of pieces for X
        // Then there should be 0
        assertEquals(0, board.getAmountOfPieces(Piece.X));
    }
    @Test
    void ShouldHave0OPiecesInitially() {
        // Given our empty board
        // When we check the amount of pieces for O
        // Then there should be 0
        assertEquals(0, board.getAmountOfPieces(Piece.O));
    }

    @Test
    void emptySquareShouldHaveNoPiece() {
        // Given a new board
        // Then an empty square should return no piece
        assertNull(board.getPiece(0, 0));
    }

    @Test
    void placedPieceShouldBeOnSquare() {
        // When an X is placed in the center
        board.place(Piece.X, 1, 1);

        // Then the center should be occupied by X
        assertTrue(board.isOccupied(1, 1));
        assertEquals(Piece.X, board.getPiece(1, 1));
    }

    @Test
    void shouldCountPiecesInRowAndColumn() {
        // Given a board with 2 X's in the top row, and an O in the center
        board.place(Piece.X, 0, 2);
        board.place(Piece.X, 1, 2);
        board.place(Piece.O, 1, 1);

        // Then the top row should have 2 X's, and the middle column 1 X and 1 O
        assertEquals(2, board.getAmountOfPiecesAtRow(Piece.X, 2));
        assertEquals(1, board.getAmountOfPiecesAtColumn(Piece.X, 1));
        assertEquals(1, board.getAmountOfPiecesAtColumn(Piece.O, 1));
    }

    @Test
    void lastPiecePlacedShouldBeMostRecent() {
        // Given a board where X and then O has been placed
        board.place(Piece.X, 0, 0);
        board.place(Piece.O, 2, 2);

        // When getting the last piece placed
        Map.Entry<Position, Piece> last = board.getLastPiecePlaced();

        // Then it should be the O in the top-right corner
        assertEquals(new Position(2, 2), last.getKey());
        assertEquals(Piece.O, last.getValue());
    }
}
