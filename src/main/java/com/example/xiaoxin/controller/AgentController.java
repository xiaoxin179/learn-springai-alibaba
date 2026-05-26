package com.example.xiaoxin.controller;

import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.example.xiaoxin.model.AgentRequest;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final ReactAgent assistantAgent;

    public AgentController(ReactAgent assistantAgent) {
        this.assistantAgent = assistantAgent;
    }

    @PostMapping("/react")
    public Map<String, Object> react(@RequestBody AgentRequest request) throws GraphRunnerException {
        RunnableConfig config = RunnableConfig.builder()
                .threadId(request.getSessionId() == null || request.getSessionId().isBlank() ? "react-session" : request.getSessionId())
                .build();

        AssistantMessage message = assistantAgent.call(request.getMessage(), config);
        return Map.of(
                "sessionId", config.threadId(),
                "agentType", "ReactAgent",
                "reply", message.getText()
        );
    }

    @GetMapping("/chat")
    public Map<String, Object> chat(
            @RequestParam String message,
            @RequestParam(required = false) String sessionId) throws GraphRunnerException {
        String threadId = (sessionId == null || sessionId.isBlank())
                ? "react-session-" + UUID.randomUUID()
                : sessionId;
        RunnableConfig config = RunnableConfig.builder().threadId(threadId).build();
        AssistantMessage reply = assistantAgent.call(message, config);
        return Map.of(
                "sessionId", threadId,
                "agentType", "ReactAgent",
                "reply", reply.getText()
        );
    }
}
