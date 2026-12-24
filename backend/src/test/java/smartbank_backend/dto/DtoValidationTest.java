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

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {

        validatorFactory =
                Validation.buildDefaultValidatorFactory();

        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    // Test 1: Valid user request
    @Test
    void shouldAcceptValidUserRequest() {

        CreateUserRequest request = new CreateUserRequest();

        request.setFullName("Saket Chauhan");
        request.setEmail("saket@example.com");
        request.setPassword("TestPassword123");
        request.setPhoneNumber("9876543210");

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    // Test 2: Invalid user request
    @Test
    void shouldRejectInvalidUserRequest() {

        CreateUserRequest request = new CreateUserRequest();

        request.setFullName("");
        request.setEmail("invalid-email");
        request.setPassword("123");
        request.setPhoneNumber("abc");

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(violations.stream().anyMatch(
                v -> v.getPropertyPath().toString()
                        .equals("fullName")
        ));

        assertTrue(violations.stream().anyMatch(
                v -> v.getPropertyPath().toString()
                        .equals("email")
        ));

        assertTrue(violations.stream().anyMatch(
                v -> v.getPropertyPath().toString()
                        .equals("password")
        ));

        assertTrue(violations.stream().anyMatch(
                v -> v.getPropertyPath().toString()
                        .equals("phoneNumber")
        ));
    }

    // Test 3: Valid account request
    @Test
    void shouldAcceptValidAccountRequest() {

        CreateAccountRequest request =
                new CreateAccountRequest();

        request.setUserId(1L);
        request.setAccountType(AccountType.SAVINGS);

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    // Test 4: Invalid account request
    @Test
    void shouldRejectInvalidAccountRequest() {

        CreateAccountRequest request =
                new CreateAccountRequest();

        request.setUserId(-1L);
        request.setAccountType(null);

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
                v -> v.getPropertyPath().toString()
                        .equals("userId")
        ));

        assertTrue(violations.stream().anyMatch(
                v -> v.getPropertyPath().toString()
                        .equals("accountType")
        ));
    }
}