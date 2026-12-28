package smartbank_backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import smartbank_backend.dto.request.CreateAccountRequest;
import smartbank_backend.dto.response.AccountResponse;

import smartbank_backend.enums.AccountStatus;
import smartbank_backend.enums.AccountType;

import smartbank_backend.exception.GlobalExceptionHandler;
import smartbank_backend.exception.ResourceNotFoundException;
import smartbank_backend.exception.UserNotActiveException;

import smartbank_backend.service.AccountService;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AccountControllerTest {

    private MockMvc mockMvc;

    private AccountService accountService;

    @BeforeEach
    void setUp() {

        accountService = mock(AccountService.class);

        mockMvc = MockMvcBuilders
                .standaloneSetup(
                        new AccountController(accountService)
                )
                .setControllerAdvice(
                        new GlobalExceptionHandler()
                )
                .build();
    }

    // Helper method: Sample account response
    private AccountResponse createAccountResponse(
            Long accountId,
            AccountType accountType) {

        AccountResponse response = new AccountResponse();

        response.setId(accountId);
        response.setUserId(120L);
        response.setAccountNumber(
                String.valueOf(100_000_000_000L + accountId)
        );
        response.setAccountType(accountType);
        response.setBalance(BigDecimal.ZERO);
        response.setCurrency("INR");
        response.setStatus(AccountStatus.ACTIVE);

        return response;
    }

    // Helper method: Valid account request
    private String validAccountRequest(Long userId) {

        return """
                {
                    "userId": %d,
                    "accountType": "SAVINGS"
                }
                """.formatted(userId);
    }

    // Test 1: Successful account creation
    @Test
    void shouldCreateAccountSuccessfully() throws Exception {

        when(accountService.createAccount(
                eq(120L),
                any(CreateAccountRequest.class)
        )).thenReturn(
                createAccountResponse(
                        45L, AccountType.SAVINGS
                )
        );

        mockMvc.perform(post("/api/users/120/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validAccountRequest(120L)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(45))
                .andExpect(jsonPath("$.userId").value(120))
                .andExpect(jsonPath("$.accountType")
                        .value("SAVINGS"))
                .andExpect(jsonPath("$.balance").value(0))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(accountService).createAccount(
                eq(120L),
                argThat(request ->
                        request.getAccountType()
                                == AccountType.SAVINGS)
        );
    }

    // Test 2: Fetch all user accounts
    @Test
    void shouldGetAllUserAccounts() throws Exception {

        when(accountService.getAccountsByUserId(120L))
                .thenReturn(List.of(
                        createAccountResponse(
                                45L, AccountType.SAVINGS
                        ),
                        createAccountResponse(
                                46L, AccountType.CURRENT
                        )
                ));

        mockMvc.perform(get("/api/users/120/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].accountType")
                        .value("SAVINGS"))
                .andExpect(jsonPath("$[1].accountType")
                        .value("CURRENT"));

        verify(accountService).getAccountsByUserId(120L);
    }

    // Test 3: Fetch particular account
    @Test
    void shouldGetAccountById() throws Exception {

        when(accountService.getAccountById(120L, 45L))
                .thenReturn(createAccountResponse(
                        45L, AccountType.SAVINGS
                ));

        mockMvc.perform(
                        get("/api/users/120/accounts/45")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(45))
                .andExpect(jsonPath("$.userId").value(120));

        verify(accountService).getAccountById(120L, 45L);
    }

    // Test 4: Missing account type
    @Test
    void shouldRejectMissingAccountType() throws Exception {

        String invalidRequest = """
                {
                    "userId": 120
                }
                """;

        mockMvc.perform(post("/api/users/120/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(
                        "$.validationErrors.accountType").exists());

        verifyNoInteractions(accountService);
    }

    // Test 5: Invalid account type enum
    @Test
    void shouldRejectInvalidAccountType() throws Exception {

        String invalidRequest = """
                {
                    "userId": 120,
                    "accountType": "INVALID"
                }
                """;

        mockMvc.perform(post("/api/users/120/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Invalid or malformed request body"));

        verifyNoInteractions(accountService);
    }

    // Test 6: Account creation for non-existent user
    @Test
    void shouldRejectAccountCreationForMissingUser()
            throws Exception {

        when(accountService.createAccount(
                eq(999L),
                any(CreateAccountRequest.class)
        )).thenThrow(
                new ResourceNotFoundException(
                        "User not found with ID: 999"
                )
        );

        mockMvc.perform(post("/api/users/999/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validAccountRequest(999L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("User not found with ID: 999"));
    }

    // Test 7: Account ownership mismatch
    @Test
    void shouldRejectAccountOwnershipMismatch()
            throws Exception {

        when(accountService.getAccountById(121L, 45L))
                .thenThrow(new ResourceNotFoundException(
                        "Account not found"
                ));

        mockMvc.perform(
                        get("/api/users/121/accounts/45")
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Account not found"))
                .andExpect(jsonPath("$.accountNumber")
                        .doesNotHaveJsonPath());
    }

    // Test 8: Account creation for inactive user
    @Test
    void shouldRejectAccountCreationForInactiveUser()
            throws Exception {

        when(accountService.createAccount(
                eq(120L),
                any(CreateAccountRequest.class)
        )).thenThrow(
                new UserNotActiveException(
                        "User account is not active"
                )
        );

        mockMvc.perform(post("/api/users/120/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validAccountRequest(120L)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("User account is not active"));
    }

    // Test 9: Invalid account ID
    @Test
    void shouldRejectInvalidAccountId() throws Exception {

        mockMvc.perform(
                        get("/api/users/120/accounts/-1")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(
                        "$.validationErrors.accountId").exists());

        verifyNoInteractions(accountService);
    }
}