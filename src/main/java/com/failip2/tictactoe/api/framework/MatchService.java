package com.failip2.tictactoe.api.framework;

import com.failip2.tictactoe.api.dto.CreateMatchResponse;
import com.failip2.tictactoe.api.dto.JoinMatchResponse;
import com.failip2.tictactoe.api.dto.MatchStateResponse;

public interface MatchService {
    CreateMatchResponse createMatch(String playerName);

    JoinMatchResponse joinMatch(String code, String playerName);

    MatchStateResponse getMatch(String code);

    MatchStateResponse playMove(String code, String playerToken, Integer x, Integer y);
}
