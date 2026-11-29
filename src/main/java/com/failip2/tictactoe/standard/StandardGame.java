package com.failip2.tictactoe.standard;

import com.failip2.tictactoe.framework.*;
import com.failip2.tictactoe.utility.GameConstants;

import java.util.Map;

public class StandardGame implements Game {
    private Board board;
    private Piece currentTurn;

    private WinChecker winChecker;
    private Piece winner;
    private GameState state;

    public StandardGame(Piece startingPiece) {
        this.board = new StandardBoard();
        this.currentTurn = startingPiece;
        this.winChecker = new StandardWinChecker();
        this.state = GameState.IN_PROGRESS;
    }

    @Override
    public Status playMove(int x, int y) {
        if (state != GameState.IN_PROGRESS) { return Status.GAME_NOT_IN_PROGRESS; }
        if (!isOnBoard(x, y)) { return Status.NOT_ON_BOARD; }
        if (board.isOccupied(x, y)) { return Status.ALREADY_OCCUPIED; }

        board.place(currentTurn, x, y);

        winner = findWinnerAfterMove();
        if (winner != null) {
            state = GameState.WON;
            return Status.WINNER_FOUND;
        }

        if (board.isBoardFull()) {
            state = GameState.DRAW;
            return Status.DRAW;
        }

        changeTurn();

        return Status.OK;
    }

    @Override
    public Piece getPieceInTurn() {
        return currentTurn;
    }

    /**
     * Checks for a winner on the Board.
     * Win condition: is there a line in any direction (diagonal included) of length {@link GameConstants#GAME_BOARD_SIZE}?
     * @return the winner; null if no winner.
     */
    @Override
    public Piece getWinner() {
        return winner;
    }

    @Override
    public GameState getGameState() {
        return state;
    }

    @Override
    public BoardViewOnly getBoardView() {
        return board;
    }

    private Piece findWinnerAfterMove() {
        Map.Entry<Position, Piece> lastPiece = board.getLastPiecePlaced();
        Position pos = lastPiece.getKey();

        return winChecker.findWinner(board, pos);
    }

    private boolean isOnBoard(int x, int y) {
        return (x >= 0 && x < GameConstants.GAME_BOARD_SIZE &&
                y >= 0 && y < GameConstants.GAME_BOARD_SIZE);
    }

    private void changeTurn() {
        currentTurn = currentTurn.opponent();
    }
}
