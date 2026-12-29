package org.example.ai.approval;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(
            ApprovalService approvalService) {

        this.approvalService = approvalService;
    }

    @GetMapping("/{approvalId}")
    public ApprovalRequest get(
            @PathVariable String approvalId) {

        return approvalService.getApproval(approvalId);
    }

    @PostMapping("/{approvalId}/approve")
    public ApprovalRequest approve(
            @PathVariable String approvalId) {

        return approvalService.approve(approvalId);
    }

    @PostMapping("/{approvalId}/reject")
    public ApprovalRequest reject(
            @PathVariable String approvalId) {

        return approvalService.reject(approvalId);
    }
}