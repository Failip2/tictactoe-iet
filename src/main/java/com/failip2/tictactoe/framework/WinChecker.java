package com.failip2.tictactoe.framework;

public interface WinChecker {
    Piece findWinner(Board board, Position lastMove);
}
