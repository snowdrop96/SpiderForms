package com.spiderforms;

import com.spiderforms.entity.User;
import com.spiderforms.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FormFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Test
    void officeCanCreateFormAndEligibleStudentCanViewItsFields() throws Exception {
        String suffix = UUID.randomUUID().toString();
        String ownerLogin = "owner-" + suffix;
        String approverLogin = "approver-" + suffix;
        String studentLogin = "student-" + suffix;
        String formTitle = "Club form " + suffix;

        User owner = userService.createOffice("Form Owner", ownerLogin, "owner-password");
        User approver = userService.createOffice("Approver", approverLogin, "approver-password");
        userService.registerStudent(
                "Eligible Student",
                studentLogin,
                "student-password",
                "Robotics",
                2,
                "Engineering");

        MvcResult createResult = mockMvc.perform(post("/api/forms")
                        .with(user(ownerLogin).roles("OFFICE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "%s",
                                  "description": "Club application",
                                  "targetDepartment": "Robotics",
                                  "targetYear": 2,
                                  "targetCourse": "Engineering",
                                  "approvalOfficeIds": [%d]
                                }
                                """.formatted(formTitle, approver.getId())))
                .andExpect(status().isCreated())
                .andReturn();

        Matcher formIdMatcher = Pattern.compile("ID: (\\d+)")
                .matcher(createResult.getResponse().getContentAsString());
        org.junit.jupiter.api.Assertions.assertTrue(formIdMatcher.find());
        String formId = formIdMatcher.group(1);

        mockMvc.perform(post("/api/forms/{formId}/fields", formId)
                        .with(user(ownerLogin).roles("OFFICE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "label": "Reason for joining",
                                  "fieldType": "TEXT",
                                  "required": true
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/forms/available")
                        .with(user(studentLogin).roles("STUDENT")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(formTitle)));

        mockMvc.perform(get("/api/forms/{formId}/fields", formId)
                        .with(user(studentLogin).roles("STUDENT")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Reason for joining")));
    }

    @Test
    void studentOutsideFormAudienceCannotReadItsFields() throws Exception {
        String suffix = UUID.randomUUID().toString();
        String ownerLogin = "owner-" + suffix;
        String approverLogin = "approver-" + suffix;
        String studentLogin = "student-" + suffix;

        User owner = userService.createOffice("Form Owner", ownerLogin, "owner-password");
        User approver = userService.createOffice("Approver", approverLogin, "approver-password");
        userService.registerStudent(
                "Different Department Student",
                studentLogin,
                "student-password",
                "Arts",
                1,
                "History");

        MvcResult result = mockMvc.perform(post("/api/forms")
                        .with(user(ownerLogin).roles("OFFICE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Restricted form %s",
                                  "description": "Restricted",
                                  "targetDepartment": "Robotics",
                                  "targetYear": 2,
                                  "targetCourse": "Engineering",
                                  "approvalOfficeIds": [%d]
                                }
                                """.formatted(suffix, approver.getId())))
                .andExpect(status().isCreated())
                .andReturn();

        Matcher formIdMatcher = Pattern.compile("ID: (\\d+)")
                .matcher(result.getResponse().getContentAsString());
        org.junit.jupiter.api.Assertions.assertTrue(formIdMatcher.find());

        mockMvc.perform(get("/api/forms/{formId}/fields", formIdMatcher.group(1))
                        .with(user(studentLogin).roles("STUDENT")))
                .andExpect(status().isForbidden());
    }
}
