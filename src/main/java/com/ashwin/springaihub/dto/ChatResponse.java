package com.ashwin.springaihub.dto;

public record ChatResponse(
        boolean success,
        String model,
        String responseId,
        String response
) {
}
