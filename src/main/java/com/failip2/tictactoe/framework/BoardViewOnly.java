package com.failip2.tictactoe.framework;

import java.util.Map;

public interface BoardViewOnly {
    boolean isOccupied(int x, int y);

    Piece getPiece(int x, int y);

    int getAmountOfPieces(Piece p);

    Map.Entry<Position, Piece> getLastPiecePlaced();

    int getAmountOfPiecesAtRow(Piece p, int row);

    int getAmountOfPiecesAtColumn(Piece p, int column);

    boolean isBoardFull();
}
