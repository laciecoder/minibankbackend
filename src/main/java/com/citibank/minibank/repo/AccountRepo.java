package com.citibank.minibank.repo;

import com.citibank.minibank.entity.Account;
import com.citibank.minibank.entity.Account.AccountType;
import com.citibank.minibank.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepo extends JpaRepository<Account, Long> {

    // Find methods that exclude soft deleted records
    @Query("SELECT a FROM Account a WHERE a.accountNumber = :accountNumber AND a.isDeleted = false")
    Optional<Account> findByAccountNumber(@Param("accountNumber") String accountNumber);

    @Query("SELECT a FROM Account a WHERE a.customerId = :customerId AND a.isDeleted = false")
    List<Account> findByCustomerId(@Param("customerId") Long customerId);

    @Query("SELECT a FROM Account a WHERE a.customerId = :customerId AND a.accountType = :accountType AND a.isDeleted = false")
    List<Account> findByCustomerIdAndAccountType(@Param("customerId") Long customerId, @Param("accountType") AccountType accountType);

    @Query("SELECT a FROM Account a WHERE a.accountId = :id AND a.isDeleted = false")
    Optional<Account> findByIdAndNotDeleted(@Param("id") Long id);

    @Query("SELECT a FROM Account a WHERE a.isDeleted = false")
    List<Account> findAllNotDeleted();

    // Existence checks that exclude soft deleted records
    @Query("SELECT COUNT(a) > 0 FROM Account a WHERE a.accountNumber = :accountNumber AND a.isDeleted = false")
    boolean existsByAccountNumber(@Param("accountNumber") String accountNumber);

    // Soft delete method
    @Modifying
    @Query("UPDATE Account a SET a.isDeleted = true, a.deletedAt = :deletedAt, a.updatedAt = :updatedAt WHERE a.accountId = :id")
    void softDeleteById(@Param("id") Long id, @Param("deletedAt") LocalDateTime deletedAt, @Param("updatedAt") LocalDateTime updatedAt);

    // Soft delete all accounts for a customer
    @Modifying
    @Query("UPDATE Account a SET a.isDeleted = true, a.deletedAt = :deletedAt, a.updatedAt = :updatedAt WHERE a.customerId = :customerId AND a.isDeleted = false")
    void softDeleteByCustomerId(@Param("customerId") Long customerId, @Param("deletedAt") LocalDateTime deletedAt, @Param("updatedAt") LocalDateTime updatedAt);

    // Check if account has active transactions
    @Query("SELECT COUNT(t) > 0 FROM Transaction t WHERE t.accountId = :accountId AND t.isDeleted = false")
    boolean hasActiveTransactions(@Param("accountId") Long accountId);

    // Get customer for an account (manual join)
    @Query("SELECT c FROM Customer c WHERE c.customerId = (SELECT a.customerId FROM Account a WHERE a.accountId = :accountId) AND c.isDeleted = false")
    Optional<Customer> findCustomerByAccountId(@Param("accountId") Long accountId);
}
