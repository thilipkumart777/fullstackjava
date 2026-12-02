package com.reviewsystem.repository;

import com.reviewsystem.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByContributorIdOrderByUpdatedAtDesc(Long contributorId);
    List<Submission> findAllByOrderByUpdatedAtDesc();
}
