package com.failip2.tictactoe.api.dto;

import java.util.List;

public record MatchStateResponse(String inviteCode, String gameState, String[][] board, String currentTurn, String winner, List<PlayerResponse> players) {
}
