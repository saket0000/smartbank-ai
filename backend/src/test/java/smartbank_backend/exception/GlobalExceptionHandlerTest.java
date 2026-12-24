package smartbank_backend.exception;

import jakarta.validation.Valid;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import org.springframework.http.MediaType;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.springframework.web.bind.annotation.*;

import smartbank_backend.dto.request.CreateUserRequest;
import smartbank_backend.dto.response.UserResponse;
import smartbank_backend.entity.User;
import smartbank_backend.mapper.UserMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(new TestController())
                .setControllerAdvice(
                        new GlobalExceptionHandler()
                )
                .build();
    }

    // Tests 1-5: Custom exception status mapping
    @ParameterizedTest
    @CsvSource({
            "not-found, 404, Resource not found",
            "duplicate, 409, Resource already exists",
            "balance, 400, Insufficient balance",
            "account-inactive, 409, Account is not active",
            "user-inactive, 409, User is not active"
    })
    void shouldHandleCustomExceptions(
            String type,
            int expectedStatus,
            String expectedMessage) throws Exception {

        mockMvc.perform(get("/test/errors/" + type))
                .andExpect(status().is(expectedStatus))
                .andExpect(jsonPath("$.status")
                        .value(expectedStatus))
                .andExpect(jsonPath("$.message")
                        .value(expectedMessage))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path")
                        .value("/test/errors/" + type));
    }

    // Test 6: DTO validation error
    @Test
    void shouldHandleValidationErrors() throws Exception {

        String invalidRequest = """
                {
                    "fullName": "",
                    "email": "invalid-email",
                    "password": "123",
                    "phoneNumber": "abc"
                }
                """;

        mockMvc.perform(post("/test/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("Request validation failed"))
                .andExpect(jsonPath(
                        "$.validationErrors.fullName").exists())
                .andExpect(jsonPath(
                        "$.validationErrors.email").exists())
                .andExpect(jsonPath(
                        "$.validationErrors.password").exists())
                .andExpect(jsonPath(
                        "$.validationErrors.phoneNumber").exists());
    }

    // Test 7: Invalid JSON request
    @Test
    void shouldHandleInvalidJson() throws Exception {

        mockMvc.perform(post("/test/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Invalid or malformed request body"));
    }

    // Test 8: Invalid parameter type
    @Test
    void shouldHandleTypeMismatch() throws Exception {

        mockMvc.perform(get("/test/users/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Invalid value for parameter: id"));
    }

    // Test 9: Password must not appear in JSON
    @Test
    void shouldNotExposePasswordInResponse() throws Exception {

        mockMvc.perform(get("/test/user-response"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName")
                        .value("Test User"))
                .andExpect(jsonPath("$.password")
                        .doesNotHaveJsonPath());
    }

    // Temporary controller used only for testing
    @RestController
    public class TestController {

        @GetMapping("/test/errors/{type}")
        public String throwException(
                @PathVariable("type") String type) {

            throw switch (type) {

                case "not-found" ->
                        new ResourceNotFoundException(
                                "Resource not found");

                case "duplicate" ->
                        new DuplicateResourceException(
                                "Resource already exists");

                case "balance" ->
                        new InsufficientBalanceException(
                                "Insufficient balance");

                case "account-inactive" ->
                        new AccountNotActiveException(
                                "Account is not active");

                case "user-inactive" ->
                        new UserNotActiveException(
                                "User is not active");

                default ->
                        new IllegalArgumentException(
                                "Unknown exception type");
            };
        }

        @PostMapping("/test/validate")
        public String validateRequest(
                @Valid @RequestBody CreateUserRequest request) {

            return "Valid request";
        }

        @GetMapping("/test/users/{id}")
        public Long getUser(
                @PathVariable("id") Long id) {

            return id;
        }

        @GetMapping("/test/user-response")
        public UserResponse getUserResponse() {

            User user = new User();

            user.setId(1L);
            user.setFullName("Test User");
            user.setPassword("TEST_ONLY");

            return new UserMapper().toResponse(user);
        }
    }
}