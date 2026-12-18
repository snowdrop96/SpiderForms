
package com.spiderforms.repository;

import com.spiderforms.entity.SubmissionFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubmissionFileRepository
        extends JpaRepository<SubmissionFile, Long> {

    List<SubmissionFile> findBySubmission_Id(Long submissionId);

    Optional<SubmissionFile> findBySubmission_IdAndField_Id(
            Long submissionId,
            Long fieldId
    );

    List<SubmissionFile> findBySubmission_IdAndField_IdOrderByUploadedAtDesc(
            Long submissionId,
            Long fieldId
    );
}
