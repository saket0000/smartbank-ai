
package smartbank_backend.entity;

import org.junit.jupiter.api.Test;
import smartbank_backend.enums.*;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class EntityRelationshipTest {

    @Test
    void shouldVerifyUserDefaults() {

        User user = new User();

        assertEquals(Role.CUSTOMER, user.getRole());

        assertEquals(UserStatus.ACTIVE, user.getStatus());

        assertNotNull(user.getAccounts());

        assertTrue(user.getAccounts().isEmpty());
    }

    @Test
    void shouldVerifyAccountDefaults() {

        Account account = new Account();

        assertEquals(BigDecimal.ZERO, account.getBalance());

        assertEquals("INR", account.getCurrency());

        assertEquals(AccountStatus.ACTIVE, account.getStatus());
    }

    @Test
    void shouldVerifyTransactionDefaults() {

        Transaction transaction = new Transaction();

        assertEquals("INR", transaction.getCurrency());

        assertEquals(
                TransactionStatus.PENDING,
                transaction.getStatus()
        );
    }

    @Test
    void shouldVerifyUserAccountRelationship() {

        User user = new User();

        Account account = new Account();

        account.setUser(user);

        user.getAccounts().add(account);

        assertSame(user, account.getUser());

        assertEquals(1, user.getAccounts().size());

        assertSame(account, user.getAccounts().get(0));
    }

    @Test
    void shouldVerifyTransactionRelationships() {

        Account source = new Account();

        Account destination = new Account();

        Transaction transaction = new Transaction();

        transaction.setSourceAccount(source);

        transaction.setDestinationAccount(destination);

        transaction.setTransactionType(
                TransactionType.TRANSFER
        );

        transaction.setAmount(
                new BigDecimal("5000.00")
        );

        assertSame(source, transaction.getSourceAccount());

        assertSame(
                destination,
                transaction.getDestinationAccount()
        );

        assertEquals(
                TransactionType.TRANSFER,
                transaction.getTransactionType()
        );

        assertEquals(
                new BigDecimal("5000.00"),
                transaction.getAmount()
        );

        assertNotSame(source, destination);
    }
}
