package com.failip2.tictactoe.api.utility;

public class ApiException extends RuntimeException {
    private final int status;
    private final String error;

    public ApiException(int status, String error, String message) {
        super(message);          // getMessage() returns just the human-readable text
        this.status = status;
        this.error = error;
    }

    public int getStatus() { return status; }
    public String getError() { return error; }
}