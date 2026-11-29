package com.failip2.tictactoe.api.framework;

import com.failip2.tictactoe.api.dto.*;
import org.springframework.http.ResponseEntity;

public interface MatchController {
    ResponseEntity<CreateMatchResponse> createMatch(CreateMatchRequest request);

    ResponseEntity<JoinMatchResponse> joinMatch(String code, JoinMatchRequest request);

    MatchStateResponse getMatch(String code);

    MatchStateResponse playMove(String code, PlayMoveRequest request);
}
