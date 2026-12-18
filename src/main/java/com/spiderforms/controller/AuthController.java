package com.spiderforms.controller;

import com.spiderforms.dto.LoginRequest;
import com.spiderforms.dto.LoginResponse;
import com.spiderforms.dto.StudentRegistrationRequest;
import com.spiderforms.entity.User;
import com.spiderforms.security.CustomerUserDetails;
import com.spiderforms.security.JwtService;
import com.spiderforms.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(UserService userService, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerStudent(
            @Valid @RequestBody StudentRegistrationRequest request
            ) {
        try {
            userService.registerStudent(
                    request.getName(),
                    request.getRollNumber(),
                    request.getPassword(),
                    request.getDepartment(),
                    request.getYear(),
                    request.getCourse()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body("Student registered successfully");
        } catch (IllegalArgumentException exception) {
            return ResponseEntity
                    .badRequest()
                    .body(exception.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        // Implement login logic here
        // For example, authenticate the user and generate a JWT token
        try{
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getLoginId(),
                            request.getPassword()
                    )
            );

            CustomerUserDetails userDeatils =
                    (CustomerUserDetails) authentication.getPrincipal();

            User user = userDeatils.getUser();
            String token = jwtService.generateToken(userDeatils);

            LoginResponse response = new LoginResponse(
                    "Login successful",
                    user.getLoginId(),
                    user.getName(),
                    user.getRole().name(),
                    token
            );

            return ResponseEntity.ok(response);
        } catch (DisabledException exception) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            "Your account has been deactivated. Please contact the administrator."
                    ));

        } catch (AuthenticationException exception) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message",
                            "Invalid login credentials"
                    ));
        }

    }
}