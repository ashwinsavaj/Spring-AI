package com.ashwin.springaihub.service;

import com.ashwin.springaihub.client.OpenAiClient;
import com.ashwin.springaihub.dto.ChatRequest;
import com.ashwin.springaihub.dto.ChatResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatServiceTest {

    @Test
    void returnsResponseFromOpenAiClient() {
        OpenAiClient client = mock(OpenAiClient.class);
        ChatService service = new ChatService(client);
        when(client.generateResponse("Explain dependency injection", null))
                .thenReturn(new OpenAiClient.OpenAiResult("gpt-6.2-astra", "resp_test", "It is a design pattern."));

        ChatResponse response = service.chat(new ChatRequest("Explain dependency injection", null));

        assertEquals(true, response.success());
        assertEquals("gpt-6.2-astra", response.model());
        assertEquals("resp_test", response.responseId());
        assertEquals("It is a design pattern.", response.response());
        verify(client).generateResponse("Explain dependency injection", null);
    }
}
