package com.failip2.tictactoe.api.dto;

public record PlayMoveRequest(String playerToken, Integer x, Integer y) {
}
