package smartbank_backend.dto.response;

import lombok.Getter;
import lombok.AllArgsConstructor;
import smartbank_backend.enums.AccountType;
import smartbank_backend.enums.AccountStatus;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@AllArgsConstructor
public class AccountResponse {

    private Long id;

    private String accountNumber;

    private AccountType accountType;

    private BigDecimal balance;

    private String currency;

    private AccountStatus status;

    private Instant createdAt;
}