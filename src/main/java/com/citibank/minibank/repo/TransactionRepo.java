package com.citibank.minibank.repo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.citibank.minibank.entity.Transaction;
import com.citibank.minibank.entity.Transaction.TransactionType;

@Repository
public interface TransactionRepo extends JpaRepository<Transaction, Long> {

    // Find methods that exclude soft deleted records
    @Query("SELECT t FROM Transaction t WHERE t.accountId = :accountId AND t.isDeleted = false ORDER BY t.transactionDate DESC")
    List<Transaction> findByAccountIdOrderByTransactionDateDesc(@Param("accountId") Long accountId);

    @Query("SELECT t FROM Transaction t WHERE t.accountId = :accountId AND t.transactionType = :transactionType AND t.isDeleted = false")
    List<Transaction> findByAccountIdAndTransactionType(@Param("accountId") Long accountId, @Param("transactionType") TransactionType transactionType);

    @Query("SELECT t FROM Transaction t WHERE t.referenceNumber = :referenceNumber AND t.isDeleted = false")
    Optional<Transaction> findByReferenceNumber(@Param("referenceNumber") String referenceNumber);

    @Query("SELECT t FROM Transaction t WHERE t.transactionId = :id AND t.isDeleted = false")
    Optional<Transaction> findByIdAndNotDeleted(@Param("id") Long id);

    @Query("SELECT t FROM Transaction t WHERE t.isDeleted = false ORDER BY t.transactionDate DESC")
    List<Transaction> findAllNotDeleted();

    @Query("SELECT t FROM Transaction t WHERE t.accountId = :accountId AND t.transactionDate BETWEEN :startDate AND :endDate AND t.isDeleted = false ORDER BY t.transactionDate DESC")
    List<Transaction> findByAccountIdAndDateRange(@Param("accountId") Long accountId,
                                              @Param("startDate") LocalDateTime startDate,
                                              @Param("endDate") LocalDateTime endDate);

    // Find incoming transfers (where this account is the destination)
    @Query("SELECT t FROM Transaction t WHERE t.toAccountId = :accountId AND t.transactionType = 'TRANSFER' AND t.isDeleted = false ORDER BY t.transactionDate DESC")
    List<Transaction> findIncomingTransfersByAccountId(@Param("accountId") Long accountId);

    // Find all transactions for an account (both outgoing and incoming)
    @Query("SELECT t FROM Transaction t WHERE (t.accountId = :accountId OR t.toAccountId = :accountId) AND t.isDeleted = false ORDER BY t.transactionDate DESC")
    List<Transaction> findAllTransactionsByAccountId(@Param("accountId") Long accountId);

    // Soft delete method
    @Modifying
    @Query("UPDATE Transaction t SET t.isDeleted = true, t.deletedAt = :deletedAt WHERE t.transactionId = :id")
    void softDeleteById(@Param("id") Long id, @Param("deletedAt") LocalDateTime deletedAt);

    // Soft delete all transactions for an account
    @Modifying
    @Query("UPDATE Transaction t SET t.isDeleted = true, t.deletedAt = :deletedAt WHERE t.accountId = :accountId AND t.isDeleted = false")
    void softDeleteByAccountId(@Param("accountId") Long accountId, @Param("deletedAt") LocalDateTime deletedAt);

    // Soft delete all transactions related to an account (both outgoing and incoming)
    @Modifying
    @Query("UPDATE Transaction t SET t.isDeleted = true, t.deletedAt = :deletedAt WHERE (t.accountId = :accountId OR t.toAccountId = :accountId) AND t.isDeleted = false")
    void softDeleteAllByAccountId(@Param("accountId") Long accountId, @Param("deletedAt") LocalDateTime deletedAt);
}
