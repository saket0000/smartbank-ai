
package smartbank_backend.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import smartbank_backend.entity.User;
import smartbank_backend.entity.Account;
import smartbank_backend.entity.Transaction;
import smartbank_backend.enums.*;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class RepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;


    // Helper: Create and save user
    private User createUser(String phoneNumber) {

        User user = new User();

        user.setFullName("Repository Test User");
        user.setEmail(UUID.randomUUID() + "@example.com");
        user.setPassword("TEST_ONLY");
        user.setPhoneNumber(phoneNumber);

        return userRepository.save(user);
    }


    // Helper: Create and save account
    private Account createAccount(User user, String accountNumber) {

        Account account = new Account();

        account.setUser(user);
        account.setAccountNumber(accountNumber);
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(new BigDecimal("10000.00"));

        return accountRepository.save(account);
    }


    // Test 1: UserRepository
    @Test
    void shouldVerifyUserRepository() {

        User user = createUser("9300000001");

        assertNotNull(user.getId());

        assertEquals(
                user.getId(),
                userRepository.findByEmail(user.getEmail())
                        .orElseThrow().getId()
        );

        assertEquals(
                user.getId(),
                userRepository.findByPhoneNumber(user.getPhoneNumber())
                        .orElseThrow().getId()
        );

        assertTrue(
                userRepository.existsByEmailIgnoreCase(user.getEmail())
        );

        assertTrue(
                userRepository.existsByPhoneNumber(user.getPhoneNumber())
        );
    }


    // Test 2: AccountRepository
    @Test
    void shouldVerifyAccountRepository() {

        User user = createUser("9300000002");

        Account account = createAccount(user, "REPO-TEST-001");

        assertNotNull(account.getId());

        assertEquals(
                account.getId(),
                accountRepository
                        .findByAccountNumber(account.getAccountNumber())
                        .orElseThrow().getId()
        );

        assertTrue(
                accountRepository.existsByAccountNumber(
                        account.getAccountNumber()
                )
        );

        assertEquals(
                1,
                accountRepository.findByUser_Id(user.getId()).size()
        );

        assertEquals(
                1,
                accountRepository.findByUser_IdAndStatus(
                        user.getId(),
                        AccountStatus.ACTIVE
                ).size()
        );

        assertTrue(
                accountRepository.findByUser_IdAndStatus(
                        user.getId(),
                        AccountStatus.FROZEN
                ).isEmpty()
        );
    }


    // Test 3: TransactionRepository
    @Test
    void shouldVer9yMnTm4NSzvG9rrwjM2ec8xZgh1cafXH8() {

        User sender = createUser("9300000003");

        User receiver = createUser("9300000004");

        Account source = createAccount(sender, "REPO-TEST-002");

        Account destination = createAccount(receiver, "REPO-TEST-003");

        Transaction transaction = new Transaction();

        transaction.setTransactionReference(
                "TXN-" + UUID.randomUUID()
        );

        transaction.setSourceAccount(source);
        transaction.setDestinationAccount(destination);
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setAmount(new BigDecimal("2000.00"));
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setDescription("Repository integration test");

        Transaction savedTransaction =
                transactionRepository.saveAndFlush(transaction);

        assertNotNull(savedTransaction.getId());

        assertEquals(
                savedTransaction.getId(),
                transactionRepository.findByTransactionReference(
                        savedTransaction.getTransactionReference()
                ).orElseThrow().getId()
        );

        assertTrue(
                transactionRepository.existsByTransactionReference(
                        savedTransaction.getTransactionReference()
                )
        );

        PageRequest pageable = PageRequest.of(0, 10);

        assertEquals(
                1L,
                transactionRepository.findBySourceAccount_Id(
                        source.getId(), pageable
                ).getTotalElements()
        );

        assertEquals(
                1L,
                transactionRepository.findByDestinationAccount_Id(
                        destination.getId(), pageable
                ).getTotalElements()
        );

        Page<Transaction> history =
                transactionRepository
                        .findBySourceAccount_IdOrDestinationAccount_Id(
                                source.getId(),
                                source.getId(),
                                pageable
                        );

        assertEquals(1L, history.getTotalElements());

        assertEquals(
                savedTransaction.getId(),
                history.getContent().get(0).getId()
        );
    }
}
