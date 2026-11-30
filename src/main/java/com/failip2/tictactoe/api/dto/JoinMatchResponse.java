package com.failip2.tictactoe.api.dto;

public record JoinMatchResponse(String playerToken, String piece, MatchStateResponse match) {
}
