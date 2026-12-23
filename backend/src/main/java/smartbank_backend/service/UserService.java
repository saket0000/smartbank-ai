package smartbank_backend.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import smartbank_backend.dto.request.CreateUserRequest;
import smartbank_backend.dto.response.UserResponse;

public interface UserService {

    UserResponse createUser(
            @NotNull @Valid CreateUserRequest request
    );

    UserResponse getUserById(
            @NotNull @Positive Long id
    );
}