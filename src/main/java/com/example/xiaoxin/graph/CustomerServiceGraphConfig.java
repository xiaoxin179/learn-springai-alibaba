package com.example.xiaoxin.graph;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.KeyStrategyFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.example.xiaoxin.tool.StoreTools;
import com.example.xiaoxin.tool.WeatherTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

import static com.alibaba.cloud.ai.graph.StateGraph.END;
import static com.alibaba.cloud.ai.graph.StateGraph.START;
import static com.alibaba.cloud.ai.graph.action.AsyncEdgeAction.edge_async;
import static com.alibaba.cloud.ai.graph.action.AsyncNodeAction.node_async;

@Configuration
public class CustomerServiceGraphConfig {

    @Bean
    public CompiledGraph customerServiceGraph(
            ChatClient chatClient,
            WeatherTools weatherTools,
            StoreTools storeTools,
            KeyStrategyFactory customerServiceKeyStrategyFactory) throws GraphStateException {

        StateGraph graph = new StateGraph("customer_service_graph", customerServiceKeyStrategyFactory);

        graph.addNode("classify_intent", node_async(state -> {
                    String input = state.value("input").map(Object::toString).orElse("");
                    String result = chatClient.prompt()
                            .user(("Classify the user intent and return only one label from this list:\n"
                                    + "CHAT\nWEATHER\nORDER\nREFUND\nFAQ\nOTHER\n\n"
                                    + "User input: %s").formatted(input))
                            .call()
                            .content();
                    return Map.of(
                            "intent", normalizeIntent(result),
                            "trace", List.of("classify_intent")
                    );
                }))
                .addNode("chat_node", node_async(state -> {
                    String input = state.value("input").map(Object::toString).orElse("");
                    String reply = chatClient.prompt()
                            .user("Reply to this greeting in simple Chinese: " + input)
                            .call()
                            .content();
                    return Map.of("reply", reply, "trace", List.of("chat_node"));
                }))
                .addNode("weather_node", node_async(state -> {
                    String input = state.value("input").map(Object::toString).orElse("");
                    String city = chatClient.prompt()
                            .user("Extract only the city name from: " + input)
                            .call()
                            .content()
                            .trim();
                    return Map.of(
                            "city", city,
                            "reply", weatherTools.getWeather(city),
                            "trace", List.of("weather_node")
                    );
                }))
                .addNode("order_node", node_async(state -> {
                    String input = state.value("input").map(Object::toString).orElse("");
                    String orderNo = chatClient.prompt()
                            .user("Extract only the order number from: " + input)
                            .call()
                            .content()
                            .trim();
                    return Map.of(
                            "orderNo", orderNo,
                            "reply", storeTools.lookupOrderStatus(orderNo),
                            "trace", List.of("order_node")
                    );
                }))
                .addNode("refund_node", node_async(state -> {
                    String input = state.value("input").map(Object::toString).orElse("");
                    String scenario = chatClient.prompt()
                            .user("Extract a short refund scenario phrase from: " + input)
                            .call()
                            .content()
                            .trim();
                    return Map.of(
                            "reply", storeTools.getRefundPolicy(scenario),
                            "trace", List.of("refund_node")
                    );
                }))
                .addNode("faq_node", node_async(state -> {
                    String input = state.value("input").map(Object::toString).orElse("");
                    String reply = chatClient.prompt()
                            .user(("You are an e-commerce FAQ bot. Answer using common customer service knowledge "
                                    + "about orders, logistics, invoice, and after-sales service. User question: %s")
                                    .formatted(input))
                            .call()
                            .content();
                    return Map.of("reply", reply, "trace", List.of("faq_node"));
                }))
                .addNode("other_node", node_async(state -> Map.of(
                        "reply", "This request is outside the automatic service scope. Please transfer to a human agent.",
                        "trace", List.of("other_node"))))
                .addEdge(START, "classify_intent")
                .addConditionalEdges(
                        "classify_intent",
                        edge_async(state -> state.value("intent").map(Object::toString).orElse("OTHER")),
                        Map.of(
                                "CHAT", "chat_node",
                                "WEATHER", "weather_node",
                                "ORDER", "order_node",
                                "REFUND", "refund_node",
                                "FAQ", "faq_node",
                                "OTHER", "other_node"
                        )
                )
                .addEdge("chat_node", END)
                .addEdge("weather_node", END)
                .addEdge("order_node", END)
                .addEdge("refund_node", END)
                .addEdge("faq_node", END)
                .addEdge("other_node", END);

        return graph.compile();
    }

    private static String normalizeIntent(String intent) {
        if (intent == null) {
            return "OTHER";
        }
        String normalized = intent.trim().toUpperCase();
        if (normalized.contains("WEATHER")) {
            return "WEATHER";
        }
        if (normalized.contains("ORDER")) {
            return "ORDER";
        }
        if (normalized.contains("REFUND")) {
            return "REFUND";
        }
        if (normalized.contains("FAQ")) {
            return "FAQ";
        }
        if (normalized.contains("CHAT")) {
            return "CHAT";
        }
        return "OTHER";
    }
}
