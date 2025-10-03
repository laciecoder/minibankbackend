package com.citibank.minibank.repo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.citibank.minibank.entity.Customer;

@Repository
public interface CustomerRepo extends JpaRepository<Customer, Long> {

    // Find methods that exclude soft deleted records
    @Query("SELECT c FROM Customer c WHERE c.email = :email AND c.isDeleted = false")
    Optional<Customer> findByEmail(@Param("email") String email);

    @Query("SELECT c FROM Customer c WHERE c.phoneNumber = :phoneNumber AND c.isDeleted = false")
    Optional<Customer> findByPhoneNumber(@Param("phoneNumber") String phoneNumber);

    @Query("SELECT c FROM Customer c WHERE c.customerId = :id AND c.isDeleted = false")
    Optional<Customer> findByIdAndNotDeleted(@Param("id") Long id);

    @Query("SELECT c FROM Customer c WHERE c.isDeleted = false")
    List<Customer> findAllNotDeleted();

    // Existence checks that exclude soft deleted records
    @Query("SELECT COUNT(c) > 0 FROM Customer c WHERE c.email = :email AND c.isDeleted = false")
    boolean existsByEmail(@Param("email") String email);

    @Query("SELECT COUNT(c) > 0 FROM Customer c WHERE c.phoneNumber = :phoneNumber AND c.isDeleted = false")
    boolean existsByPhoneNumber(@Param("phoneNumber") String phoneNumber);

    // Soft delete method
    @Modifying
    @Query("UPDATE Customer c SET c.isDeleted = true, c.deletedAt = :deletedAt, c.updatedAt = :updatedAt WHERE c.customerId = :id")
    void softDeleteById(@Param("id") Long id, @Param("deletedAt") LocalDateTime deletedAt, @Param("updatedAt") LocalDateTime updatedAt);

    // Check if customer has active accounts (for soft delete validation)
    @Query("SELECT COUNT(a) > 0 FROM Account a WHERE a.customerId = :customerId AND a.isDeleted = false")
    boolean hasActiveAccounts(@Param("customerId") Long customerId);
}
