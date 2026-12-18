
package com.spiderforms.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public class OfficeCorrectionRequest {

    @NotEmpty(message = "At least one field must be selected")
    @Valid
    private List<FieldCorrectionItem> corrections;

    public List<FieldCorrectionItem> getCorrections() {
        return corrections;
    }

    public void setCorrections(List<FieldCorrectionItem> corrections) {
        this.corrections = corrections;
    }

    public static class FieldCorrectionItem {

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
