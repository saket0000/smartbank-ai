package smartbank_backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import smartbank_backend.dto.request.CreateAccountRequest;
import smartbank_backend.dto.response.AccountResponse;
import smartbank_backend.entity.Account;
import smartbank_backend.entity.User;
import smartbank_backend.enums.AccountStatus;
import smartbank_backend.enums.AccountType;
import smartbank_backend.enums.UserStatus;
import smartbank_backend.exception.ResourceNotFoundException;
import smartbank_backend.exception.UserNotActiveException;
import smartbank_backend.mapper.AccountMapper;
import smartbank_backend.repository.AccountRepository;
import smartbank_backend.repository.UserRepository;
import smartbank_backend.service.impl.AccountServiceImpl;
import smartbank_backend.util.AccountNumberGenerator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AccountNumberGenerator accountNumberGenerator;

    private AccountServiceImpl accountService;

    private User user;

    private CreateAccountRequest request;

    @BeforeEach
    void setUp() {

        accountService = new AccountServiceImpl(
                accountRepository,
                userRepository,
                new AccountMapper(),
                accountNumberGenerator
        );

        user = new User();

        user.setId(1L);
        user.setFullName("Test User");
        user.setStatus(UserStatus.ACTIVE);

        request = new CreateAccountRequest();

        request.setAccountType(AccountType.SAVINGS);
    }

    // Test 1: Successful account creation
    @Test
    void shouldCreateAccountSuccessfully() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(accountNumberGenerator.generate())
                .thenReturn("123456789012");

        when(accountRepository.existsByAccountNumber(
                "123456789012"))
                .thenReturn(false);

        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> {

                    Account account = invocation.getArgument(0);

                    account.setId(101L);
                    account.onCreate();

                    assertSame(user, account.getUser());

                    return account;
                });

        AccountResponse response =
                accountService.createAccount(1L, request);

        assertNotNull(response);

        assertEquals(101L, response.getId());

        assertEquals(
                "123456789012",
                response.getAccountNumber()
        );

        assertEquals(
                AccountType.SAVINGS,
                response.getAccountType()
        );

        assertEquals(
                BigDecimal.ZERO,
                response.getBalance()
        );

        assertEquals("INR", response.getCurrency());

        assertEquals(
                AccountStatus.ACTIVE,
                response.getStatus()
        );

        verify(accountRepository, times(1))
                .save(any(Account.class));
    }

    // Test 2: User does not exist
    @Test
    void shouldRejectAccountCreationWhenUserNotFound() {

        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> accountService.createAccount(999L, request)
        );

        verify(accountRepository, never())
                .save(any(Account.class));
    }

    // Test 3: User is inactive
    @Test
    void shouldRejectAccountCreationForInactiveUser() {

        user.setStatus(UserStatus.INACTIVE);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        assertThrows(
                UserNotActiveException.class,
                () -> accountService.createAccount(1L, request)
        );

        verify(accountRepository, never())
                .save(any(Account.class));
    }

    // Test 4: Regenerate duplicate account number
    @Test
    void shouldRegenerateDuplicateAccountNumber() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(accountNumberGenerator.generate())
                .thenReturn(
                        "123456789012",
                        "987654321012"
                );

        when(accountRepository.existsByAccountNumber(
                "123456789012"))
                .thenReturn(true);

        when(accountRepository.existsByAccountNumber(
                "987654321012"))
                .thenReturn(false);

        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> {

                    Account account = invocation.getArgument(0);

                    account.setId(101L);
                    account.onCreate();

                    return account;
                });

        AccountResponse response =
                accountService.createAccount(1L, request);

        assertEquals(
                "987654321012",
                response.getAccountNumber()
        );

        verify(accountNumberGenerator, times(2))
                .generate();
    }

    // Test 5: All account numbers are duplicates
    @Test
    void shouldThrowExceptionWhenGenerationAttemptsExhausted() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(accountNumberGenerator.generate())
                .thenReturn("123456789012");

        when(accountRepository.existsByAccountNumber(
                "123456789012"))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> accountService.createAccount(1L, request)
        );

        verify(accountNumberGenerator, times(10))
                .generate();

        verify(accountRepository, never())
                .save(any(Account.class));
    }

    // Test 6: Retrieve existing account
    @Test
    void shouldReturnAccountById() {

        Account account = createTestAccount();

        when(accountRepository.findByIdAndUser_Id(
                101L, 1L))
                .thenReturn(Optional.of(account));

        AccountResponse response =
                accountService.getAccountById(1L, 101L);

        assertNotNull(response);

        assertEquals(101L, response.getId());

        assertEquals(
                "123456789012",
                response.getAccountNumber()
        );
    }

    // Test 7: Reject access to another user's account
    @Test
    void shouldRejectAccessToAnotherUsersAccount() {

        when(accountRepository.findByIdAndUser_Id(
                101L, 2L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> accountService.getAccountById(2L, 101L)
        );
    }

    // Test 8: Retrieve all user accounts
    @Test
    void shouldReturnAllAccountsByUserId() {

        Account account = createTestAccount();

        when(userRepository.existsById(1L))
                .thenReturn(true);

        when(accountRepository.findByUser_Id(1L))
                .thenReturn(List.of(account));

        List<AccountResponse> response =
                accountService.getAccountsByUserId(1L);

        assertNotNull(response);

        assertEquals(1, response.size());

        assertEquals(
                101L,
                response.get(0).getId()
        );
    }

    // Test 9: User does not exist
    @Test
    void shouldRejectAccountRetrievalForUnknownUser() {

        when(userRepository.existsById(999L))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> accountService.getAccountsByUserId(999L)
        );

        verify(accountRepository, never())
                .findByUser_Id(anyLong());
    }

    // Helper method
    private Account createTestAccount() {

        Account account = new Account();

        account.setId(101L);
        account.setUser(user);
        account.setAccountNumber("123456789012");
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(new BigDecimal("5000.00"));
        account.setCurrency("INR");
        account.setStatus(AccountStatus.ACTIVE);
        account.onCreate();

        return account;
    }
}