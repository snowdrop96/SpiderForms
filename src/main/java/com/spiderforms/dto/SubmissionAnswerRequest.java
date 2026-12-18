package com.spiderforms.dto;

import jakarta.validation.constraints.NotNull;

// This class represents a request to submit an answer for a specific form field.
public class SubmissionAnswerRequest {

    @NotNull
    private Long fieldId;

    @NotNull
    private String answerValue;

    public SubmissionAnswerRequest() {
    }

    public Long getFieldId() {
        return fieldId;
    }

    public void setFieldId(Long fieldId) {
        this.fieldId = fieldId;
    }

    public String getAnswerValue() {
        return answerValue;
    }

    public void setAnswerValue(String answerValue) {
        this.answerValue = answerValue;
    }

}
