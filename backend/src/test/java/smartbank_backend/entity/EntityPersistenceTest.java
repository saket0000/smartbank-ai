
package smartbank_backend.entity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import smartbank_backend.enums.AccountType;
import smartbank_backend.enums.TransactionType;
import smartbank_backend.enums.TransactionStatus;
import smartbank_backend.enums.Role;
import smartbank_backend.enums.UserStatus;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class EntityPersistenceTest {

    @PersistenceContext
    private EntityManager entityManager;

    // Helper method for creating test users
    private User createUser(String name, String phone) {

        User user = new User();

        user.setFullName(name);

        user.setEmail(
                UUID.randomUUID() + "@example.com"
        );

        user.setPassword("TEST_ONLY");

        user.setPhoneNumber(phone);

        entityManager.persist(user);

        return user;
    }

    // Helper method for creating test accounts
    private Account createAccount(
            User user,
            String number,
            String balance
    ) {

        Account account = new Account();

        account.setUser(user);

        user.getAccounts().add(account);

        account.setAccountNumber(number);

        account.setAccountType(AccountType.SAVINGS);

        account.setBalance(new BigDecimal(balance));

        entityManager.persist(account);

        return account;
    }

    @Test
    void shouldPersistAndRetrieveUser() {

        User user = createUser(
                "Integration Test User",
                "9100000001"
        );

        entityManager.flush();

        Long userId = user.getId();

        entityManager.clear();

        User savedUser = entityManager.find(
                User.class,
                userId
        );

        assertNotNull(savedUser);

        assertEquals(
                "Integration Test User",
                savedUser.getFullName()
        );

        assertEquals(
                Role.CUSTOMER,
                savedUser.getRole()
        );

        assertEquals(
                UserStatus.ACTIVE,
                savedUser.getStatus()
        );

        assertNotNull(savedUser.getCreatedAt());

        assertNotNull(savedUser.getUpdatedAt());
    }

    @Test
    void shouldPersistAccountWithUserRelationship() {

        User user = createUser(
                "Account Test User",
                "9100000002"
        );

        Account account = createAccount(
                user,
                "JPA-TEST-001",
                "25000.00"
        );

        entityManager.flush();

        Long accountId = account.getId();
        Long userId = user.getId();

        entityManager.clear();

        Account savedAccount = entityManager.find(
                Account.class,
                accountId
        );

        assertNotNull(savedAccount);

        assertEquals(
                userId,
                savedAccount.getUser().getId()
        );

        assertEquals(
                new BigDecimal("25000.00"),
                savedAccount.getBalance()
        );

        assertEquals(
                AccountType.SAVINGS,
                savedAccount.getAccountType()
        );

        assertNotNull(savedAccount.getVersion());

        assertEquals(
                1,
                savedAccount.getUser().getAccounts().size()
        );
    }

    @Test
    void shouldPersistFundTransfer() {

        User sender = createUser(
                "Sender Test",
                "9100000003"
        );

        User receiver = createUser(
                "Receiver Test",
                "9100000004"
        );

        Account source = createAccount(
                sender,
                "JPA-TEST-002",
                "25000.00"
        );

        Account destination = createAccount(
                receiver,
                "JPA-TEST-003",
                "15000.00"
        );

        BigDecimal amount =
                new BigDecimal("5000.00");

        source.setBalance(
                source.getBalance().subtract(amount)
        );

        destination.setBalance(
                destination.getBalance().add(amount)
        );

        Transaction transaction = new Transaction();

        transaction.setTransactionReference(
                "TXN-" + UUID.randomUUID()
        );

        transaction.setSourceAccount(source);

        transaction.setDestinationAccount(destination);

        transaction.setTransactionType(
                TransactionType.TRANSFER
        );

        transaction.setAmount(amount);

        transaction.setStatus(
                TransactionStatus.SUCCESS
        );

        transaction.setDescription(
                "JPA integration test"
        );

        entityManager.persist(transaction);

        entityManager.flush();

        Long transactionId = transaction.getId();

        entityManager.clear();

        Transaction savedTransaction =
                entityManager.find(
                        Transaction.class,
                        transactionId
                );

        assertNotNull(savedTransaction);

        assertEquals(
                TransactionStatus.SUCCESS,
                savedTransaction.getStatus()
        );

        assertEquals(
                new BigDecimal("5000.00"),
                savedTransaction.getAmount()
        );

        assertEquals(
                new BigDecimal("20000.00"),
                savedTransaction
                        .getSourceAccount()
                        .getBalance()
        );

        assertEquals(
                new BigDecimal("20000.00"),
                savedTransaction
                        .getDestinationAccount()
                        .getBalance()
        );

        BigDecimal totalBalance =
                savedTransaction.getSourceAccount()
                        .getBalance()
                        .add(
                                savedTransaction
                                        .getDestinationAccount()
                                        .getBalance()
                        );

        assertEquals(
                new BigDecimal("40000.00"),
                totalBalance
        );
    }
}
