package com.spiderforms.dto;

import java.time.LocalDateTime;

public class SubmissionHistoryResponse {

    private String previousStatus;
    private String newStatus;
    private String feedback;
    private String changedBy;
    private LocalDateTime changedAt;
    private String action;

    private String officeName;
    private Integer stepOrder;

    public SubmissionHistoryResponse() {
    }

    public SubmissionHistoryResponse(
            String action,
            String previousStatus,
            String newStatus,
            String feedback,
            String changedBy,
            LocalDateTime changedAt,
            String officeName,
            Integer stepOrder
            ) {
        this.action = action;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.feedback = feedback;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
        this.officeName = officeName;
        this.stepOrder = stepOrder;

    }



    public String getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(String previousStatus) {
        this.previousStatus = previousStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getOfficeName() {
        return officeName;
    }

    public Integer getStepOrder() {
        return stepOrder;
    }

}
