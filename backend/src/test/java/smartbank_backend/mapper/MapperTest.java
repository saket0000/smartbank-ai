package smartbank_backend.mapper;

import org.junit.jupiter.api.Test;

import smartbank_backend.dto.response.UserResponse;
import smartbank_backend.dto.response.AccountResponse;

import smartbank_backend.entity.User;
import smartbank_backend.entity.Account;

import smartbank_backend.enums.Role;
import smartbank_backend.enums.UserStatus;
import smartbank_backend.enums.AccountType;
import smartbank_backend.enums.AccountStatus;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MapperTest {

    private final UserMapper userMapper =
            new UserMapper();

    private final AccountMapper accountMapper =
            new AccountMapper();

    // Test 1: User mapping
    @Test
    void shouldMapUserToUserResponse() {

        User user = new User();

        user.setId(1L);
        user.setFullName("Saket Chauhan");
        user.setEmail("saket@example.com");
        user.setPassword("TEST_ONLY");
        user.setPhoneNumber("9876543210");
        user.setRole(Role.CUSTOMER);
        user.setStatus(UserStatus.ACTIVE);

        UserResponse response =
                userMapper.toResponse(user);

        assertNotNull(response);

        assertEquals(user.getId(), response.getId());

        assertEquals(
                user.getFullName(),
                response.getFullName()
        );

        assertEquals(user.getEmail(), response.getEmail());

        assertEquals(
                user.getPhoneNumber(),
                response.getPhoneNumber()
        );

        assertEquals(user.getRole(), response.getRole());

        assertEquals(user.getStatus(), response.getStatus());

        assertEquals(
                user.getCreatedAt(),
                response.getCreatedAt()
        );

        assertEquals(
                user.getUpdatedAt(),
                response.getUpdatedAt()
        );
    }

    // Test 2: Account mapping
    @Test
    void shouldMapAccountToAccountResponse() {

        User user = new User();
        user.setId(1L);

        Account account = new Account();

        account.setId(101L);
        account.setUser(user);
        account.setAccountNumber("100000000001");
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(new BigDecimal("5000.00"));
        account.setCurrency("INR");
        account.setStatus(AccountStatus.ACTIVE);

        AccountResponse response =
                accountMapper.toResponse(account);

        assertNotNull(response);

        assertEquals(account.getId(), response.getId());

        assertEquals(user.getId(), response.getUserId());

        assertEquals(
                account.getAccountNumber(),
                response.getAccountNumber()
        );

        assertEquals(
                account.getAccountType(),
                response.getAccountType()
        );

        assertEquals(
                account.getBalance(),
                response.getBalance()
        );

        assertEquals(
                account.getCurrency(),
                response.getCurrency()
        );

        assertEquals(
                account.getStatus(),
                response.getStatus()
        );

        assertEquals(
                account.getCreatedAt(),
                response.getCreatedAt()
        );

        assertEquals(
                account.getUpdatedAt(),
                response.getUpdatedAt()
        );
    }
}