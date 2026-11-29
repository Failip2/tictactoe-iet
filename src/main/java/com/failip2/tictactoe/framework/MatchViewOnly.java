package com.failip2.tictactoe.framework;

public interface MatchViewOnly {
    Player getPlayer(Piece piece);

    Player getWinner();

    Player getPlayerInTurn();

    Piece getPieceInTurn();

    GameState getGameState();

    BoardViewOnly getBoardView();
}
