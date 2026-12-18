package com.spiderforms.controller;

import com.spiderforms.dto.FormRequest;
import com.spiderforms.dto.FormResponse;
import com.spiderforms.entity.Form;
import com.spiderforms.service.FormService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/forms") public class FormController {
    
    private final FormService formService;
    
    public FormController(FormService formService) {
        this.formService = formService;
    }
    
    @PostMapping
    public ResponseEntity<String> createForm(
            @Valid @RequestBody FormRequest request,
            Authentication authentication
            ) {
        // Implement logic to create a form using the request data and authentication information
        // For example, you can extract the user details from the authentication object and associate the form with the authenticated user
        // Return a ResponseEntity with the created form or an appropriate response
         
        Form form = formService.createForm(request, authentication.getName());
        
        return ResponseEntity.status(HttpStatus.CREATED).body("form created Successfully with ID: " + form.getId());

        
    }

    @GetMapping("/mine")
    public ResponseEntity<List<FormResponse>> getMyForms(
            Authentication authentication) {

        List<FormResponse> forms =
                formService.getFormResponsesCreatedBy(authentication.getName());

        return ResponseEntity.ok(forms);
    }


    @GetMapping("/available")
    public ResponseEntity<List<FormResponse>> getAvailableForms(
            Authentication authentication) {

        return ResponseEntity.ok(
                formService.getAvailableForms(authentication.getName())
        );
    }
    
}
