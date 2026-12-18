package com.spiderforms.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class SubmissionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "submission_id", nullable = false)
    private FormSubmission submission;

    private String previousStatus;

    private String newStatus;

    @Column(length = 2000)
    private String feedback;

    private String changedBy;

    private LocalDateTime changedAt;

    @Column(nullable = true)
    private String action;

    private String officeName;

    private Integer stepOrder;

    public SubmissionHistory() {
    }

    public SubmissionHistory(FormSubmission submission, String previousStatus, String newStatus, String feedback, String changedBy, String action) {
        this.submission = submission;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.feedback = feedback;
        this.changedBy = changedBy;
        this.action=action;

    }


    @PrePersist
    protected void onCreate() {
        changedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public FormSubmission getSubmission() {
        return submission;
    }

    public void setSubmission(FormSubmission submission) {
        this.submission = submission;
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

    public void setOfficeName(String officeName) {
        this.officeName = officeName;
    }

    public Integer getStepOrder() {
        return stepOrder;
    }

    public void setStepOrder(Integer stepOrder) {
        this.stepOrder = stepOrder;
    }




}
