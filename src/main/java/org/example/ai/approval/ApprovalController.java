package org.example.ai.approval;

import org.example.ai.support.SupportTicket;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @PostMapping("/{approvalId}/approve")
    public SupportTicket approve(
            @PathVariable String approvalId) {

        return approvalService.approve(approvalId);
    }
}