package smartbank_backend.controller;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.Positive;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import smartbank_backend.dto.request.CreateUserRequest;
import smartbank_backend.dto.response.UserResponse;

import smartbank_backend.enums.Role;
import smartbank_backend.enums.UserStatus;

import smartbank_backend.exception.DuplicateResourceException;
import smartbank_backend.exception.GlobalExceptionHandler;
import smartbank_backend.exception.InvalidRequestException;
import smartbank_backend.exception.ResourceNotFoundException;

import smartbank_backend.service.UserService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserControllerTest {

    private MockMvc mockMvc;

    private UserService userService;

    @BeforeEach
    void setUp() {

        userService = mock(UserService.class);

        mockMvc = MockMvcBuilders
                .standaloneSetup(
                        new UserController(userService)
                )
                .setControllerAdvice(
                        new GlobalExceptionHandler()
                )
                .build();
    }

    // Helper method: Sample user response
    private UserResponse createUserResponse() {

        UserResponse response = new UserResponse();

        response.setId(120L);
        response.setFullName("Test User");
        response.setEmail("test@example.com");
        response.setPhoneNumber("9876506101");
        response.setRole(Role.CUSTOMER);
        response.setStatus(UserStatus.ACTIVE);

        return response;
    }

    // Helper method: Valid JSON request
    private String validUserRequest() {

        return """
                {
                    "fullName": "Test User",
                    "email": "test@example.com",
                    "password": "TestPassword@123",
                    "phoneNumber": "9876506101"
                }
                """;
    }

    // Test 1: Successful user registration
    @Test
    void shouldCreateUserSuccessfully() throws Exception {

        when(userService.createUser(
                any(CreateUserRequest.class)
        )).thenReturn(createUserResponse());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUserRequest()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(120))
                .andExpect(jsonPath("$.fullName").value("Test User"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.password")
                        .doesNotHaveJsonPath());

        verify(userService).createUser(
                any(CreateUserRequest.class)
        );
    }

    // Test 2: Fetch existing user
    @Test
    void shouldGetUserById() throws Exception {

        when(userService.getUserById(120L))
                .thenReturn(createUserResponse());

        mockMvc.perform(get("/api/users/120"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(120))
                .andExpect(jsonPath("$.email")
                        .value("test@example.com"))
                .andExpect(jsonPath("$.password")
                        .doesNotHaveJsonPath());

        verify(userService).getUserById(120L);
    }

    // Tests 3-4: Duplicate email and phone
    @ParameterizedTest
    @ValueSource(strings = {
            "Email already exists",
            "Phone number already exists"
    })
    void shouldRejectDuplicateUser(
            String message) throws Exception {

        when(userService.createUser(
                any(CreateUserRequest.class)
        )).thenThrow(
                new DuplicateResourceException(message)
        );

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUserRequest()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value(message));
    }

    // Test 5: Non-existent user
    @Test
    void shouldReturnNotFoundForMissingUser() throws Exception {

        when(userService.getUserById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "User not found with ID: 999"
                ));

        mockMvc.perform(get("/api/users/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("User not found with ID: 999"));
    }

    // Test 6: Invalid registration request
    @Test
    void shouldRejectInvalidUserRequest() throws Exception {

        String invalidRequest = """
                {
                    "fullName": "",
                    "email": "invalid-email",
                    "password": "123",
                    "phoneNumber": "abc"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(
                        "$.validationErrors.fullName").exists())
                .andExpect(jsonPath(
                        "$.validationErrors.email").exists())
                .andExpect(jsonPath(
                        "$.validationErrors.password").exists())
                .andExpect(jsonPath(
                        "$.validationErrors.phoneNumber").exists());

        verifyNoInteractions(userService);
    }

    // Tests 7-8: Negative and zero user ID
    @ParameterizedTest
    @ValueSource(longs = {-1L, 0L})
    void shouldRejectInvalidUserId(
            long userId) throws Exception {

        mockMvc.perform(get("/api/users/" + userId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath(
                        "$.validationErrors.userId").exists());

        verifyNoInteractions(userService);
    }

    // Test 9: Invalid request exception handling
    @Test
    void shouldHandleInvalidPasswordRequest() throws Exception {

        when(userService.createUser(
                any(CreateUserRequest.class)
        )).thenThrow(
                new InvalidRequestException(
                        "Password must not exceed 72 bytes"
                )
        );

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUserRequest()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Password must not exceed 72 bytes"));
    }

    // Test 10: Service-level input validation
    @Test
    void shouldHandleServiceInputValidation() throws Exception {

        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            ValidationFixture fixture =
                    new ValidationFixture();

            var violations = factory.getValidator()
                    .forExecutables()
                    .validateParameters(
                            fixture,
                            ValidationFixture.class.getMethod(
                                    "validateId", Long.class
                            ),
                            new Object[]{-1L}
                    );

            when(userService.getUserById(120L))
                    .thenThrow(new ConstraintViolationException(
                            violations
                    ));

            mockMvc.perform(get("/api/users/120"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Service input validation failed"));
        }
    }

    // Test 11: Internal return-value validation failure
    @Test
    void shouldHandleInternalValidationFailure() throws Exception {

        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            ValidationFixture fixture =
                    new ValidationFixture();

            var violations = factory.getValidator()
                    .forExecutables()
                    .validateReturnValue(
                            fixture,
                            ValidationFixture.class.getMethod(
                                    "invalidResult"
                            ),
                            -1L
                    );

            when(userService.getUserById(120L))
                    .thenThrow(new ConstraintViolationException(
                            violations
                    ));

            mockMvc.perform(get("/api/users/120"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.message")
                            .value("An internal server error occurred"))
                    .andExpect(jsonPath("$.trace")
                            .doesNotHaveJsonPath());
        }
    }

    // Test-only fixture for method validation
    public static class ValidationFixture {

        public void validateId(@Positive Long id) {
        }

        @Positive
        public Long invalidResult() {
            return -1L;
        }
    }
}