
package com.spiderforms.repository;

import com.spiderforms.entity.SubmissionFieldCorrection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubmissionFieldCorrectionRepository
        extends JpaRepository<SubmissionFieldCorrection, Long> {

    List<SubmissionFieldCorrection> findBySubmission_Id(Long submissionId);

    void deleteBySubmission_Id(Long submissionId);
}
