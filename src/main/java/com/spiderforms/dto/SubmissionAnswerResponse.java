package com.spiderforms.dto;


// This class represents the response for a submission answer, containing the field label and the corresponding answer value.
// so that it can be sent back to the client after a form submission.
//what does it can be sent to client mean and like who is client in this context? In this context, "client" refers to the front-end application or user interface that interacts with the back-end server. When a user submits a form, the server processes the submission and generates a response. The `SubmissionAnswerResponse` class is used to structure that response, which includes the label of the form field and the value provided by the user. This structured response is then sent back to the client (the front-end application) so that it can display the results or confirmation to the user.
public class SubmissionAnswerResponse {

    private String fieldLabel;
    private String answerValue;
    private Long fieldId;

    public SubmissionAnswerResponse(String fieldLabel, String answerValue, Long fieldId) {
        this.fieldLabel = fieldLabel;
        this.answerValue = answerValue;
        this.fieldId = fieldId;
    }

    public String getFieldLabel() {
        return fieldLabel;
    }

    public String getAnswerValue() {
        return answerValue;
    }

    public Long getFieldId() {
        return fieldId;
    }
}



