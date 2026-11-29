package com.failip2.tictactoe.framework;

public interface Match extends MatchViewOnly {
    Status playMove(int x, int y);
}
