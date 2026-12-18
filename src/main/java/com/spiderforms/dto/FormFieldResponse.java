package com.spiderforms.dto;

import java.util.List;

public class FormFieldResponse {

    private Long id;
    private String label;
    private String fieldType;
    private boolean required;
    private List<String> options;

    public FormFieldResponse() {
    }

    public FormFieldResponse(
            Long id,
            String label,
            String fieldType,
            boolean required,
            List<String> options) {
        this.id = id;
        this.label = label;
        this.fieldType = fieldType;
        this.required = required;
        this.options = options;
    }

    public Long getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public String getFieldType() {
        return fieldType;
    }

    public boolean isRequired() {
        return required;
    }

    public List<String> getOptions() {
        return options;
    }

}
