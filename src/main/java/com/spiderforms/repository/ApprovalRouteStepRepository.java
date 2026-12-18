package com.spiderforms.repository;

import com.spiderforms.entity.ApprovalRouteStep;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApprovalRouteStepRepository extends JpaRepository<ApprovalRouteStep, Long> {

    Optional<ApprovalRouteStep>
    findFirstByForm_IdAndStepOrderGreaterThanOrderByStepOrderAsc(
            Long formId,
            Integer currentStepOrder
    );

    Optional<ApprovalRouteStep> findFirstByForm_IdOrderByStepOrderAsc(Long formId);

    boolean existsByForm_IdAndOffice_LoginId(
            Long formId,
            String loginId);

    boolean existsByOffice_Id(Long officeId);

}
