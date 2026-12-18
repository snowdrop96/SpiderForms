package com.spiderforms.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

// This class represents a request to submit a form, containing the form ID and a list of answers.
public class FormSubmissionRequest {

    @NotNull
    private Long formId;

    @NotNull
    private List<@NotNull @Valid SubmissionAnswerRequest> answers;

    public FormSubmissionRequest() {
    }

    public Long getFormId() {
        return formId;
    }

    public void setFormId(Long formId) {
        this.formId = formId;
    }

    public List<SubmissionAnswerRequest> getAnswers() {
        return answers;
    }

    public void setAnswers(List<SubmissionAnswerRequest> answers) {
        this.answers = answers;
    }

}
