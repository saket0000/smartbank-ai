package smartbank_backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import smartbank_backend.enums.AccountStatus;
import smartbank_backend.enums.AccountType;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponse {

    private Long id;

    private Long userId;

    private String accountNumber;

    private AccountType accountType;

    private BigDecimal balance;

    private String currency;

    private AccountStatus status;

    private Instant createdAt;

    private Instant updatedAt;
}