package com.spiderforms.controller;

import com.spiderforms.dto.*;
import com.spiderforms.entity.SubmissionFile;
import com.spiderforms.service.FormSubmissionService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/submissions")
public class FormSubmissionController {

    private final FormSubmissionService formSubmissionService;

    public FormSubmissionController(
            FormSubmissionService formSubmissionService) {
        this.formSubmissionService = formSubmissionService;
    }

    @PostMapping
    public ResponseEntity<Long> submitForm(
            @Valid @RequestBody FormSubmissionRequest request,
            Authentication authentication) {

        Long submissionId = formSubmissionService.submitForm(
                request,
                authentication.getName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(submissionId);
    }

    @GetMapping("/office")
    public List<FormSubmissionResponse> getOfficeSubmissions(
            Authentication authentication) {
        return formSubmissionService.getSubmissionsForOffice(
                authentication.getName()
        );
    }
// why patchmapping is used here instead of putmapping or postmapping
// PatchMapping is used here instead of PutMapping or PostMapping because we are updating a specific field (the status) of an existing resource (the form submission) rather than replacing the entire resource or creating a new one. Patch is intended for partial updates, while Put is typically used for full updates and Post is used for creating new resources. In this case, we only want to change the status of the submission without affecting other fields, making PatchMapping the appropriate choice.
    @PatchMapping("/{submissionId}/status")
    public ResponseEntity<String> updateSubmissionStatus(
            @PathVariable Long submissionId,
            @Valid @RequestBody SubmissionStatusRequest request,
            Authentication authentication) {

        formSubmissionService.updateSubmissionStatus(
                submissionId,
                request.getStatus(),
                request.getOfficeFeedback(),
                authentication.getName(),
                null
        );

        return ResponseEntity.ok("Submission status updated successfully");
    }


    @GetMapping("/{submissionId}/corrections")
    public ResponseEntity<List<SubmissionFieldCorrectionResponse>>
    getStudentSubmissionCorrections(
            @PathVariable Long submissionId,
            Authentication authentication) {

        List<SubmissionFieldCorrectionResponse> corrections =
                formSubmissionService.getStudentSubmissionCorrections(
                        submissionId,
                        authentication.getName()
                );

        return ResponseEntity.ok(corrections);
    }


    @GetMapping("/student")
    public List<FormSubmissionResponse> getStudentSubmissions(
            Authentication authentication) {
        return formSubmissionService.getSubmissionsForStudent(
                authentication.getName()
        );
    }

    @PutMapping("/{submissionId}/resubmit")
    public ResponseEntity<String> resubmitForm(
            @PathVariable Long submissionId,
            @Valid @RequestBody FormSubmissionRequest request,
            Authentication authentication) {

        formSubmissionService.resubmitForm(
                submissionId,
                request,
                authentication.getName()
        );

        return ResponseEntity.ok("Form resubmitted successfully");
    }

    @GetMapping("/office/form/{formId}")
    public List<FormSubmissionResponse> getOfficeFormSubmissions(
            @PathVariable Long formId,
            Authentication authentication) {

        return formSubmissionService.getSubmissionsForOfficeAndForm(
                formId,
                authentication.getName()
        );
    }

    @GetMapping("/{submissionId}/history")
    public List<SubmissionHistoryResponse> getSubmissionHistory(
            @PathVariable Long submissionId,
            Authentication authentication
    ) {
        return formSubmissionService.getSubmissionHistory(
                submissionId,
                authentication.getName()
        );
    }


    @PostMapping("/{submissionId}/files")
    public ResponseEntity<Void> uploadSubmissionFile(
            @PathVariable Long submissionId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication
    ) {
        formSubmissionService.uploadSubmissionFile(
                submissionId,
                authentication.getName(),
                file
        );

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/files/{fileId}/download")
    public ResponseEntity<Resource> downloadSubmissionFile(
            @PathVariable Long fileId,
            Authentication authentication
    ) {
        String callerLoginId = authentication.getName();

        FormSubmissionService.SubmissionFileDownload download =
                formSubmissionService.getSubmissionFileDownload(
                fileId,
                callerLoginId
        );
        Resource resource = download.resource();
        SubmissionFile submissionFile = download.file();

        MediaType contentType = MediaType.APPLICATION_OCTET_STREAM;
        String storedContentType = submissionFile.getContentType();

        if (storedContentType != null
                && Set.of("application/pdf", "image/jpeg", "image/png")
                .contains(storedContentType)) {
            contentType = MediaType.parseMediaType(storedContentType);
        }

        String downloadFileName = submissionFile.getOriginalFileName();
        if (downloadFileName == null || downloadFileName.isBlank()) {
            downloadFileName = "uploaded-file";
        }

        ContentDisposition contentDisposition = ContentDisposition
                .attachment()
                .filename(downloadFileName)
                .build();

        return ResponseEntity.ok()
                .contentType(contentType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        contentDisposition.toString()
                )
                .header("X-Content-Type-Options", "nosniff")
                .body(resource);
    }


    //
    @GetMapping("/{submissionId}/files")
    public ResponseEntity<List<SubmissionFileResponse>> getSubmissionFiles(
            @PathVariable Long submissionId,
            Authentication authentication) {

        List<SubmissionFileResponse> files =
                formSubmissionService.getSubmissionFiles(
                        submissionId,
                        authentication.getName()
                );

        return ResponseEntity.ok(files);
    }


    @PutMapping("/{submissionId}/files/{fieldId}/replace")
    public ResponseEntity<String> replaceCorrectionFile(
            @PathVariable Long submissionId,
            @PathVariable Long fieldId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        formSubmissionService.replaceCorrectionFile(
                submissionId,
                fieldId,
                authentication.getName(),
                file
        );

        return ResponseEntity.ok("Document replaced successfully");
    }


    @GetMapping("/office/submissions/pending")
    public List<OfficePendingSubmissionResponse> getPendingSubmissions(
            Authentication authentication) {

        String officeLoginId = authentication.getName();

        return formSubmissionService.getPendingSubmissionsForOffice(
                officeLoginId);
    }

    @GetMapping("/office/dashboard-stats")
    public ResponseEntity<Map<String, Long>> getOfficeDashboardStats(
            Authentication authentication) {

        Map<String, Long> stats =
                formSubmissionService.getOfficeDashboardStats(
                        authentication.getName()
                );

        return ResponseEntity.ok(stats);
    }



    @PutMapping("/office/submissions/{submissionId}/action")
    public ResponseEntity<String> updateSubmissionStatus(
            @PathVariable Long submissionId,
            @Valid @RequestBody OfficeSubmissionActionRequest request,
            Authentication authentication) {

        formSubmissionService.updateSubmissionStatus(
                submissionId,
                request.getStatus(),
                request.getFeedback(),
                authentication.getName(),
                request.getCorrections()
        );

        return ResponseEntity.ok("Submission updated successfully");
    }




}
