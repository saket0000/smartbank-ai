package smartbank_backend.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import smartbank_backend.dto.request.CreateAccountRequest;
import smartbank_backend.dto.response.AccountResponse;

import java.util.List;

public interface AccountService {

    AccountResponse createAccount(
            @NotNull @Positive Long userId,
            @NotNull @Valid CreateAccountRequest request
    );

    AccountResponse getAccountById(
            @NotNull @Positive Long userId,
            @NotNull @Positive Long accountId
    );

    List<AccountResponse> getAccountsByUserId(
            @NotNull @Positive Long userId
    );
}