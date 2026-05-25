package com.example.xiaoxin.controller;

import com.example.xiaoxin.service.ChatHistoryService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatClient chatClient;
    private final ChatHistoryService chatHistoryService;

    public ChatController(ChatClient chatClient, ChatHistoryService chatHistoryService) {
        this.chatClient = chatClient;
        this.chatHistoryService = chatHistoryService;
    }

    @GetMapping("/simple")
    public String simple(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    @GetMapping("/system")
    public String system(@RequestParam String role, @RequestParam String message) {
        return chatClient.prompt()
                .system("You are acting as: " + role + ". Keep your answer concise.")
                .user(message)
                .call()
                .content();
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }

    @GetMapping("/template")
    public String template(@RequestParam String name, @RequestParam String hobby) {
        return chatClient.prompt()
                .user(user -> user
                        .text("Please greet {name} in Chinese and mention that the hobby is {hobby}.")
                        .param("name", name)
                        .param("hobby", hobby))
                .call()
                .content();
    }

    @GetMapping("/history")
    public Map<String, Object> history(@RequestParam String sessionId, @RequestParam String message) {
        String reply = chatHistoryService.chat(sessionId, message);
        return Map.of(
                "sessionId", sessionId,
                "reply", reply,
                "historySize", chatHistoryService.getHistory(sessionId).size()
        );
    }
}
