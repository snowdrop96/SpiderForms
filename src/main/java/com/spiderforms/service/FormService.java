package com.spiderforms.service;

import com.spiderforms.dto.FormRequest;
import com.spiderforms.dto.FormResponse;
import com.spiderforms.entity.ApprovalRouteStep;
import com.spiderforms.entity.Form;
import com.spiderforms.entity.Role;
import com.spiderforms.entity.User;
import com.spiderforms.repository.ApprovalRouteStepRepository;
import com.spiderforms.repository.FormRepository;
import com.spiderforms.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Service
public class FormService {

    private final UserRepository userRepository;
    private final FormRepository formRepository;
    private final ApprovalRouteStepRepository approvalRouteStepRepository;

    public FormService(UserRepository userRepository, FormRepository formRepository, ApprovalRouteStepRepository approvalRouteStepRepository) {
        this.userRepository = userRepository;
        this.formRepository = formRepository;
        this.approvalRouteStepRepository = approvalRouteStepRepository;

    }

    @Transactional
    public Form createForm(FormRequest request, String officeLoginId) {

        User creator = userRepository.findByLoginId(officeLoginId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Office not found"));

        if (creator.getRole() != Role.OFFICE) {
            throw new IllegalArgumentException("Only an office can create a form");
        }

        List<Long> officeIds = request.getApprovalOfficeIds();

        if (officeIds == null || officeIds.isEmpty()) {
            throw new IllegalArgumentException("At least one approval office is required");
        }

        if (new HashSet<>(officeIds).size() != officeIds.size()) {
            throw new IllegalArgumentException("An office cannot appear twice in the approval route");
        }

        Form form = new Form();
        form.setTitle(request.getTitle());
        form.setDescription(request.getDescription());
        form.setCreatedBy(creator);
        form.setTargetDepartment(request.getTargetDepartment());
        form.setTargetYear(request.getTargetYear());
        form.setTargetCourse(request.getTargetCourse());

        // Save first so the form has a database ID.
        Form savedForm = formRepository.save(form);

        List<ApprovalRouteStep> routeSteps = new ArrayList<>();

        for (int i = 0; i < officeIds.size(); i++) {

            Long officeId = officeIds.get(i);

            if (officeId == null) {
                throw new IllegalArgumentException("Approval office ID cannot be null");
            }

            User routeOffice = userRepository.findById(officeId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Approval office not found: " + officeId));

            if (routeOffice.getRole() != Role.OFFICE) {
                throw new IllegalArgumentException(
                        "User is not an office account: " + officeId);
            }

            ApprovalRouteStep step = new ApprovalRouteStep();
            step.setForm(savedForm);
            step.setOffice(routeOffice);
            step.setStepOrder(i + 1);

            routeSteps.add(step);
        }

        approvalRouteStepRepository.saveAll(routeSteps);

        return savedForm;
    }

    public List<FormResponse> getFormResponsesCreatedBy(String officeLoginId) {
        return formRepository.findByCreatedBy_LoginId(officeLoginId)
                .stream()
                .map(form -> new FormResponse(form.getId(), form.getTitle(), form.getDescription()))
                .toList();
    }

    public List<FormResponse> getAvailableForms() {
        return formRepository.findAll()
                .stream()
                .map(form -> new FormResponse(
                        form.getId(),
                        form.getTitle(),
                        form.getDescription()
                ))
                .toList();
    }

    public List<FormResponse> getAvailableForms(String studentLoginId) {
        User student = userRepository.findByLoginId(studentLoginId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"));

        return formRepository.findFormsForStudent(
                        student.getDepartment(),
                        student.getYear(),
                        student.getCourse()
                )
                .stream()
                .map(form -> new FormResponse(
                        form.getId(),
                        form.getTitle(),
                        form.getDescription()
                ))
                .toList();
    }

}
