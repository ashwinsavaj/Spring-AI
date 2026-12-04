package com.ashwin.springaihub.exception;

public class OpenAiClientException extends RuntimeException {

    private final int statusCode;

    public OpenAiClientException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public OpenAiClientException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 502;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
