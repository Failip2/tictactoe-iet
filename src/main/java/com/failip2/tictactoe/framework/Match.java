package com.failip2.tictactoe.framework;

public interface Match {
    Status playMove(int x, int y);

    Player getPlayer(Piece piece);

    Player getWinner();

    Player getPlayerInTurn();

    GameState getGameState();
}
