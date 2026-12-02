package com.reviewsystem.controller;

import com.reviewsystem.dto.CreateSubmissionRequest;
import com.reviewsystem.dto.ResubmitRequest;
import com.reviewsystem.dto.ReviewDecisionRequest;
import com.reviewsystem.dto.SubmissionResponse;
import com.reviewsystem.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CONTRIBUTOR')")
    public ResponseEntity<SubmissionResponse> createSubmission(
            @Valid @RequestBody CreateSubmissionRequest request,
            Authentication authentication) {
        SubmissionResponse created = submissionService.createSubmission(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CONTRIBUTOR')")
    public ResponseEntity<List<SubmissionResponse>> getMySubmissions(Authentication authentication) {
        return ResponseEntity.ok(submissionService.getContributorSubmissions(authentication.getName()));
    }

    @PutMapping("/{id}/resubmit")
    @PreAuthorize("hasRole('CONTRIBUTOR')")
    public ResponseEntity<SubmissionResponse> resubmit(
            @PathVariable Long id,
            @Valid @RequestBody ResubmitRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(submissionService.resubmit(id, authentication.getName(), request));
    }

    @GetMapping
    @PreAuthorize("hasRole('REVIEWER')")
    public ResponseEntity<List<SubmissionResponse>> getAllSubmissions() {
        return ResponseEntity.ok(submissionService.getAllSubmissions());
    }

    @PatchMapping("/{id}/review")
    @PreAuthorize("hasRole('REVIEWER')")
    public ResponseEntity<SubmissionResponse> reviewSubmission(
            @PathVariable Long id,
            @Valid @RequestBody ReviewDecisionRequest request) {
        return ResponseEntity.ok(submissionService.reviewSubmission(id, request));
    }
}
