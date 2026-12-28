package smartbank_backend.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import smartbank_backend.dto.request.CreateAccountRequest;
import smartbank_backend.dto.response.AccountResponse;
import smartbank_backend.service.AccountService;

import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    // 1. Create a new bank account
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @PathVariable("userId") @Positive Long userId,
            @Valid @RequestBody CreateAccountRequest request) {

        AccountResponse response =
                accountService.createAccount(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Fetch all accounts belonging to a user
    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAccountsByUserId(
            @PathVariable("userId") @Positive Long userId) {

        List<AccountResponse> accounts =
                accountService.getAccountsByUserId(userId);

        return ResponseEntity.ok(accounts);
    }

    // 3. Fetch a specific account belonging to a user
    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponse> getAccountById(
            @PathVariable("userId") @Positive Long userId,
            @PathVariable("accountId") @Positive Long accountId) {

        AccountResponse response =
                accountService.getAccountById(userId, accountId);

        return ResponseEntity.ok(response);
    }
}