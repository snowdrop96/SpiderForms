
package com.spiderforms.dto;

public class UserResponse {

    private Long id;
    private String name;
    private String loginId;
    private String role;
    private String department;
    private String course;
    private Integer year;
    private boolean active;

    public UserResponse(
            Long id,
            String name,
            String loginId,
            String role,
            String department,
            String course,
            Integer year,
            boolean active) {
        this.id = id;
        this.name = name;
        this.loginId = loginId;
        this.role = role;
        this.department = department;
        this.course = course;
        this.year = year;
        this.active = active;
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

    public String getRole() {
        return role;
    }

    public String getDepartment() {
        return department;
    }

    public String getCourse() {
        return course;
    }

    public Integer getYear() {
        return year;
    }

    public boolean isActive() {
        return active;
    }
}
