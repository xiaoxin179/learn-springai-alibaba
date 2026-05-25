package com.example.xiaoxin.controller;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.example.xiaoxin.model.AgentRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/graph")
public class GraphController {

    private final CompiledGraph customerServiceGraph;

    public GraphController(CompiledGraph customerServiceGraph) {
        this.customerServiceGraph = customerServiceGraph;
    }

    @GetMapping("/intro")
    public Map<String, Object> intro() {
        return Map.of(
                "graphType", "CompiledGraph",
                "stateDefinition", "KeyStrategyFactory",
                "routingStyle", "addConditionalEdges",
                "llmCallStyle", "ChatClient inside graph nodes"
        );
    }

    @PostMapping("/customer-service")
    public Map<String, Object> customerService(@RequestBody AgentRequest request) {
        RunnableConfig config = RunnableConfig.builder()
                .threadId(request.getSessionId() == null || request.getSessionId().isBlank() ? "graph-session" : request.getSessionId())
                .build();

        OverAllState state = customerServiceGraph.invoke(Map.of("input", request.getMessage()), config)
                .orElseThrow(() -> new IllegalStateException("Graph execution returned empty state"));

        return Map.of(
                "sessionId", config.threadId(),
                "input", request.getMessage(),
                "intent", state.value("intent").orElse("UNKNOWN"),
                "reply", state.value("reply").orElse(""),
                "trace", state.value("trace").orElse("")
        );
    }
}
