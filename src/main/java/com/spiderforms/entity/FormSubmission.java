package com.spiderforms.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "form_submission",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_form_submission_form_student",
                        columnNames = {"form_id", "student_id"}
                )
        }
) public class FormSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "form_id", nullable = false)
    private Form form;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne
    @JoinColumn(name = "current_route_step_id")
    private ApprovalRouteStep currentRouteStep;

    @Column(nullable = false)
    private LocalDateTime submittedAt;

    @Column(nullable = false)
    private String status = "PENDING";

    @Column(length = 2000)
    private String officeFeedback;

    public FormSubmission() {
    }

    @PrePersist
    public void setSubmissionTime() {
        submittedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Form getForm() {
        return form;
    }

    public void setForm(Form form) {
        this.form = form;
    }

    public User getStudent() {
        return student;
    }

    public void setStudent(User student) {
        this.student = student;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOfficeFeedback() {
        return officeFeedback;
    }

    public void setOfficeFeedback(String officeFeedback) {
        this.officeFeedback = officeFeedback;
    }

    public ApprovalRouteStep getCurrentRouteStep() {
        return currentRouteStep;
    }

    public void setCurrentRouteStep(ApprovalRouteStep currentRouteStep) {
        this.currentRouteStep = currentRouteStep;
    }
}
