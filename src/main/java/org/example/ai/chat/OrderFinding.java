package org.example.ai.chat;

public record OrderFinding(
        String orderId,
        String product,
        String status,
        String expectedDelivery
) {}