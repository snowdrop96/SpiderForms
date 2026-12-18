
package com.spiderforms.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "submission_field_correction")
public class SubmissionFieldCorrection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "submission_id", nullable = false)
    private FormSubmission submission;

    @ManyToOne
    @JoinColumn(name = "field_id", nullable = false)
    private FormField field;

    @Column(length = 2000)
    private String correctionReason;

    @Column(nullable = false)
    private boolean corrected = false;

    public SubmissionFieldCorrection() {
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

    public FormField getField() {
        return field;
    }

    public void setField(FormField field) {
        this.field = field;
    }

    public String getCorrectionReason() {
        return correctionReason;
    }

    public void setCorrectionReason(String correctionReason) {
        this.correctionReason = correctionReason;
    }

    public boolean isCorrected() {
        return corrected;
    }

    public void setCorrected(boolean corrected) {
        this.corrected = corrected;
    }
}
