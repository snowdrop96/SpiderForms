package com.spiderforms.dto;

import java.time.LocalDateTime;

public class SubmissionFileResponse {

    private Long id;
    private String originalFileName;
    private String contentType;
    private LocalDateTime uploadedAt;

    public SubmissionFileResponse() {
    }

    public SubmissionFileResponse(
            Long id,
            String originalFileName,
            String contentType,
            LocalDateTime uploadedAt
    ) {
        this.id = id;
        this.originalFileName = originalFileName;
        this.contentType = contentType;
        this.uploadedAt = uploadedAt;
    }

    public Long getId() {
        return id;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

}
