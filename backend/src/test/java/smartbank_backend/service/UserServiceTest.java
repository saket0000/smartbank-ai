package smartbank_backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import smartbank_backend.dto.request.CreateUserRequest;
import smartbank_backend.dto.response.UserResponse;
import smartbank_backend.entity.User;
import smartbank_backend.enums.Role;
import smartbank_backend.enums.UserStatus;
import smartbank_backend.exception.DuplicateResourceException;
import smartbank_backend.exception.ResourceNotFoundException;
import smartbank_backend.mapper.UserMapper;
import smartbank_backend.repository.UserRepository;
import smartbank_backend.service.impl.UserServiceImpl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private UserServiceImpl userService;

    private PasswordEncoder passwordEncoder;

    private CreateUserRequest request;

    @BeforeEach
    void setUp() {

        passwordEncoder = new BCryptPasswordEncoder();

        userService = new UserServiceImpl(
                userRepository,
                new UserMapper(),
                passwordEncoder
        );

        request = new CreateUserRequest();

        request.setFullName("Test User");
        request.setEmail("test@example.com");
        request.setPassword("TestPassword123");
        request.setPhoneNumber("9100000001");
    }

    // Test 1: Successful user registration
    @Test
    void shouldCreateUserSuccessfully() {

        when(userRepository.existsByEmailIgnoreCase(
                request.getEmail()))
                .thenReturn(false);

        when(userRepository.existsByPhoneNumber(
                request.getPhoneNumber()))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {

                    User user = invocation.getArgument(0);

                    user.setId(1L);
                    user.onCreate();

                    // Verify password hashing
                    assertNotEquals(
                            request.getPassword(),
                            user.getPassword()
                    );

                    assertTrue(
                            passwordEncoder.matches(
                                    request.getPassword(),
                                    user.getPassword()
                            )
                    );

                    return user;
                });

        UserResponse response = userService.createUser(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Test User", response.getFullName());
        assertEquals("test@example.com", response.getEmail());
        assertEquals(Role.CUSTOMER, response.getRole());
        assertEquals(UserStatus.ACTIVE, response.getStatus());

        verify(userRepository, times(1))
                .save(any(User.class));
    }

    // Test 2: Duplicate email
    @Test
    void shouldRejectDuplicateEmail() {

        when(userRepository.existsByEmailIgnoreCase(
                request.getEmail()))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.createUser(request)
        );

        verify(userRepository, never())
                .save(any(User.class));
    }

    // Test 3: Duplicate phone number
    @Test
    void shouldRejectDuplicatePhoneNumber() {

        when(userRepository.existsByEmailIgnoreCase(
                request.getEmail()))
                .thenReturn(false);

        when(userRepository.existsByPhoneNumber(
                request.getPhoneNumber()))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.createUser(request)
        );

        verify(userRepository, never())
                .save(any(User.class));
    }

    // Test 4: Retrieve an existing user
    @Test
    void shouldReturnUserById() {

        User user = new User();

        user.setId(1L);
        user.setFullName("Test User");
        user.setEmail("test@example.com");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        UserResponse response =
                userService.getUserById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Test User", response.getFullName());

        verify(userRepository, times(1))
                .findById(1L);
    }

    // Test 5: User does not exist
    @Test
    void shouldThrowExceptionWhenUserNotFound() {

        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserById(999L)
        );
    }

    // Test 6: Password exceeds BCrypt byte limit
    @Test
    void shouldRejectPasswordExceeding72Bytes() {

        request.setPassword("\u0915".repeat(25));

        when(userRepository.existsByEmailIgnoreCase(
                request.getEmail()))
                .thenReturn(false);

        when(userRepository.existsByPhoneNumber(
                request.getPhoneNumber()))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(request)
        );

        verify(userRepository, never())
                .save(any(User.class));
    }
}