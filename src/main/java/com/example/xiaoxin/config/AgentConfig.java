package com.example.xiaoxin.config;

import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.checkpoint.savers.MemorySaver;
import com.example.xiaoxin.tool.StoreTools;
import com.example.xiaoxin.tool.WeatherTools;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {

    @Bean
    public ReactAgent assistantAgent(ChatModel chatModel, WeatherTools weatherTools, StoreTools storeTools) {
        return ReactAgent.builder()
                .name("assistant_agent")
                .model(chatModel)
                .instruction("You are a beginner-friendly business assistant. "
                        + "Use tools when users ask about weather, order status, logistics, or refund policy. "
                        + "Keep answers short, clear, and practical.")
                .methodTools(weatherTools, storeTools)
                .saver(new MemorySaver())
                .build();
    }
}
