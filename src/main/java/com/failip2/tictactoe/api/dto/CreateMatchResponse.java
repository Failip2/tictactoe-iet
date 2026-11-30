package com.failip2.tictactoe.api.dto;

public record CreateMatchResponse(String inviteCode, String playerToken, String piece, MatchStateResponse match) {

}
