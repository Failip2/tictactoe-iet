package com.failip2.tictactoe.standard;

import com.failip2.tictactoe.framework.Board;
import com.failip2.tictactoe.framework.Piece;
import com.failip2.tictactoe.framework.Position;
import com.failip2.tictactoe.utility.GameConstants;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class StandardBoard implements Board {
    // we do linked list hash map since we then can get history for free, saves a little headache in winner calculation e.g.
    // Note: sequenced map so no need for type-cast.
    private SequencedMap<Position, Piece> board = new LinkedHashMap<>();

    @Override
    public boolean isOccupied(int x, int y) {
        // if there is a non-null mapping, then it is occupied
        // note: it's a record so equals works with new position.
        return board.get(new Position(x, y)) != null;
    }

    @Override
    public Piece getPiece(int x, int y) {
        return board.get(new Position(x, y));
    }

    @Override
    public void place(Piece p, int x, int y) {
        board.put(new Position(x, y), p);
    }

    @Override
    public int getAmountOfPieces(Piece p) {
        return (int) getStreamOfPiece(p)
                .count();
    }

    @Override
    public Map.Entry<Position, Piece> getLastPiecePlaced() {
        return board.lastEntry();
    }

    @Override
    public int getAmountOfPiecesAtRow(Piece p, int row) {
        return (int) getStreamOfPiece(p)
                .filter(kv -> kv.getKey().y() == row)
                .count();
    }

    @Override
    public int getAmountOfPiecesAtColumn(Piece p, int column) {
        return (int) getStreamOfPiece(p)
                .filter(kv -> kv.getKey().x() == column)
                .count();
    }

    @Override
    public boolean isBoardFull() {
        int size = GameConstants.GAME_BOARD_SIZE;
        return getAmountOfPieces() >= size*size;
    }

    private int getAmountOfPieces() {
        return board.size();
    }

    private Stream<Map.Entry<Position, Piece>> getStreamOfPiece(Piece p) {
        return board.entrySet().stream()
                .filter(kv -> kv.getValue() == p);
    }
}
