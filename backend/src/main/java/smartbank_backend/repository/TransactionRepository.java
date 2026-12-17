
package smartbank_backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import smartbank_backend.entity.Transaction;

import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionReference(
            String transactionReference
    );

    boolean existsByTransactionReference(
            String transactionReference
    );

    Page<Transaction> findBySourceAccount_Id(
            Long accountId,
            Pageable pageable
    );

    Page<Transaction> findByDestinationAccount_Id(
            Long accountId,
            Pageable pageable
    );

    Page<Transaction> findBySourceAccount_IdOrDestinationAccount_Id(
            Long sourceAccountId,
            Long destinationAccountId,
            Pageable pageable
    );
}
