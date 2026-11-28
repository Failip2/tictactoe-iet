package com.failip2.tictactoe.framework;

public enum Piece {
    X,
    O;

    public Piece opponent() {
        return this == X ? O : X;
    }
}
