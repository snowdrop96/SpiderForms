package com.spiderforms.service;

import com.spiderforms.dto.*;
import com.spiderforms.entity.*;
import com.spiderforms.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FormSubmissionService {

    public record SubmissionFileDownload(Resource resource, SubmissionFile file) {
    }

        @Value("${spiderforms.upload-dir}")
        private String uploadDir;


    private final FormRepository formRepository;
    private final FormFieldRepository formFieldRepository;
    private final FormSubmissionRepository formSubmissionRepository;
    private final SubmissionAnswerRepository submissionAnswerRepository;
    private final UserRepository userRepository;
    private final SubmissionHistoryRepository submissionHistoryRepository;
    private final SubmissionFileRepository submissionFileRepository;
    private final FileStorageService fileStorageService;
    private final ApprovalRouteStepRepository approvalRouteStepRepository;
    private final SubmissionFieldCorrectionRepository submissionFieldCorrectionRepository;

    public FormSubmissionService(
            FormRepository formRepository,
            FormFieldRepository formFieldRepository,
            FormSubmissionRepository formSubmissionRepository,
            SubmissionAnswerRepository submissionAnswerRepository,
            UserRepository userRepository,
            SubmissionHistoryRepository submissionHistoryRepository,
            SubmissionFileRepository submissionFileRepository,
            FileStorageService fileStorageService,
            ApprovalRouteStepRepository approvalRouteStepRepository,
            SubmissionFieldCorrectionRepository submissionFieldCorrectionRepository) {
        this.fileStorageService = fileStorageService;
        this.formRepository = formRepository;
        this.formFieldRepository = formFieldRepository;
        this.formSubmissionRepository = formSubmissionRepository;
        this.submissionAnswerRepository = submissionAnswerRepository;
        this.userRepository = userRepository;
        this.submissionHistoryRepository = submissionHistoryRepository;
        this.submissionFileRepository = submissionFileRepository;
        this.approvalRouteStepRepository=approvalRouteStepRepository;
        this.submissionFieldCorrectionRepository = submissionFieldCorrectionRepository;
    }

    @Transactional
    public Long submitForm(
            FormSubmissionRequest request,
            String studentLoginId) {

        User student = userRepository.findByLoginId(studentLoginId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"));

        if (student.getRole() != Role.STUDENT) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only students can submit forms");
        }

        Form form = formRepository.findById(request.getFormId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Form not found"));

        boolean availableToStudent =
                matchesTarget(form.getTargetDepartment(), student.getDepartment())
                        && (form.getTargetYear() == null
                        || form.getTargetYear().equals(student.getYear()))
                        && matchesTarget(form.getTargetCourse(), student.getCourse());

        if (!availableToStudent) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This form is not available to you");
        }

        // Prevent the same student from submitting the same form twice.
        boolean alreadySubmitted = formSubmissionRepository
                .existsByForm_IdAndStudent_Id(form.getId(), student.getId());

        if (alreadySubmitted) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already submitted this form");
        }


        List<FormField> fields =
                formFieldRepository.findByForm_Id(form.getId());

        List<SubmissionAnswerRequest> answers = request.getAnswers();

        if (answers == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Answers are required");
        }

        Set<Long> answeredFieldIds = new HashSet<>();

        for (SubmissionAnswerRequest answer : answers) {
            if (answer.getFieldId() == null
                    || !answeredFieldIds.add(answer.getFieldId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "A field cannot be answered more than once");
            }

            FormField field = formFieldRepository.findById(answer.getFieldId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Field not found"));

            if (!field.getForm().getId().equals(form.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Field does not belong to this form");
            }

            if (field.isRequired()
                    && (answer.getAnswerValue() == null
                    || answer.getAnswerValue().isBlank())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Required field cannot be empty: " + field.getLabel());
            }
        }



        for (FormField field : fields) {
            if (field.isRequired()
                    && !answeredFieldIds.contains(field.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Required field is missing: " + field.getLabel());
            }
        }

        // Find the first office in this form's approval route.
        ApprovalRouteStep firstStep = approvalRouteStepRepository
                .findFirstByForm_IdOrderByStepOrderAsc(form.getId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "This form has no approval route"));

        // Create the submission and assign its first route step.
        FormSubmission submission = new FormSubmission();
        submission.setForm(form);
        submission.setStudent(student);
        submission.setCurrentRouteStep(firstStep);
        submission.setStatus("PENDING");

        try {
            submission = formSubmissionRepository.saveAndFlush(submission);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already submitted this form"
            );
        }

        // Save the submitted answers.
        for (SubmissionAnswerRequest answer : answers) {
            FormField field = formFieldRepository.findById(answer.getFieldId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Field not found"));

            SubmissionAnswer savedAnswer = new SubmissionAnswer();
            savedAnswer.setSubmission(submission);
            savedAnswer.setField(field);
            savedAnswer.setAnswerValue(answer.getAnswerValue());

            submissionAnswerRepository.save(savedAnswer);
        }

        // Record the initial submission once, not once per answer.
        SubmissionHistory history = new SubmissionHistory();
        history.setSubmission(submission);
        history.setPreviousStatus(null);
        history.setNewStatus("PENDING");
        history.setFeedback(null);
        history.setChangedBy(studentLoginId);
        history.setChangedAt(LocalDateTime.now());
        history.setAction("SUBMITTED");
        history.setOfficeName("Student Submission");
        history.setStepOrder(0);

        submissionHistoryRepository.save(history);

        return submission.getId();
    }

    // Load the answers in bulk to avoid querying once per submission.
    @Transactional(readOnly = true)
    public List<FormSubmissionResponse> getSubmissionsForOffice(String officeLoginId) {
        List<FormSubmission> submissions =
                formSubmissionRepository.findByForm_CreatedBy_LoginId(officeLoginId);

        return toSubmissionResponses(submissions);
    }




    @Transactional
    public void updateSubmissionStatus(
            Long submissionId,
            String newStatus,
            String officeFeedback,
            String officeLoginId,
            List<OfficeSubmissionActionRequest.FieldCorrection> corrections) {

        if (!"APPROVED".equals(newStatus)
                && !"CORRECTION_REQUIRED".equals(newStatus)
                && !"REJECTED".equals(newStatus)) {
            throw new IllegalArgumentException("Invalid submission status");
        }

        FormSubmission submission = formSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Submission not found"));

        if (!"PENDING".equals(submission.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This submission is not awaiting office action");
        }

        ApprovalRouteStep currentStep = submission.getCurrentRouteStep();

        if (currentStep == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Submission has no current route step");
        }

        if (!currentStep.getOffice().getLoginId().equals(officeLoginId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot update this submission");
        }

        if ("REJECTED".equals(newStatus)) {
            if (officeFeedback == null || officeFeedback.isBlank()) {
                throw new IllegalArgumentException("A rejection reason is required");
            }

            submission.setStatus("REJECTED");
            submission.setOfficeFeedback(officeFeedback);

        } else if ("CORRECTION_REQUIRED".equals(newStatus)) {

            if (corrections == null || corrections.isEmpty()) {
                throw new IllegalArgumentException(
                        "Select at least one field requiring correction");
            }

            Set<Long> selectedFieldIds = new HashSet<>();

            submissionFieldCorrectionRepository
                    .deleteBySubmission_Id(submissionId);

            for (OfficeSubmissionActionRequest.FieldCorrection item : corrections) {

                if (item == null || item.getFieldId() == null) {
                    throw new IllegalArgumentException(
                            "Please select a valid field for correction");
                }

                if (item.getCorrectionReason() == null
                        || item.getCorrectionReason().isBlank()) {
                    throw new IllegalArgumentException(
                            "Please provide a correction reason for every selected field");
                }

                Long fieldId = item.getFieldId();

                if (!selectedFieldIds.add(fieldId)) {
                    throw new IllegalArgumentException(
                            "Duplicate correction field selected");
                }

                FormField field = formFieldRepository.findById(fieldId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Field not found"));

                if (!field.getForm().getId().equals(submission.getForm().getId())) {
                    throw new IllegalArgumentException(
                            "Field does not belong to this submission's form");
                }

                SubmissionFieldCorrection correction =
                        new SubmissionFieldCorrection();

                correction.setSubmission(submission);
                correction.setField(field);
                correction.setCorrectionReason(item.getCorrectionReason());
                correction.setCorrected(false);

                submissionFieldCorrectionRepository.save(correction);
            }

            submission.setStatus("CORRECTION_REQUIRED");
            submission.setOfficeFeedback(officeFeedback);

        } else {

            Optional<ApprovalRouteStep> nextStep =
                    approvalRouteStepRepository
                            .findFirstByForm_IdAndStepOrderGreaterThanOrderByStepOrderAsc(
                                    submission.getForm().getId(),
                                    currentStep.getStepOrder());

            if (nextStep.isPresent()) {
                submission.setCurrentRouteStep(nextStep.get());
                submission.setStatus("PENDING");
            } else {
                submission.setStatus("COMPLETED");
            }

            submission.setOfficeFeedback(officeFeedback);
        }

        formSubmissionRepository.save(submission);

        SubmissionHistory history = new SubmissionHistory();
        history.setSubmission(submission);
        history.setPreviousStatus("PENDING");
        history.setNewStatus(newStatus);
        history.setFeedback(officeFeedback);
        history.setChangedBy(officeLoginId);
        history.setChangedAt(LocalDateTime.now());
        history.setAction(newStatus);
        history.setOfficeName(currentStep.getOffice().getName());
        history.setStepOrder(currentStep.getStepOrder());

        submissionHistoryRepository.save(history);
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getOfficeDashboardStats(String officeLoginId) {

        User office = userRepository.findByLoginId(officeLoginId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Office not found"
                ));

        if (office.getRole() != Role.OFFICE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only offices can view dashboard statistics"
            );
        }

        Map<String, Long> stats = new HashMap<>();

        // Total forms created by this office
        stats.put("totalForms",
                formRepository.countByCreatedBy_LoginId(officeLoginId));

        // Pending submissions currently assigned to this office
        stats.put("pending",
                formSubmissionRepository.countByCurrentRouteStep_Office_IdAndStatus(
                        office.getId(), "PENDING"
                ));

        // Completed submissions for forms created by this office
        stats.put("completed",
                formSubmissionRepository.countByForm_CreatedBy_LoginIdAndStatus(
                        officeLoginId, "COMPLETED"
                ));

        // Rejected submissions for forms created by this office
        stats.put("rejected",
                formSubmissionRepository.countByForm_CreatedBy_LoginIdAndStatus(
                        officeLoginId, "REJECTED"
                ));

        // Submissions requiring corrections from this office
        stats.put("corrections",
                submissionHistoryRepository.countPendingCorrectionsByOffice(
                        officeLoginId
                ));

        return stats;
    }



    @Transactional(readOnly = true)
    public List<FormSubmissionResponse> getSubmissionsForStudent(String studentLoginId) {
        List<FormSubmission> submissions =
                formSubmissionRepository.findByStudent_LoginId(studentLoginId);

        return toSubmissionResponses(submissions);
    }


    @Transactional(readOnly = true)
    public List<SubmissionFieldCorrectionResponse> getStudentSubmissionCorrections(
            Long submissionId,
            String studentLoginId) {

        FormSubmission submission = formSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Submission not found"));

        // Verify that this submission belongs to the logged-in student.
        if (!submission.getStudent().getLoginId().equals(studentLoginId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access this submission");
        }

        if (!"CORRECTION_REQUIRED".equals(submission.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This submission does not require correction");
        }

        return submissionFieldCorrectionRepository
                .findBySubmission_Id(submissionId)
                .stream()
                .filter(correction -> !correction.isCorrected())
                .map(correction -> new SubmissionFieldCorrectionResponse(
                        correction.getField().getId(),
                        correction.getField().getLabel(),
                        correction.getCorrectionReason()
                ))
                .toList();
    }




    @Transactional
    public void resubmitForm(
            Long submissionId,
            FormSubmissionRequest request,
            String studentLoginId) {

        // 1. Find the submission.
        FormSubmission submission = formSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Submission not found"));

        // 2. Verify student ownership.
        if (!submission.getStudent().getLoginId().equals(studentLoginId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot update this submission");
        }

        // 3. Verify submission status.
        if (!"CORRECTION_REQUIRED".equals(submission.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This submission does not require correction");
        }

        // 4. Verify form ID.
        if (request.getFormId() == null ||
                !submission.getForm().getId().equals(request.getFormId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Form ID does not match this submission");
        }

        // 5. Get all correction requests.
        List<SubmissionFieldCorrection> allCorrections =
                submissionFieldCorrectionRepository
                        .findBySubmission_Id(submissionId);

        if (allCorrections.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No correction requests found");
        }

// Find corrections that are still pending.
        List<SubmissionFieldCorrection> corrections =
                allCorrections.stream()
                        .filter(correction -> !correction.isCorrected())
                        .toList();

// Separate pending file corrections from text corrections.
        List<SubmissionFieldCorrection> pendingFileCorrections =
                corrections.stream()
                        .filter(correction ->
                                "file".equalsIgnoreCase(
                                        correction.getField().getFieldType()))
                        .toList();

        if (!pendingFileCorrections.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please upload all requested replacement documents first");
        }

// Only text corrections need answers in this request.
        List<SubmissionFieldCorrection> pendingTextCorrections =
                corrections.stream()
                        .filter(correction ->
                                !"file".equalsIgnoreCase(
                                        correction.getField().getFieldType()))
                        .toList();

        // 6. Validate submitted text corrections.
        List<SubmissionAnswerRequest> submittedAnswers =
                request.getAnswers() == null
                        ? List.of()
                        : request.getAnswers();

        Set<Long> requestedFieldIds = pendingTextCorrections.stream()
                .map(correction -> correction.getField().getId())
                .collect(Collectors.toSet());

        Set<Long> submittedFieldIds = new HashSet<>();

        for (SubmissionAnswerRequest answerRequest : submittedAnswers) {

            Long fieldId = answerRequest.getFieldId();

            if (fieldId == null || !submittedFieldIds.add(fieldId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Missing or duplicate field ID");
            }

            if (!requestedFieldIds.contains(fieldId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "You cannot modify a field that was not requested for correction");
            }

            if (answerRequest.getAnswerValue() == null ||
                    answerRequest.getAnswerValue().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Please fill in all requested correction fields");
            }
        }

        // 7. Ensure the student submitted every requested field.
        if (!submittedFieldIds.equals(requestedFieldIds)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please submit all fields requested for correction");
        }

        // 8. Update only the requested answers.
        for (SubmissionAnswerRequest answerRequest : submittedAnswers) {

            Long fieldId = answerRequest.getFieldId();

            FormField field = formFieldRepository.findById(fieldId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Field not found"));

            if (!field.getForm().getId().equals(submission.getForm().getId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Field does not belong to this form");
            }

            SubmissionAnswer answer = submissionAnswerRepository
                    .findBySubmission_IdAndField_Id(submissionId, fieldId)
                    .orElseGet(() -> {
                        SubmissionAnswer newAnswer = new SubmissionAnswer();
                        newAnswer.setSubmission(submission);
                        newAnswer.setField(field);
                        return newAnswer;
                    });

            answer.setAnswerValue(answerRequest.getAnswerValue().trim());

            submissionAnswerRepository.save(answer);
        }

        // 9. Mark correction requests as completed.
        for (SubmissionFieldCorrection correction : corrections) {
            correction.setCorrected(true);
        }

        submissionFieldCorrectionRepository.saveAll(corrections);

        // 10. Update submission status.
        String previousStatus = submission.getStatus();

        submission.setStatus("PENDING");
        submission.setOfficeFeedback(null);

        formSubmissionRepository.save(submission);

        // 11. Save submission history.
        SubmissionHistory history = new SubmissionHistory();

        history.setSubmission(submission);
        history.setAction("RESUBMITTED");
        history.setPreviousStatus(previousStatus);
        history.setNewStatus("PENDING");
        history.setFeedback(null);
        history.setChangedBy(studentLoginId);
        history.setChangedAt(LocalDateTime.now());

        submissionHistoryRepository.save(history);
    }


    // use this method to get all submissions for a specific office and form
    @Transactional(readOnly = true)
    public List<FormSubmissionResponse> getSubmissionsForOfficeAndForm(
            Long formId,
            String officeLoginId) {

        List<FormSubmission> submissions =
                formSubmissionRepository
                        .findByForm_IdAndForm_CreatedBy_LoginId(
                                formId,
                                officeLoginId
                        );

        return toSubmissionResponses(submissions);
    }

    private List<FormSubmissionResponse> toSubmissionResponses(
            List<FormSubmission> submissions) {
        if (submissions.isEmpty()) {
            return List.of();
        }

        List<Long> submissionIds = submissions.stream()
                .map(FormSubmission::getId)
                .toList();

        Map<Long, List<SubmissionAnswerResponse>> answersBySubmission =
                submissionAnswerRepository
                        .findWithSubmissionAndFieldBySubmissionIds(submissionIds)
                        .stream()
                        .collect(Collectors.groupingBy(
                                answer -> answer.getSubmission().getId(),
                                Collectors.mapping(
                                        answer -> new SubmissionAnswerResponse(
                                                answer.getField().getLabel(),
                                                answer.getAnswerValue(),
                                                answer.getField().getId()),
                                        Collectors.toList())));

        return submissions.stream()
                .map(submission -> new FormSubmissionResponse(
                        submission.getId(),
                        submission.getForm().getId(),
                        submission.getForm().getTitle(),
                        submission.getStudent().getName(),
                        submission.getStudent().getLoginId(),
                        submission.getSubmittedAt(),
                        submission.getStatus(),
                        answersBySubmission.getOrDefault(
                                submission.getId(),
                                List.of()),
                        submission.getOfficeFeedback()))
                .toList();
    }

// use this method to get the submission history for a specific submission
    // This method retrieves the submission history for a specific form submission, identified by its submission ID. It checks if the caller (either a student or an office) is authorized to view the history and returns a list of SubmissionHistoryResponse objects, which include details about the status changes and feedback provided during the submission process.

    @Transactional(readOnly = true)
    public List<SubmissionHistoryResponse> getSubmissionHistory(
        Long submissionId,
        String callerLoginId
) {
    FormSubmission submission = formSubmissionRepository.findById(submissionId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Submission not found"));

    boolean isStudent = submission.getStudent()
            .getLoginId()
            .equals(callerLoginId);

    boolean isRouteOffice = approvalRouteStepRepository
            .existsByForm_IdAndOffice_LoginId(
                    submission.getForm().getId(),
                    callerLoginId);

    if (!isStudent && !isRouteOffice) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You are not allowed to view this submission history");
    }

        return submissionHistoryRepository
                .findBySubmission_IdOrderByChangedAtAsc(submissionId)
                .stream()
                .map(history -> new SubmissionHistoryResponse(
                        history.getAction(),
                        history.getPreviousStatus(),
                        history.getNewStatus(),
                        history.getFeedback(),
                        history.getChangedBy(),
                        history.getChangedAt(),
                        history.getOfficeName(),
                        history.getStepOrder()
                ))
                .toList();
}

// use this method to upload a file for a specific submission
// This method allows a student to upload a file associated with a specific form submission. It checks if the submission exists and if the student is authorized to upload the file. The file is then saved using the FileStorageService, and a new SubmissionFile entity is created and saved in the database, linking the uploaded file to the corresponding submission.

    @Transactional
    public void uploadSubmissionFile(
            Long submissionId,
            String studentLoginId,
            MultipartFile file
    ) {
        FormSubmission submission = formSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Submission not found"
                ));

        if (!submission.getStudent().getLoginId().equals(studentLoginId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot upload a file to this submission"
            );
        }

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select a file to upload"
            );
        }

        FileStorageService.StoredFile storedFile =
                fileStorageService.saveFile(file);

        try {
            SubmissionFile submissionFile = new SubmissionFile();
            submissionFile.setSubmission(submission);
            submissionFile.setStoredFileName(storedFile.fileName());
            submissionFile.setOriginalFileName(
                    sanitizeOriginalFileName(file.getOriginalFilename()));
            submissionFile.setContentType(storedFile.contentType());

            submissionFileRepository.save(submissionFile);

        } catch (RuntimeException exception) {
            fileStorageService.deleteFile(storedFile.fileName());
            throw exception;
        }
    }


    @Transactional
    public void replaceCorrectionFile(
            Long submissionId,
            Long fieldId,
            String studentLoginId,
            MultipartFile file) {

        FormSubmission submission = formSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Submission not found"));

        if (!submission.getStudent().getLoginId().equals(studentLoginId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot update this submission");
        }

        if (!"CORRECTION_REQUIRED".equals(submission.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This submission does not require correction");
        }

        SubmissionFieldCorrection correction =
                submissionFieldCorrectionRepository.findBySubmission_Id(submissionId)
                        .stream()
                        .filter(item ->
                                item.getField().getId().equals(fieldId)
                                        && !item.isCorrected())
                        .findFirst()
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "This field was not requested for correction"));

        FormField field = correction.getField();

        if (!"file".equalsIgnoreCase(field.getFieldType())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This correction field is not a file field");
        }

        List<SubmissionFile> oldFiles =
                submissionFileRepository
                        .findBySubmission_IdAndField_IdOrderByUploadedAtDesc(
                                submissionId, fieldId);

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select a replacement document");
        }

        FileStorageService.StoredFile storedFile =
                fileStorageService.saveFile(file);

        SubmissionFile newFile = new SubmissionFile();
        newFile.setSubmission(submission);
        newFile.setField(field);
        newFile.setStoredFileName(storedFile.fileName());
        newFile.setOriginalFileName(
                sanitizeOriginalFileName(file.getOriginalFilename()));
        newFile.setContentType(storedFile.contentType());

        try {
            submissionFileRepository.save(newFile);

            for (SubmissionFile oldFile : oldFiles) {
                submissionFileRepository.delete(oldFile);
            }

            submissionFileRepository.flush();

            for (SubmissionFile oldFile : oldFiles) {
                fileStorageService.deleteFile(oldFile.getStoredFileName());
            }

        } catch (RuntimeException exception) {
            fileStorageService.deleteFile(storedFile.fileName());
            throw exception;
        }

        // Mark this document correction as completed.
        correction.setCorrected(true);
        submissionFieldCorrectionRepository.save(correction);
    }


private String sanitizeOriginalFileName(String originalFileName) {
    if (originalFileName == null || originalFileName.isBlank()) {
        return "uploaded-file";
    }

    String fileName = originalFileName.replace('\\', '/');
    fileName = fileName.substring(fileName.lastIndexOf('/') + 1).trim();
    fileName = fileName.replaceAll("\\p{Cntrl}", "");

    if (fileName.isEmpty()) {
        return "uploaded-file";
    }

    return fileName.substring(0, Math.min(fileName.length(), 255));
}


    @Transactional(readOnly = true)
    public SubmissionFileDownload getSubmissionFileDownload(
            Long fileId,
            String callerLoginId) {
        SubmissionFile submissionFile = submissionFileRepository.findById(fileId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "File not found"));

        FormSubmission submission = submissionFile.getSubmission();

        if (!canAccessSubmissionFiles(submission, callerLoginId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access this file");
        }

        try {

            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path filePath = uploadPath
                    .resolve(submissionFile.getStoredFileName())
                    .normalize();

            if (!filePath.startsWith(uploadPath)) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Invalid file path");
            }

            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "File is missing or cannot be read");
            }

            return new SubmissionFileDownload(resource, submissionFile);
        } catch (MalformedURLException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not read uploaded file",
                    e);
        }
    }


    @Transactional(readOnly = true)
    public List<SubmissionFileResponse> getSubmissionFiles(
            Long submissionId,
            String callerLoginId) {

        FormSubmission submission = formSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Submission not found"));

        if (!canAccessSubmissionFiles(submission, callerLoginId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to view these files");
        }

        return submissionFileRepository.findBySubmission_Id(submissionId)
                .stream()
                .map(file -> new SubmissionFileResponse(
                        file.getId(),
                        file.getOriginalFileName(),
                        file.getContentType(),
                        file.getUploadedAt()
                ))
                .toList();
    }


    private boolean canAccessSubmissionFiles(
            FormSubmission submission,
            String callerLoginId) {
        boolean isStudent = submission.getStudent()
                .getLoginId()
                .equals(callerLoginId);

        boolean isFormOwner = submission.getForm()
                .getCreatedBy()
                .getLoginId()
                .equals(callerLoginId);

        boolean isApprovalOffice =
                approvalRouteStepRepository.existsByForm_IdAndOffice_LoginId(
                        submission.getForm().getId(),
                        callerLoginId);

        return isStudent || isFormOwner || isApprovalOffice;
    }

    private boolean matchesTarget(String target, String actual) {
        return target == null
                || (actual != null && target.trim().equalsIgnoreCase(actual.trim()));
    }

    @Transactional(readOnly = true)
    public List<OfficePendingSubmissionResponse> getPendingSubmissionsForOffice(
            String officeLoginId) {

        User office = userRepository.findByLoginId(officeLoginId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Office not found"));


        if (office.getRole() != Role.OFFICE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only offices can view this inbox"
            );
        }

        List<FormSubmission> submissions =
                formSubmissionRepository
                        .findByCurrentRouteStep_Office_IdAndStatusOrderBySubmittedAtAsc(
                                office.getId(), "PENDING");

        return submissions.stream()
                .map(submission -> new OfficePendingSubmissionResponse(
                        submission.getId(),
                        submission.getForm().getId(),
                        submission.getForm().getTitle(),
                        submission.getStudent().getName(),
                        submission.getStudent().getLoginId(),
                        submission.getStatus(),
                        submission.getSubmittedAt(),
                        submission.getCurrentRouteStep().getStepOrder(),
                        submission.getOfficeFeedback()
                ))
                .toList();
    }





}
