package com.example.xiaoxin.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public KnowledgeController(VectorStore vectorStore, ChatClient chatClient) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClient;
    }

    @GetMapping("/search")
    public Map<String, Object> search(@RequestParam String query) {
        List<Document> docs = vectorStore.similaritySearch(SearchRequest.builder().query(query).topK(3).build());
        return Map.of(
                "query", query,
                "documents", docs.stream().map(Document::getText).toList()
        );
    }

    @GetMapping("/rag")
    public Map<String, Object> rag(@RequestParam String question) {
        List<Document> docs = vectorStore.similaritySearch(SearchRequest.builder().query(question).topK(3).build());
        String context = docs.stream().map(Document::getText).reduce("", (a, b) -> a + "\n- " + b);
        String answer = chatClient.prompt()
                .user(("You are a Spring AI Alibaba tutor.\n"
                        + "Answer using only the retrieved context.\n"
                        + "If the context is insufficient, say so clearly.\n\n"
                        + "Context:\n%s\n\nQuestion:\n%s").formatted(context, question))
                .call()
                .content();
        return Map.of(
                "question", question,
                "context", docs.stream().map(Document::getText).toList(),
                "answer", answer
        );
    }
}
