package com.sinu.invoiceguard.dto;

import jakarta.validation.constraints.NotBlank;

public class InvoiceReviewRequestDto {

    @NotBlank(message = "Reviewer name is required")
    private String reviewerName;

    @NotBlank(message = "Review reason is required")
    private String reason;

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}