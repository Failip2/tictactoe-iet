package com.failip2.tictactoe.framework;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface Board {
    boolean isOccupied(int x, int y);

    Piece getPiece(int x, int y);

    void place(Piece p, int x, int y);

    int getAmountOfPieces(Piece p);

    Map.Entry<Position, Piece> getLastPiecePlaced();

    int getAmountOfPiecesAtRow(Piece p, int row);

    int getAmountOfPiecesAtColumn(Piece p, int column);

    boolean isBoardFull();
}
