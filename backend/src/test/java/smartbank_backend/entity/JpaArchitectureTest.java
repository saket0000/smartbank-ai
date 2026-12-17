
package smartbank_backend.entity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class JpaArchitectureTest {

    @PersistenceContext
    private EntityManager entityManager;

    // Helper method
    private User createUser() {

        User user = new User();

        user.setFullName("JPA Architecture Test");

        user.setEmail(
                UUID.randomUUID() + "@example.com"
        );

        user.setPassword("TEST_ONLY");

        user.setPhoneNumber("9200000001");

        return user;
    }

    // Test 1: Entity lifecycle
    @Test
    void shouldVerifyEntityLifecycle() {

        User user = createUser();

        // Transient state
        assertNull(user.getId());

        assertFalse(entityManager.contains(user));

        // Managed state
        entityManager.persist(user);

        entityManager.flush();

        assertNotNull(user.getId());

        assertTrue(entityManager.contains(user));

        // Detached state
        entityManager.detach(user);

        assertFalse(entityManager.contains(user));
    }

    // Test 2: First-level cache
    @Test
    void shouldVerifyFirstLevelCache() {

        User user = createUser();

        entityManager.persist(user);

        entityManager.flush();

        Long userId = user.getId();

        entityManager.clear();

        // First database lookup
        User firstUser = entityManager.find(
                User.class,
                userId
        );

        // Second lookup in same persistence context
        User secondUser = entityManager.find(
                User.class,
                userId
        );

        assertNotNull(firstUser);

        assertSame(firstUser, secondUser);

        // Clear the first-level cache
        entityManager.clear();

        User thirdUser = entityManager.find(
                User.class,
                userId
        );

        assertNotNull(thirdUser);

        assertNotSame(firstUser, thirdUser);

        assertEquals(
                firstUser.getId(),
                thirdUser.getId()
        );
    }

    // Test 3: Hibernate dirty checking
    @Test
    void shouldVerifyDirtyChecking() {

        User user = createUser();

        entityManager.persist(user);

        entityManager.flush();

        Long userId = user.getId();

        entityManager.clear();

        User managedUser = entityManager.find(
                User.class,
                userId
        );

        // Modify a managed entity
        managedUser.setFullName(
                "Updated Through Dirty Checking"
        );

        // No persist(), merge() or save() call
        entityManager.flush();

        entityManager.clear();

        User updatedUser = entityManager.find(
                User.class,
                userId
        );

        assertEquals(
                "Updated Through Dirty Checking",
                updatedUser.getFullName()
        );
    }

    // Test 4: Detached entity and merge
    @Test
    void shouldVerifyDetachedEntityAndMerge() {

        User user = createUser();

        entityManager.persist(user);

        entityManager.flush();

        Long userId = user.getId();

        entityManager.detach(user);

        assertFalse(entityManager.contains(user));

        // Modify detached object
        user.setFullName("Detached User Updated");

        entityManager.flush();

        User databaseUser = entityManager.find(
                User.class,
                userId
        );

        // Detached modification was not saved
        assertEquals(
                "JPA Architecture Test",
                databaseUser.getFullName()
        );

        // Copy detached state to managed entity
        User mergedUser = entityManager.merge(user);

        assertTrue(entityManager.contains(mergedUser));

        assertFalse(entityManager.contains(user));

        assertNotSame(user, mergedUser);

        entityManager.flush();

        entityManager.clear();

        User updatedUser = entityManager.find(
                User.class,
                userId
        );

        assertEquals(
                "Detached User Updated",
                updatedUser.getFullName()
        );
    }
}
