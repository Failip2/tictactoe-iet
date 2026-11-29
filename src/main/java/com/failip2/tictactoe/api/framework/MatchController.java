package com.failip2.tictactoe.api.framework;

import com.failip2.tictactoe.api.dto.CreateMatchRequest;
import com.failip2.tictactoe.api.dto.CreateMatchResponse;
import com.failip2.tictactoe.api.dto.JoinMatchRequest;
import com.failip2.tictactoe.api.dto.JoinMatchResponse;
import org.springframework.http.ResponseEntity;

public interface MatchController {
    ResponseEntity<CreateMatchResponse> createMatch(CreateMatchRequest request);

    ResponseEntity<JoinMatchResponse> joinMatch(JoinMatchRequest request);
}
