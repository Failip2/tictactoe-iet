package com.failip2.tictactoe.framework;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface Board extends BoardViewOnly {
    void place(Piece p, int x, int y);
}
