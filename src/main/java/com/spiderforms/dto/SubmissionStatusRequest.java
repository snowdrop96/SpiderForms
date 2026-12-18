package com.spiderforms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// this is for office to update the status of a submission and send it back to the student but for that we need SubmissionStatusResponse class to send the status back to the student
public class SubmissionStatusRequest {

    @NotBlank
    @Pattern(regexp = "APPROVED|CORRECTION_REQUIRED|REJECTED",
            message = "Status must be APPROVED, CORRECTION_REQUIRED, or REJECTED")
    private String status;

    @Size(max = 2000)
    private String officeFeedback;

    public SubmissionStatusRequest() {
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

}
