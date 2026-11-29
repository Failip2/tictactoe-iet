package com.failip2.tictactoe.framework;

public interface Game {
    Status playMove(int x, int y);

    Piece getPieceInTurn();

    Piece getWinner();

    GameState getGameState();

    BoardViewOnly getBoardView();
}
