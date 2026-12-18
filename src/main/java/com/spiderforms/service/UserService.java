package com.spiderforms.service;

import com.spiderforms.dto.ChangePasswordRequest;
import com.spiderforms.dto.OfficeResponse;
import com.spiderforms.dto.UpdateOfficeProfileRequest;
import com.spiderforms.dto.UserResponse;
import com.spiderforms.entity.Role;
import com.spiderforms.entity.User;
import com.spiderforms.repository.ApprovalRouteStepRepository;
import com.spiderforms.repository.FormRepository;
import com.spiderforms.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FormRepository formRepository;
    private final ApprovalRouteStepRepository approvalRouteStepRepository;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            FormRepository formRepository,
            ApprovalRouteStepRepository approvalRouteStepRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.formRepository = formRepository;
        this.approvalRouteStepRepository = approvalRouteStepRepository;
    }


    public User registerStudent(String name,
                                String rollNumber,
                                String rawPassword,
                                String department,
                                Integer year,
                                String course) {

        if (userRepository.existsByLoginId(rollNumber)) {
            throw new IllegalArgumentException("Roll number already registered");
        }

        User user = new User();

        user.setName(name);
        user.setLoginId(rollNumber);
        validatePasswordLength(rawPassword);
        user.setPassword(passwordEncoder.encode(rawPassword));

        user.setRole(Role.STUDENT);

        user.setDepartment(department);
        user.setYear(year);
        user.setCourse(course);

        return userRepository.save(user);
    }

    public User createOffice(String name,
                            String loginId,
                            String rawPassword) {

        if (userRepository.existsByLoginId(loginId)) {
            throw new IllegalArgumentException("Login ID already registered");
        }

        User office = new User();

        office.setName(name);
        office.setLoginId(loginId);
        validatePasswordLength(rawPassword);
        office.setPassword(passwordEncoder.encode(rawPassword));

        office.setRole(Role.OFFICE);

        return userRepository.save(office);
    }

    @Transactional
    public void deleteOffice(String loginId) {
        User office = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Account with login ID " + loginId + " does not exist"));

        if (office.getRole() != Role.OFFICE) {
            throw new IllegalArgumentException("Account with login ID " + loginId + " is not an office account");
        }

        if (formRepository.existsByCreatedBy_Id(office.getId())
                || approvalRouteStepRepository.existsByOffice_Id(office.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete an office that is assigned to forms or approval routes");
        }

        userRepository.delete(office);
    }

    public List<OfficeResponse> getAllOffices() {

        return userRepository.findAll()
                .stream()
                .filter(user -> user.getRole() == Role.OFFICE)
                .map(user -> new OfficeResponse(
                        user.getId(),
                        user.getName(),
                        user.getLoginId()
                ))
                .toList();
    }

    public List<String> getAllDepartments() {
        return userRepository.findDistinctStudentDepartments();
    }

    public List<String> getDepartmentsByCourse(String course) {
        if (course == null || course.isBlank()) {
            throw new IllegalArgumentException("Course is required");
        }

        return userRepository.findDistinctStudentDepartmentsByCourse(course);
    }

    public List<Integer> getStudentYears(String department, String course) {
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department is required");
        }

        return userRepository.findDistinctStudentYears(
                department,
                (course == null || course.isBlank()) ? null : course
        );
    }

    public List<String> getAllStudentCourses() {
        return userRepository.findAllDistinctStudentCourses();
    }



    private void validatePasswordLength(String rawPassword) {
        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Password must not exceed 72 UTF-8 bytes");
        }
    }

    public List<UserResponse> getAllStudents() {

        return userRepository.findAllStudents()
                .stream()
                .map(user -> new UserResponse(
                        user.getId(),
                        user.getName(),
                        user.getLoginId(),
                        user.getRole().name(),
                        user.getDepartment(),
                        user.getCourse(),
                        user.getYear(),
                        user.isActive()
                ))
                .toList();
    }


    @Transactional
    public void deleteStudent(String loginId) {

        User student = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student account not found"
                ));

        if (student.getRole() != Role.STUDENT) {
            throw new IllegalArgumentException(
                    "Only student accounts can be deactivated here"
            );
        }

        if (!student.isActive()) {
            throw new IllegalArgumentException(
                    "Student account is already deactivated"
            );
        }

        student.setActive(false);
        userRepository.save(student);
    }



    @Transactional
    public void reactivateStudent(String loginId) {

        User student = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student account not found"
                ));

        if (student.getRole() != Role.STUDENT) {
            throw new IllegalArgumentException(
                    "Only student accounts can be reactivated here"
            );
        }

        if (student.isActive()) {
            throw new IllegalArgumentException(
                    "Student account is already active"
            );
        }

        student.setActive(true);
        userRepository.save(student);
    }



    @Transactional(readOnly = true)
    public OfficeResponse getOfficeProfile(String loginId) {

        User office = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Office account not found"
                ));

        if (office.getRole() != Role.OFFICE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only office accounts can access this profile"
            );
        }

        return new OfficeResponse(
                office.getId(),
                office.getName(),
                office.getLoginId()
        );
    }


    @Transactional
    public OfficeResponse updateOfficeProfile(
            String loginId,
            UpdateOfficeProfileRequest request) {

        User office = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Office account not found"
                ));

        if (office.getRole() != Role.OFFICE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only office accounts can update this profile"
            );
        }

        if (request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }

        String updatedName = request.getName().trim();

        if (updatedName.length() > 100) {
            throw new IllegalArgumentException("Name cannot exceed 100 characters");
        }

        office.setName(updatedName);

        User savedOffice = userRepository.save(office);

        return new OfficeResponse(
                savedOffice.getId(),
                savedOffice.getName(),
                savedOffice.getLoginId()
        );
    }


    @Transactional
    public void changeOfficePassword(
            String loginId,
            ChangePasswordRequest request) {

        User office = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Office account not found"
                ));

        if (office.getRole() != Role.OFFICE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only office accounts can change passwords"
            );
        }

        if (request.getCurrentPassword() == null
                || request.getCurrentPassword().isBlank()) {
            throw new IllegalArgumentException("Current password is required");
        }

        if (request.getNewPassword() == null
                || request.getNewPassword().isBlank()) {
            throw new IllegalArgumentException("New password is required");
        }

        if (!passwordEncoder.matches(
                request.getCurrentPassword(), office.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        validatePasswordLength(request.getNewPassword());

        office.setPassword(passwordEncoder.encode(request.getNewPassword()));

        userRepository.save(office);
    }




}
