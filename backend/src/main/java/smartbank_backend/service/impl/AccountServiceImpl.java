package smartbank_backend.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import smartbank_backend.dto.request.CreateAccountRequest;
import smartbank_backend.dto.response.AccountResponse;
import smartbank_backend.entity.Account;
import smartbank_backend.entity.User;
import smartbank_backend.enums.AccountStatus;
import smartbank_backend.enums.UserStatus;
import smartbank_backend.exception.ResourceNotFoundException;
import smartbank_backend.mapper.AccountMapper;
import smartbank_backend.repository.AccountRepository;
import smartbank_backend.repository.UserRepository;
import smartbank_backend.service.AccountService;
import smartbank_backend.util.AccountNumberGenerator;

import java.math.BigDecimal;
import java.util.List;

import smartbank_backend.exception.UserNotActiveException;

@Service
@Validated
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    private final UserRepository userRepository;

    private final AccountMapper accountMapper;

    private final AccountNumberGenerator accountNumberGenerator;

    // 1. Create a new bank account
    @Override
    @Transactional
    public AccountResponse createAccount(
            Long userId,
            CreateAccountRequest request) {

        //get user == get user()

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + userId
                        )
                );

        if (user.getStatus() != UserStatus.ACTIVE) {

            throw new UserNotActiveException(
                    "User account is not active"
            );
        }

        Account account = new Account();

        account.setUser(user);

        account.setAccountNumber(
                generateUniqueAccountNumber()
        );

        account.setAccountType(request.getAccountType());

        account.setBalance(BigDecimal.ZERO);

        account.setCurrency("INR");

        account.setStatus(AccountStatus.ACTIVE);

        Account savedAccount = accountRepository.save(account);

        // call db AccountRepository.save()

        return accountMapper.toResponse(savedAccount);
    }

    // 2. Retrieve a particular account
    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountById(
            Long userId,
            Long accountId) {

        Account account = accountRepository
                .findByIdAndUser_Id(accountId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account not found"
                        )
                );

        return accountMapper.toResponse(account);
    }

    // 3. Retrieve all accounts belonging to a user
    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsByUserId(
            Long userId) {

        if (!userRepository.existsById(userId)) {

            throw new ResourceNotFoundException(
                    "User not found with ID: " + userId
            );
        }

        return accountRepository.findByUser_Id(userId)
                .stream()
                .map(accountMapper::toResponse)
                .toList();
    }

    // 4. Generate a unique account number
    private String generateUniqueAccountNumber() {

        for (int attempt = 0; attempt < 10; attempt++) {

            String accountNumber =
                    accountNumberGenerator.generate();

            if (!accountRepository.existsByAccountNumber(
                    accountNumber)) {

                return accountNumber;
            }
        }

        throw new IllegalStateException(
                "Unable to generate a unique account number"
        );
    }
}