package com.reviewsystem.dto;

import com.reviewsystem.entity.SubmissionStatus;
import jakarta.validation.constraints.NotNull;

public class ReviewDecisionRequest {

    @NotNull(message = "Status decision is required (APPROVED or REJECTED)")
    private SubmissionStatus status;

    private String reviewerComment;

    public SubmissionStatus getStatus() { return status; }
    public void setStatus(SubmissionStatus status) { this.status = status; }

    public String getReviewerComment() { return reviewerComment; }
    public void setReviewerComment(String reviewerComment) { this.reviewerComment = reviewerComment; }
}
