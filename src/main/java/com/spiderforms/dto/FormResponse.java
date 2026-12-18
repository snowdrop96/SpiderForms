package com.spiderforms.dto;

public class FormResponse {

    private Long id;
    private String title;
    private String description;

    public FormResponse() {
    }

    public FormResponse(Long id, String title, String description) {
        this.id = id;
        this.title = title;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

}
