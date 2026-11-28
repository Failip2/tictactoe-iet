package com.failip2.tictactoe.standard;

import com.failip2.tictactoe.framework.Board;
import com.failip2.tictactoe.framework.Piece;
import com.failip2.tictactoe.framework.Position;
import com.failip2.tictactoe.framework.WinChecker;
import com.failip2.tictactoe.utility.GameConstants;

import java.util.Map;

public class StandardWinChecker implements WinChecker {
    @Override
    public Piece findWinner(Board board, Position lastMove) {
        // If the total amount of pieces placed is less than the size of the board, then there cannot be a straight line
        // through the board, and thus no winner
        Map.Entry<Position, Piece> lastPiece = board.getLastPiecePlaced();

        Position pos = lastPiece.getKey();
        Piece piece = lastPiece.getValue();

        if (board.getAmountOfPieces(piece) < GameConstants.GAME_BOARD_SIZE) { return null; }


        // for a win to have occured since last placement, it must involve the newest piece.
        // if there is a straight line through the board of the given piece, there is a winner
        if (board.getAmountOfPiecesAtRow(piece, pos.y()) >= GameConstants.GAME_BOARD_SIZE ||
                board.getAmountOfPiecesAtColumn(piece, pos.x()) >= GameConstants.GAME_BOARD_SIZE) { return piece; }

        // Check both diagonals, only if the newest piece is on them.
        // this diag is from bot-left to top-right
        if (pos.x() == pos.y() && isDiagonalFull(board, piece)) { return piece; }

        // diag from top-left to bot-right
        // -1 constant, from 0-indexing of positions
        if (pos.x() + pos.y() == GameConstants.GAME_BOARD_SIZE-1 && isAntiDiagonalFull(board, piece)) { return piece; }

        return null;
    }

    private boolean isAntiDiagonalFull(Board board, Piece piece) {
        for (int x = 0; x < GameConstants.GAME_BOARD_SIZE; x++) {
            int y = GameConstants.GAME_BOARD_SIZE-1-x;

            if (board.getPiece(x, y) != piece) { return false; }
        }

        return true;
    }

    private boolean isDiagonalFull(Board board, Piece piece) {
        for (int x = 0; x < GameConstants.GAME_BOARD_SIZE; x++) {
            int y = x;

            if (board.getPiece(x, y) != piece) { return false; }
        }

        return true;
    }
}
