
package com.spiderforms.dto;

public class SubmissionFieldCorrectionResponse {

    private Long fieldId;
    private String fieldLabel;
    private String correctionReason;

    public SubmissionFieldCorrectionResponse(
            Long fieldId,
            String fieldLabel,
            String correctionReason) {
        this.fieldId = fieldId;
        this.fieldLabel = fieldLabel;
        this.correctionReason = correctionReason;
    }

    public Long getFieldId() {
        return fieldId;
    }

    public String getFieldLabel() {
        return fieldLabel;
    }

    public String getCorrectionReason() {
        return correctionReason;
    }
}
