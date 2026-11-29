package com.failip2.tictactoe.api.standard;

import com.failip2.tictactoe.api.dto.*;
import com.failip2.tictactoe.api.framework.MatchController;
import com.failip2.tictactoe.api.framework.MatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches")
public class StandardMatchController implements MatchController {
    private MatchService matchService;

    public StandardMatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @Override
    @PostMapping
    public ResponseEntity<CreateMatchResponse> createMatch(@RequestBody CreateMatchRequest request) {
        // simply return 201 for Created instead of 200, doesnt really matter but cleaner imo
        return ResponseEntity.status(201).body(matchService.createMatch(request.playerName()));
    }

    @Override
    @PostMapping("/{code}/players")
    public ResponseEntity<JoinMatchResponse> joinMatch(@PathVariable String code, @RequestBody JoinMatchRequest request) {
        // 201 again
        return ResponseEntity.status(201).body(matchService.joinMatch(code, request.playerName()));
    }

    @Override
    @GetMapping("/{code}")
    public MatchStateResponse getMatch(@PathVariable String code) {
        // 200 if OK
        return matchService.getMatch(code);
    }

    @Override
    @PostMapping("/{code}/moves")
    public MatchStateResponse playMove(@PathVariable String code, @RequestBody PlayMoveRequest request) {
        // 200 if OK
        return matchService.playMove(code, request.playerToken(), request.x(), request.y());
    }
}
