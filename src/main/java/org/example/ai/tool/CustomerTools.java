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
    private final ToolRetryExecutor retryExecutor;

    public CustomerTools(OrderService orderService, ToolRetryExecutor retryExecutor) {
        this.orderService = orderService;
        this.retryExecutor = retryExecutor;
    }

    @Tool(name = "get_orders",
            description = "Get all orders belonging to a customer")
    public List<Order> getOrders(
            @ToolParam(description = "The unique customer ID")
            String customerId) {

        log.info("AI TOOL: get_orders customerId={}", customerId);

        return orderService.getOrders(customerId);
    }

    @Tool(
            name = "get_order_status",
            description = """
        Get the status of a specific order.
        Check the success field before using the data.
        If success is false, inspect the error.
        """
    )
    public ToolResult<OrderStatus> getOrderStatus(
            @ToolParam(description = "Unique order ID")
            String orderId) {

        log.info(
                "AI TOOL: get_order_status orderId={}",
                orderId
        );

        if (orderId == null || orderId.isBlank()) {

            return ToolResult.failure(
                    "INVALID_INPUT",
                    "Order ID is required",
                    false
            );
        }

        OrderStatus status;
        try {

            status = retryExecutor.execute(
                    () -> orderService.getOrderStatus(orderId)
            );

        } catch (TemporaryToolException ex) {

            return ToolResult.failure(
                    "SERVICE_UNAVAILABLE",
                    "Order service is temporarily unavailable",
                    true
            );
        }

        if (status == null
                || "UNKNOWN".equalsIgnoreCase(status.status())) {

            return ToolResult.failure(
                    "ORDER_NOT_FOUND",
                    "The requested order was not found",
                    false
            );
        }

        return ToolResult.success(status);
    }
}