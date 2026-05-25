package com.example.xiaoxin.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatHistoryService {

    private final Map<String, List<Message>> history = new ConcurrentHashMap<>();
    private final ChatClient chatClient;

    public ChatHistoryService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String chat(String sessionId, String userMessage) {
        List<Message> messages = history.computeIfAbsent(sessionId, key -> new ArrayList<>());
        messages.add(new UserMessage(userMessage));

        AssistantMessage assistantMessage = chatClient.prompt()
                .messages(messages)
                .call()
                .chatResponse()
                .getResult()
                .getOutput();

        messages.add(assistantMessage);
        return assistantMessage.getText();
    }

    public List<Message> getHistory(String sessionId) {
        return history.getOrDefault(sessionId, List.of());
    }
}
