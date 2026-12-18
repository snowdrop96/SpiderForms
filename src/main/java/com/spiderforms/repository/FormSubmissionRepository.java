
package com.spiderforms.repository;

import com.spiderforms.entity.FormSubmission;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FormSubmissionRepository extends JpaRepository<FormSubmission, Long> {

    @EntityGraph(attributePaths = {"form", "student"})
    List<FormSubmission> findByForm_CreatedBy_LoginId(String loginId);

    @EntityGraph(attributePaths = {"form", "student"})
    List<FormSubmission> findByStudent_LoginId(String loginId);

    @EntityGraph(attributePaths = {"form", "student"})
    List<FormSubmission> findByForm_IdAndForm_CreatedBy_LoginId(
            Long formId,
            String loginId
    );

    @EntityGraph(attributePaths = {
            "form",
            "student",
            "currentRouteStep",
            "currentRouteStep.office"
    })
    List<FormSubmission>
    findByCurrentRouteStep_Office_IdAndStatusOrderBySubmittedAtAsc(
            Long officeId,
            String status
    );

    // Find submissions that have an approval-history entry for this office.
//    @EntityGraph(attributePaths = {"form", "student"})
//    List<FormSubmission>
//    findDistinctByHistory_OfficeName(String officeName);

    boolean existsByForm_Id(Long formId);
    boolean existsByStudent_Id(Long studentId);

    long countByForm_CreatedBy_LoginIdAndStatus(
            String loginId,
            String status
    );

    long countByCurrentRouteStep_Office_IdAndStatus(
            Long officeId,
            String status
    );

    boolean existsByForm_IdAndStudent_Id(Long formId, Long studentId);
}
