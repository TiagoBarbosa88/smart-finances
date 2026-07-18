package com.smartfinances.domain.repository;

import com.smartfinances.domain.Transaction;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUserIdOrderByDataDesc(String userId);

    List<Transaction> findByUserIdInOrderByDataDesc(List<String> userIds);

    List<Transaction> findByUserIdAndDataBetweenOrderByDataDesc(
            String userId, LocalDate from, LocalDate to);
}
