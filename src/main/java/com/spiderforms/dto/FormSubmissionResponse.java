package com.spiderforms.dto;

import java.time.LocalDateTime;
import java.util.List;

//Ofiice will be able to see the submission details of the student. The student will not be able to see the submission details after submission.
public class FormSubmissionResponse {

    private Long submissionId;
    private String formTitle;
    private String studentName;
    private String studentLoginId;
    private LocalDateTime submittedAt;
    private String status;
    private List<SubmissionAnswerResponse> answers;
    private String officeFeedback;
    private Long formId;

    public FormSubmissionResponse(
            Long submissionId,
            Long formId,
            String formTitle,
            String studentName,
            String studentLoginId,
            LocalDateTime submittedAt,
            String status,
            List<SubmissionAnswerResponse> answers,
            String officeFeedback
            ) {
        this.submissionId = submissionId;
        this.formId = formId;
        this.formTitle = formTitle;
        this.studentName = studentName;
        this.studentLoginId = studentLoginId;
        this.submittedAt = submittedAt;
        this.status = status;
        this.answers = answers;
        this.officeFeedback = officeFeedback;

    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public String getFormTitle() {
        return formTitle;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentLoginId() {
        return studentLoginId;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public String getStatus() {
        return status;
    }

    public String getOfficeFeedback() {
        return officeFeedback;
    }

    public List<SubmissionAnswerResponse> getAnswers() {
        return answers;
    }

    public Long getFormId() {
        return formId;
    }

}
