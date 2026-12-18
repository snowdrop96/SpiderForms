package com.spiderforms.dto;

public class LoginResponse {
    private String message;
    private String loginId;
    private String name;
    private String role;
    private String token;

    public LoginResponse() {

    }

    public LoginResponse(String message, String loginId, String name, String role,String token) {
        this.message = message;
        this.loginId = loginId;
        this.name = name;
        this.role = role;
        this.token = token;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getLoginId() {
        return loginId;
    }

    public void setLoginId(String loginId) {
        this.loginId = loginId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
