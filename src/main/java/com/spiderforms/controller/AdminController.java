package com.spiderforms.controller;

import com.spiderforms.dto.OfficeAccountRegistration;
import com.spiderforms.dto.OfficeResponse;
import com.spiderforms.dto.UserResponse;
import com.spiderforms.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }


    @GetMapping("/test")
    public String adminTest() {
        return "Admin access granted";
    }

    @PostMapping("/offices")
    public ResponseEntity<?> createOffice(
            @Valid @RequestBody OfficeAccountRegistration request) {

        try {
            userService.createOffice(
                    request.getName(),
                    request.getLoginId(),
                    request.getPassword()
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Office account created successfully");

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/offices")
    public ResponseEntity<List<OfficeResponse>> getAllOffices() {

        List<OfficeResponse> offices = userService.getAllOffices();

        return ResponseEntity.ok(offices);
    }

    @DeleteMapping("/offices/{loginId}")
    public ResponseEntity<?> deleteOffice(@PathVariable String loginId) {
        try {
            userService.deleteOffice(loginId);
            return ResponseEntity.ok("Office account deleted successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/student-years")
    public ResponseEntity<List<Integer>> getStudentYears(
            @RequestParam String department,
            @RequestParam(required = false) String course) {

        List<Integer> years = userService.getStudentYears(department, course);
        return ResponseEntity.ok(years);
    }


    @GetMapping("/student-courses")
    public ResponseEntity<List<String>> getAllStudentCourses() {
        List<String> courses = userService.getAllStudentCourses();
        return ResponseEntity.ok(courses);
    }

    @GetMapping("/departments-by-course")
    public ResponseEntity<List<String>> getDepartmentsByCourse(
            @RequestParam String course) {

        List<String> departments = userService.getDepartmentsByCourse(course);
        return ResponseEntity.ok(departments);
    }

    @GetMapping("/departments")
    public ResponseEntity<List<String>> getAllDepartments() {
        List<String> departments = userService.getAllDepartments();
        return ResponseEntity.ok(departments);
    }

    @GetMapping("/students")
    public ResponseEntity<List<UserResponse>> getAllStudents() {

        List<UserResponse> students = userService.getAllStudents();

        return ResponseEntity.ok(students);
    }

    @DeleteMapping("/students/{loginId}")
    public ResponseEntity<?> deleteStudent(
            @PathVariable String loginId) {

        try {
            userService.deleteStudent(loginId);

            return ResponseEntity.ok("Student account deleted successfully");

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }



    @PatchMapping("/students/{loginId}/reactivate")
    public ResponseEntity<?> reactivateStudent(
            @PathVariable String loginId) {

        try {
            userService.reactivateStudent(loginId);

            return ResponseEntity.ok(
                    "Student account reactivated successfully"
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }



}
