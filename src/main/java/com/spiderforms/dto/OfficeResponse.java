package com.spiderforms.dto;


public class OfficeResponse {

    private Long id;
    private String name;
    private String loginId;

    public OfficeResponse(Long id, String name, String loginId) {
        this.id = id;
        this.name = name;
        this.loginId = loginId;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLoginId() {
        return loginId;
    }
}
