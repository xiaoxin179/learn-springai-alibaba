package com.example.xiaoxin.config;

import com.alibaba.cloud.ai.graph.KeyStrategy;
import com.alibaba.cloud.ai.graph.KeyStrategyFactory;
import com.alibaba.cloud.ai.graph.state.strategy.AppendStrategy;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient.Builder chatClientBuilder(ChatModel chatModel) {
        return ChatClient.builder(chatModel);
    }

    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        VectorStore vectorStore = SimpleVectorStore.builder(embeddingModel).build();
        vectorStore.add(List.of(
                new Document("ChatClient is the high-level Spring AI API used for prompt building, user messages, multi-turn conversation, and streaming output."),
                new Document("Prompt templates are useful when you need reusable dynamic prompts with placeholders such as name, role, topic, or language."),
                new Document("Embedding converts text into vectors. VectorStore is used for similarity search, which is the technical foundation of RAG."),
                new Document("CompiledGraph is the executable form produced by StateGraph.compile(). It runs a workflow and returns the final state."),
                new Document("KeyStrategyFactory defines how graph state keys merge. ReplaceStrategy overwrites old values, while AppendStrategy accumulates list-like values."),
                new Document("ReactAgent is useful for tool calling, iterative reasoning, and agent-style interactions, but ChatClient is usually simpler for regular chat endpoints."),
                new Document("A beginner-friendly RAG pipeline is: prepare documents, generate embeddings, store vectors, search by similarity, then inject the retrieved context into a ChatClient prompt.")
        ));
        return vectorStore;
    }

    @Bean
    public KeyStrategyFactory customerServiceKeyStrategyFactory() {
        return () -> {
            Map<String, KeyStrategy> strategies = new HashMap<>();
            strategies.put("input", new ReplaceStrategy());
            strategies.put("intent", new ReplaceStrategy());
            strategies.put("city", new ReplaceStrategy());
            strategies.put("orderNo", new ReplaceStrategy());
            strategies.put("reply", new ReplaceStrategy());
            strategies.put("trace", new AppendStrategy());
            return strategies;
        };
    }
}
