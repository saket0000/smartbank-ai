package smartbank_backend.service.impl;

import smartbank_backend.exception.InvalidRequestException;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import smartbank_backend.dto.request.CreateUserRequest;
import smartbank_backend.dto.response.UserResponse;
import smartbank_backend.entity.User;
import smartbank_backend.enums.Role;
import smartbank_backend.enums.UserStatus;
import smartbank_backend.exception.DuplicateResourceException;
import smartbank_backend.exception.ResourceNotFoundException;
import smartbank_backend.mapper.UserMapper;
import smartbank_backend.repository.UserRepository;
import smartbank_backend.service.UserService;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@Validated
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCase(email)) {

            throw new DuplicateResourceException(
                    "Email already exists"
            );
        }

        if (userRepository.existsByPhoneNumber(
                request.getPhoneNumber())) {

            throw new DuplicateResourceException(
                    "Phone number already exists"
            );
        }

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new InvalidRequestException(
                    "Password must not exceed 72 bytes"
            );
        }

        User user = new User();

        user.setFullName(request.getFullName().trim());

        user.setEmail(email);

        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setPhoneNumber(request.getPhoneNumber());

        user.setRole(Role.CUSTOMER);

        user.setStatus(UserStatus.ACTIVE);

        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );

        return userMapper.toResponse(user);
    }
}