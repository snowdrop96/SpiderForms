package com.spiderforms.dto;

import java.time.LocalDateTime;

public class OfficePendingSubmissionResponse {

    private Long submissionId;
    private Long formId;
    private String formTitle;

    private String studentName;
    private String studentLoginId;

    private String status;
    private LocalDateTime submittedAt;

    private Integer currentStepOrder;
    private String officeFeedback;

    public OfficePendingSubmissionResponse(
            Long submissionId,
            Long formId,
            String formTitle,
            String studentName,
            String studentLoginId,
            String status,
            LocalDateTime submittedAt,
            Integer currentStepOrder,
            String officeFeedback) {

        this.submissionId = submissionId;
        this.formId = formId;
        this.formTitle = formTitle;
        this.studentName = studentName;
        this.studentLoginId = studentLoginId;
        this.status = status;
        this.submittedAt = submittedAt;
        this.currentStepOrder = currentStepOrder;
        this.officeFeedback = officeFeedback;
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public Long getFormId() {
        return formId;
    }

    public void setFormId(Long formId) {
        this.formId = formId;
    }

    public String getFormTitle() {
        return formTitle;
    }

    public void setFormTitle(String formTitle) {
        this.formTitle = formTitle;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getOfficeFeedback() {
        return officeFeedback;
    }

    public void setOfficeFeedback(String officeFeedback) {
        this.officeFeedback = officeFeedback;
    }

    public Integer getCurrentStepOrder() {
        return currentStepOrder;
    }

    public void setCurrentStepOrder(Integer currentStepOrder) {
        this.currentStepOrder = currentStepOrder;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStudentLoginId() {
        return studentLoginId;
    }

    public void setStudentLoginId(String studentLoginId) {
        this.studentLoginId = studentLoginId;
    }
}
