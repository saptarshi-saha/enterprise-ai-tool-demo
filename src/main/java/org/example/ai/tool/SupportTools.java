package org.example.ai.tool;

import org.example.ai.approval.ApprovalRequest;
import org.example.ai.approval.ApprovalService;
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
            Submit a request to create a customer support ticket.
            This only creates a pending approval request.
            It does not create the actual support ticket.
            """
    )
    public ApprovalRequest requestSupportTicket(
            @ToolParam(description = "The unique customer ID")
            String customerId,

            @ToolParam(description = "Description of the customer's issue")
            String description) {
        log.info("AI TOOL: request_support_ticket customerId={} description={}",
                customerId, description);

        return approvalService.requestTicket(customerId, description);
    }
}