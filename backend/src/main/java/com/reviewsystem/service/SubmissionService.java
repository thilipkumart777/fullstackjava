package com.reviewsystem.service;

import com.reviewsystem.dto.CreateSubmissionRequest;
import com.reviewsystem.dto.ResubmitRequest;
import com.reviewsystem.dto.ReviewDecisionRequest;
import com.reviewsystem.dto.SubmissionResponse;
import com.reviewsystem.entity.Submission;
import com.reviewsystem.entity.SubmissionStatus;
import com.reviewsystem.entity.User;
import com.reviewsystem.exception.BusinessRuleException;
import com.reviewsystem.repository.SubmissionRepository;
import com.reviewsystem.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;

    public SubmissionService(SubmissionRepository submissionRepository, UserRepository userRepository) {
        this.submissionRepository = submissionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public SubmissionResponse createSubmission(String contributorEmail, CreateSubmissionRequest request) {
        User contributor = getUserByEmail(contributorEmail);

        Submission submission = new Submission();
        submission.setTitle(request.getTitle().trim());
        submission.setDescription(request.getDescription().trim());
        submission.setSubmissionUrl(request.getSubmissionUrl() != null ? request.getSubmissionUrl().trim() : null);
        submission.setStatus(SubmissionStatus.PENDING);
        submission.setResubmissionCount(0);
        submission.setContributor(contributor);

        Submission saved = submissionRepository.save(submission);
        return SubmissionResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<SubmissionResponse> getContributorSubmissions(String contributorEmail) {
        User contributor = getUserByEmail(contributorEmail);
        return submissionRepository.findByContributorIdOrderByUpdatedAtDesc(contributor.getId())
                .stream()
                .map(SubmissionResponse::fromEntity)
                .toList();
    }

    @Transactional
    public SubmissionResponse resubmit(Long submissionId, String contributorEmail, ResubmitRequest request) {
        User contributor = getUserByEmail(contributorEmail);

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new BusinessRuleException("Submission not found", HttpStatus.NOT_FOUND));

        if (!submission.getContributor().getId().equals(contributor.getId())) {
            throw new BusinessRuleException("You can only resubmit your own entries", HttpStatus.FORBIDDEN);
        }

        // CRITICAL BUSINESS RULE: Maximum of two resubmissions per entry
        if (submission.getResubmissionCount() >= Submission.MAX_RESUBMISSIONS) {
            throw new BusinessRuleException(
                    "Maximum resubmission limit (2) reached for this entry. Further resubmissions are rejected.",
                    HttpStatus.BAD_REQUEST
            );
        }

        submission.setTitle(request.getTitle().trim());
        submission.setDescription(request.getDescription().trim());
        submission.setSubmissionUrl(request.getSubmissionUrl() != null ? request.getSubmissionUrl().trim() : null);
        submission.setResubmissionCount(submission.getResubmissionCount() + 1);
        submission.setStatus(SubmissionStatus.PENDING);

        Submission updated = submissionRepository.save(submission);
        return SubmissionResponse.fromEntity(updated);
    }

    @Transactional(readOnly = true)
    public List<SubmissionResponse> getAllSubmissions() {
        return submissionRepository.findAllByOrderByUpdatedAtDesc()
                .stream()
                .map(SubmissionResponse::fromEntity)
                .toList();
    }

    @Transactional
    public SubmissionResponse reviewSubmission(Long submissionId, ReviewDecisionRequest request) {
        if (request.getStatus() != SubmissionStatus.APPROVED && request.getStatus() != SubmissionStatus.REJECTED) {
            throw new BusinessRuleException("Review status must be APPROVED or REJECTED", HttpStatus.BAD_REQUEST);
        }

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new BusinessRuleException("Submission not found", HttpStatus.NOT_FOUND));

        submission.setStatus(request.getStatus());
        submission.setReviewerComment(
                request.getReviewerComment() != null ? request.getReviewerComment().trim() : null
        );

        Submission updated = submissionRepository.save(submission);
        return SubmissionResponse.fromEntity(updated);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new BusinessRuleException("Authenticated user not found", HttpStatus.NOT_FOUND));
    }
}
