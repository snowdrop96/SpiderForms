
package com.spiderforms.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public class OfficeSubmissionActionRequest {

    @NotBlank
    @Pattern(
            regexp = "APPROVED|CORRECTION_REQUIRED|REJECTED",
            message = "Status must be APPROVED, CORRECTION_REQUIRED, or REJECTED"
    )
    private String status;

    @Size(max = 2000)
    private String feedback;

    @Valid
    private List<FieldCorrection> corrections;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public List<FieldCorrection> getCorrections() {
        return corrections;
    }

    public void setCorrections(List<FieldCorrection> corrections) {
        this.corrections = corrections;
    }

    public static class FieldCorrection {

        @NotNull(message = "Field ID is required")
        private Long fieldId;

        @NotBlank(message = "Correction reason is required")
        @Size(max = 2000)
        private String correctionReason;

        public Long getFieldId() {
            return fieldId;
        }

        public void setFieldId(Long fieldId) {
            this.fieldId = fieldId;
        }

        public String getCorrectionReason() {
            return correctionReason;
        }

        public void setCorrectionReason(String correctionReason) {
            this.correctionReason = correctionReason;
        }
    }
}
