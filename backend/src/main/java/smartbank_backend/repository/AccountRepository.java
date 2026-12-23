package smartbank_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import smartbank_backend.entity.Account;
import smartbank_backend.enums.AccountStatus;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);

    List<Account> findByUser_Id(Long userId);

    List<Account> findByUser_IdAndStatus(
            Long userId,
            AccountStatus status
    );

    Optional<Account> findByIdAndUser_Id(
            Long accountId,
            Long userId
    );
}