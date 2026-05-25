package com.example.xiaoxin.controller;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.content.Media;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class MultimodalController {

    private final ImageModel imageModel;
    private final EmbeddingModel embeddingModel;
    private final ChatClient chatClient;

    // 视觉模型专用 Options，统一配置 qwen-vl-max + multiModel=true
    private static final DashScopeChatOptions VL_OPTIONS = DashScopeChatOptions.builder()
            .withModel("qwen-vl-max")
            .withMultiModel(true)
            .build();

    public MultimodalController(ImageModel imageModel, EmbeddingModel embeddingModel,
                                DashScopeChatModel dashScopeChatModel) {
        this.imageModel = imageModel;
        this.embeddingModel = embeddingModel;
        this.chatClient = ChatClient.builder(dashScopeChatModel).build();
    }

    @GetMapping("/image")
    public Map<String, Object> image(@RequestParam String prompt) {
        ImageResponse response = imageModel.call(new ImagePrompt(prompt));
        if (response.getResults() == null || response.getResults().isEmpty()) {
            return Map.of("success", false, "message", "No image result returned.");
        }

        return Map.of(
                "success", true,
                "prompt", prompt,
                "url", response.getResults().get(0).getOutput().getUrl()
        );
    }

    @GetMapping("/embedding")
    public Map<String, Object> embedding(@RequestParam String text) {
        float[] vector = embeddingModel.embed(text);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("text", text);
        result.put("dimension", vector.length);
        result.put("preview", preview(vector, 8));
        return result;
    }

    @GetMapping("/vision")
    public Map<String, Object> vision(@RequestParam String imageUrl, @RequestParam String question) {
        try {
            Media media = Media.builder()
                    .mimeType(MimeTypeUtils.IMAGE_JPEG)
                    .data(URI.create(imageUrl))
                    .build();

            UserMessage message = UserMessage.builder()
                    .text(question)
                    .media(media)
                    .build();

            String content = chatClient.prompt()
                    .messages(message)
                    .options(VL_OPTIONS)
                    .call()
                    .content();

            return Map.of("success", true, "content", content);
        } catch (Exception e) {
            return Map.of("success", false, "message", e.getMessage());
        }
    }

    private List<Float> preview(float[] vector, int max) {
        int size = Math.min(vector.length, max);
        Float[] result = new Float[size];
        for (int i = 0; i < size; i++) {
            result[i] = vector[i];
        }
        return List.of(result);
    }
}
