package org.example.ai.tool;

import org.example.ai.order.Order;
import org.example.ai.order.OrderService;
import org.example.ai.order.OrderStatus;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class CustomerTools {
    private static final Logger log =
            LoggerFactory.getLogger(CustomerTools.class);

    private final OrderService orderService;

    public CustomerTools(OrderService orderService) {
        this.orderService = orderService;
    }

    @Tool(name = "get_orders",
            description = "Get all orders belonging to a customer")
    public List<Order> getOrders(
            @ToolParam(description = "The unique customer ID")
            String customerId) {

        log.info("AI TOOL: get_orders customerId={}", customerId);

        return orderService.getOrders(customerId);
    }

    @Tool(name = "get_order_status",
            description = "Get the status and expected delivery date for a specific order")
    public OrderStatus getOrderStatus(
            @ToolParam(description = "The unique order ID")
            String orderId) {

        log.info("AI TOOL: get_order_status orderId={}", orderId);

        return orderService.getOrderStatus(orderId);
    }
}