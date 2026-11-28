package com.failip2.tictactoe;

import com.failip2.tictactoe.framework.Board;
import com.failip2.tictactoe.framework.Piece;
import com.failip2.tictactoe.standard.StandardBoard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
}
