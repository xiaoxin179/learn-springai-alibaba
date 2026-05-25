package com.example.xiaoxin.controller;

import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.example.xiaoxin.model.AgentRequest;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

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
}
