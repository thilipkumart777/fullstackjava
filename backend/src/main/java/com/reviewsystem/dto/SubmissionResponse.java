package com.reviewsystem.dto;

import com.reviewsystem.entity.Submission;
import com.reviewsystem.entity.SubmissionStatus;
import java.time.LocalDateTime;

public class SubmissionResponse {
    private Long id;
    private String title;
    private String description;
    private String submissionUrl;
    private SubmissionStatus status;
    private int resubmissionCount;
    private int remainingResubmissions;
    private String reviewerComment;
    private Long contributorId;
    private String contributorName;
    private String contributorEmail;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static SubmissionResponse fromEntity(Submission submission) {
        SubmissionResponse dto = new SubmissionResponse();
        dto.id = submission.getId();
        dto.title = submission.getTitle();
        dto.description = submission.getDescription();
        dto.submissionUrl = submission.getSubmissionUrl();
        dto.status = submission.getStatus();
        dto.resubmissionCount = submission.getResubmissionCount();
        dto.remainingResubmissions = Math.max(0, Submission.MAX_RESUBMISSIONS - submission.getResubmissionCount());
        dto.reviewerComment = submission.getReviewerComment();
        dto.contributorId = submission.getContributor().getId();
        dto.contributorName = submission.getContributor().getFullName();
        dto.contributorEmail = submission.getContributor().getEmail();
        dto.createdAt = submission.getCreatedAt();
        dto.updatedAt = submission.getUpdatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getSubmissionUrl() { return submissionUrl; }
    public SubmissionStatus getStatus() { return status; }
    public int getResubmissionCount() { return resubmissionCount; }
    public int getRemainingResubmissions() { return remainingResubmissions; }
    public String getReviewerComment() { return reviewerComment; }
    public Long getContributorId() { return contributorId; }
    public String getContributorName() { return contributorName; }
    public String getContributorEmail() { return contributorEmail; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
