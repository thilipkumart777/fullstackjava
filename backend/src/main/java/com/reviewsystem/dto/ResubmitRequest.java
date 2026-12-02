package com.reviewsystem.dto;

import jakarta.validation.constraints.NotBlank;

public class ResubmitRequest {

    @NotBlank(message = "Updated title is required")
    private String title;

    @NotBlank(message = "Updated description is required")
    private String description;

    private String submissionUrl;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSubmissionUrl() { return submissionUrl; }
    public void setSubmissionUrl(String submissionUrl) { this.submissionUrl = submissionUrl; }
}
