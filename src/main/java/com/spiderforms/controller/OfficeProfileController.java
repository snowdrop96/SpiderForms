
package com.spiderforms.controller;

import com.spiderforms.dto.ChangePasswordRequest;
import com.spiderforms.dto.OfficeResponse;
import com.spiderforms.dto.UpdateOfficeProfileRequest;
import com.spiderforms.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/office/profile")
public class OfficeProfileController {

    private final UserService userService;

    public OfficeProfileController(UserService userService) {
        this.userService = userService;
    }

    // Get logged-in office profile
    @GetMapping
    public ResponseEntity<OfficeResponse> getProfile(
            Authentication authentication) {

        String loginId = authentication.getName();

        return ResponseEntity.ok(
                userService.getOfficeProfile(loginId)
        );
    }

    // Update office profile
    @PutMapping
    public ResponseEntity<OfficeResponse> updateProfile(
            @RequestBody UpdateOfficeProfileRequest request,
            Authentication authentication) {

        String loginId = authentication.getName();

        return ResponseEntity.ok(
                userService.updateOfficeProfile(loginId, request)
        );
    }

    // Change office password
    @PutMapping("/password")
    public ResponseEntity<Map<String, String>> changePassword(
            @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        String loginId = authentication.getName();

        userService.changeOfficePassword(loginId, request);

        return ResponseEntity.ok(
                Map.of("message", "Password changed successfully")
        );
    }
}
