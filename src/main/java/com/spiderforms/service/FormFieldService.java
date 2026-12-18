package com.spiderforms.service;

import com.spiderforms.dto.FormFieldRequest;
import com.spiderforms.dto.FormFieldResponse;
import com.spiderforms.entity.Form;
import com.spiderforms.entity.FormField;
import com.spiderforms.entity.Role;
import com.spiderforms.entity.User;
import com.spiderforms.repository.ApprovalRouteStepRepository;
import com.spiderforms.repository.FormFieldRepository;
import com.spiderforms.repository.FormRepository;
import com.spiderforms.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


@Service
public class FormFieldService {

    private final FormRepository formRepository;
    private final FormFieldRepository formFieldRepository;
    private final UserRepository userRepository;
    private final ApprovalRouteStepRepository approvalRouteStepRepository;

    public FormFieldService(
            FormRepository formRepository,
            FormFieldRepository formFieldRepository,
            UserRepository userRepository,
            ApprovalRouteStepRepository approvalRouteStepRepository) {
        this.formRepository = formRepository;
        this.formFieldRepository = formFieldRepository;
        this.userRepository = userRepository;
        this.approvalRouteStepRepository = approvalRouteStepRepository;
    }

    public FormField addField(
            Long formId,
            FormFieldRequest request,
            String officeLoginId) {

        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Form not found"));

        if (!form.getCreatedBy().getLoginId().equals(officeLoginId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only add fields to your own forms");
        }

        FormField field = new FormField();
        field.setLabel(request.getLabel());
        field.setFieldType(request.getFieldType());
        field.setRequired(request.isRequired());
        field.setForm(form);
        field.setOptions(request.getOptions());

        return formFieldRepository.save(field);
    }

    @Transactional(readOnly = true)
    public List<FormFieldResponse> getFieldsForForm(
            Long formId,
            String callerLoginId) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Form not found"));

        User caller = userRepository.findByLoginId(callerLoginId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        if (caller.getRole() == Role.STUDENT) {
            boolean availableToStudent =
                    matchesTarget(form.getTargetDepartment(), caller.getDepartment())
                            && (form.getTargetYear() == null
                            || form.getTargetYear().equals(caller.getYear()))
                            && matchesTarget(form.getTargetCourse(), caller.getCourse());

            if (!availableToStudent) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "This form is not available to you");
            }
        } else if (caller.getRole() == Role.OFFICE) {
            boolean isFormOwner = form.getCreatedBy()
                    .getLoginId()
                    .equals(callerLoginId);
            boolean isApprovalOffice =
                    approvalRouteStepRepository.existsByForm_IdAndOffice_LoginId(
                            formId,
                            callerLoginId);

            if (!isFormOwner && !isApprovalOffice) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You are not authorized to view this form");
            }
        }

        return formFieldRepository.findByForm_Id(formId)
                .stream()
                .map(field -> new FormFieldResponse(
                        field.getId(),
                        field.getLabel(),
                        field.getFieldType(),
                        field.isRequired(),
                        field.getOptions()
                ))
                .toList();
    }

    private boolean matchesTarget(String target, String actual) {
        return target == null
                || (actual != null && target.trim().equalsIgnoreCase(actual.trim()));
    }

}
