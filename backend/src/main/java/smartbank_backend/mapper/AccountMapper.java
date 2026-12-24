package smartbank_backend.mapper;

import org.springframework.stereotype.Component;

import smartbank_backend.dto.response.AccountResponse;
import smartbank_backend.entity.Account;

@Component
public class AccountMapper {

    public AccountResponse toResponse(Account account) {

        return new AccountResponse(
                account.getId(),
                account.getUser().getId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance(),
                account.getCurrency(),
                account.getStatus(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}