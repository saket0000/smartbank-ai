package smartbank_backend.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import smartbank_backend.dto.request.CreateUserRequest;
import smartbank_backend.dto.request.CreateAccountRequest;
import smartbank_backend.enums.AccountType;

import static org.junit.jupiter.api.Assertions.*;

class DtoValidationTest {

    private static ValidatorFactory factory;

    private static Validator validator;

    @BeforeAll
    static void setUp() {

        factory = Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }

    @AfterAll
    static void closeFactory() {

        factory.close();
    }

    // Helper method
    private CreateUserRequest createValidUserRequest() {

        CreateUserRequest request = new CreateUserRequest();

        request.setFullName("Test User");
        request.setEmail("test@example.com");
        request.setPassword("TestPassword123");
        request.setPhoneNumber("9100000001");

        return request;
    }

    // Test 1: Valid user details
    @Test
    void shouldAcceptValidUserRequest() {

        CreateUserRequest request = createValidUserRequest();

        assertTrue(
                validator.validate(request).isEmpty()
        );
    }

    // Test 2: Empty full name
    @Test
    void shouldRejectEmptyFullName() {

        CreateUserRequest request = createValidUserRequest();

        request.setFullName("");

        assertTrue(
                validator.validate(request)
                        .stream()
                        .anyMatch(violation ->
                                violation.getPropertyPath()
                                        .toString()
                                        .equals("fullName"))
        );
    }

    // Test 3: Invalid email address
    @Test
    void shouldRejectInvalidEmail() {

        CreateUserRequest request = createValidUserRequest();

        request.setEmail("invalid-email");

        assertTrue(
                validator.validate(request)
                        .stream()
                        .anyMatch(violation ->
                                violation.getPropertyPath()
                                        .toString()
                                        .equals("email"))
        );
    }

    // Test 4: Password is too short
    @Test
    void shouldRejectShortPassword() {

        CreateUserRequest request = createValidUserRequest();

        request.setPassword("123");

        assertTrue(
                validator.validate(request)
                        .stream()
                        .anyMatch(violation ->
                                violation.getPropertyPath()
                                        .toString()
                                        .equals("password"))
        );
    }

    // Test 5: Invalid phone number
    @Test
    void shouldRejectInvalidPhoneNumber() {

        CreateUserRequest request = createValidUserRequest();

        request.setPhoneNumber("abc123");

        assertTrue(
                validator.validate(request)
                        .stream()
                        .anyMatch(violation ->
                                violation.getPropertyPath()
                                        .toString()
                                        .equals("phoneNumber"))
        );
    }

    // Test 6: Null user details
    @Test
    void shouldRejectNullUserDetails() {

        CreateUserRequest request = new CreateUserRequest();

        assertEquals(
                4,
                validator.validate(request).size()
        );
    }

    // Test 7: Valid account type
    @Test
    void shouldAcceptValidAccountType() {

        CreateAccountRequest request =
                new CreateAccountRequest();

        request.setAccountType(AccountType.SAVINGS);

        assertTrue(
                validator.validate(request).isEmpty()
        );
    }

    // Test 8: Null account type
    @Test
    void shouldRejectNullAccountType() {

        CreateAccountRequest request =
                new CreateAccountRequest();

        assertTrue(
                validator.validate(request)
                        .stream()
                        .anyMatch(violation ->
                                violation.getPropertyPath()
                                        .toString()
                                        .equals("accountType"))
        );
    }
}