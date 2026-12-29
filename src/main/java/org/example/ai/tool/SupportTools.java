package org.example.ai.tool;

import org.example.ai.approval.ApprovalRequest;
import org.example.ai.approval.ApprovalService;
import org.example.ai.approval.IssueType;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class SupportTools {

    private static final Logger log =
            LoggerFactory.getLogger(SupportTools.class);

    private final ApprovalService approvalService;

    public SupportTools(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @Tool(
            name = "request_support_ticket",
            description = """
            Submit a support ticket approval request
            for a specific customer order.

            Use DELIVERY_DELAY for delayed orders.

            Repeated requests for the same customer,
            order and issue type return the existing
            approval request.

            This tool does not create an actual ticket.
            Human approval is required.
            """
    )
    public ApprovalRequest requestSupportTicket(

            @ToolParam(description = "Unique customer ID")
            String customerId,

            @ToolParam(description = "Unique order ID")
            String orderId,

            @ToolParam(description = "Category of the support issue")
            IssueType issueType,

            @ToolParam(description = "Description of the issue")
            String description) {

        log.info(
                "AI TOOL: request_support_ticket " +
                        "customerId={} orderId={} issueType={}",
                customerId,
                orderId,
                issueType
        );

        return approvalService.requestTicket(
                customerId,
                orderId,
                issueType,
                description
        );
    }
}