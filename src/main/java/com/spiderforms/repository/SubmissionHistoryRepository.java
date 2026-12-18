
package com.spiderforms.repository;

import com.spiderforms.entity.SubmissionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubmissionHistoryRepository
        extends JpaRepository<SubmissionHistory, Long> {

    List<SubmissionHistory> findBySubmission_IdOrderByChangedAtAsc(
            Long submissionId
    );

    // Count distinct submissions approved by this office.
    @Query("""
            SELECT COUNT(DISTINCT h.submission.id)
            FROM SubmissionHistory h
            WHERE h.changedBy = :officeLoginId
            AND h.action = 'APPROVED'
            """)
    long countApprovedByOffice(
            @Param("officeLoginId") String officeLoginId
    );

    // Count distinct submissions currently awaiting student corrections
    // because this office requested them.
    @Query("""
            SELECT COUNT(DISTINCT h.submission.id)
            FROM SubmissionHistory h
            JOIN h.submission s
            WHERE h.changedBy = :officeLoginId
            AND h.action = 'CORRECTION_REQUIRED'
            AND s.status = 'CORRECTION_REQUIRED'
            """)
    long countPendingCorrectionsByOffice(
            @Param("officeLoginId") String officeLoginId
    );
}
