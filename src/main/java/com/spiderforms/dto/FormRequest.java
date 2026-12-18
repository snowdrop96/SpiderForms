package com.spiderforms.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

// for whom the form is intended
// This class represents a request to create or update a form, containing the title and description of the form.
// is this for office staff or students? This class is intended for both office staff and students. When creating or updating a form, the request can be made by office staff to define the form's title, description, and target audience (department, year, course). Students may also interact with forms, but they typically submit responses rather than create or update forms. The `FormRequest` class is used to encapsulate the necessary information for creating or updating a form in the system.
public class FormRequest {
    @NotBlank
    @Size(max = 150)
    private String title;

    @Size(max = 2000)
    private String description;

    @Size(max = 100)
    private String targetDepartment;

    @Min(1)
    private Integer targetYear;

    @Size(max = 100)
    private String targetCourse;

    @NotEmpty
    private List<@NotNull Long> approvalOfficeIds;


    public FormRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTargetDepartment() {
        return targetDepartment;
    }

    public void setTargetDepartment(String targetDepartment) {
        this.targetDepartment = targetDepartment;
    }

    public Integer getTargetYear() {
        return targetYear;
    }

    public void setTargetYear(Integer targetYear) {
        this.targetYear = targetYear;
    }

    public String getTargetCourse() {
        return targetCourse;
    }

    public void setTargetCourse(String targetCourse) {
        this.targetCourse = targetCourse;
    }

    public List<Long> getApprovalOfficeIds() {
        return approvalOfficeIds;
    }

    public void setApprovalOfficeIds(List<Long> approvalOfficeIds) {
        this.approvalOfficeIds = approvalOfficeIds;
    }


}
