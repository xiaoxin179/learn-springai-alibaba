package com.example.xiaoxin.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class StoreTools {

    @Tool(name = "lookup_order_status", description = "Look up order status by order number.")
    public String lookupOrderStatus(@ToolParam(description = "Order number such as ORD-1001") String orderNo) {
        return switch (orderNo.toUpperCase()) {
            case "ORD-1001" -> "Order ORD-1001 has been paid and is waiting for shipment.";
            case "ORD-1002" -> "Order ORD-1002 has been shipped and the package is on the way.";
            case "ORD-1003" -> "Order ORD-1003 has been delivered successfully.";
            default -> "Order " + orderNo + " was not found. Please verify the order number.";
        };
    }

    @Tool(name = "track_package", description = "Track package logistics by tracking number.")
    public String trackPackage(@ToolParam(description = "Tracking number such as SF123456") String trackingNo) {
        return "Tracking " + trackingNo + ": package left sorting center, next stop is destination city.";
    }

    @Tool(name = "get_refund_policy", description = "Explain the refund policy.")
    public String getRefundPolicy(@ToolParam(description = "Refund scenario, for example damaged, no longer needed, wrong item") String scenario) {
        return "Refund policy for " + scenario + ": submit a request within 7 days, upload evidence if needed, and wait for merchant review.";
    }
}
