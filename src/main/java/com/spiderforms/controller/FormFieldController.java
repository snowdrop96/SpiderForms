package com.spiderforms.controller;

import com.spiderforms.dto.FormFieldRequest;
import com.spiderforms.service.FormFieldService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/forms")
public class FormFieldController {

    private final FormFieldService formFieldService;

    public FormFieldController(FormFieldService formFieldService) {
        this.formFieldService = formFieldService;
    }

    @PostMapping("/{formId}/fields")
    public ResponseEntity<String> addField(
            @PathVariable Long formId,
            @Valid @RequestBody FormFieldRequest request,
            Authentication authentication) {

        formFieldService.addField(
                formId,
                request,
                authentication.getName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Form field added successfully");
    }

    @GetMapping("/{formId}/fields")
    public ResponseEntity<?> getFields(
            @PathVariable Long formId,
            Authentication authentication) {
        return ResponseEntity.ok(
                formFieldService.getFieldsForForm(
                        formId,
                        authentication.getName())
        );
    }

}
