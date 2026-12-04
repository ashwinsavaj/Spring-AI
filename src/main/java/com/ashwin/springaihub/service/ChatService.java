package com.ashwin.springaihub.service;

import com.ashwin.springaihub.client.OpenAiClient;
import com.ashwin.springaihub.dto.ChatRequest;
import com.ashwin.springaihub.dto.ChatResponse;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final OpenAiClient openAiClient;

    public ChatService(OpenAiClient openAiClient) {
        this.openAiClient = openAiClient;
    }

    public ChatResponse chat(ChatRequest request) {
        OpenAiClient.OpenAiResult result = openAiClient.generateResponse(
                request.message(),
                request.model()
        );

        return new ChatResponse(
                true,
                result.model(),
                result.responseId(),
                result.text()
        );
    }
}
