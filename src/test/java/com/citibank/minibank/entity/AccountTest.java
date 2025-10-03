package com.citibank.minibank.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.citibank.minibank.entity.Account.AccountType;

class AccountTest {

    private Account account;
    private Account account2;

    @BeforeEach
    void setUp() {
        account = new Account();
        account.setAccountId(1L);
        account.setAccountNumber("ACC1234567890");
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(BigDecimal.valueOf(1000.00));
        account.setCustomerId(1L);
        account.setIsDeleted(false);

        account2 = new Account();
        account2.setAccountId(1L);
        account2.setAccountNumber("ACC1234567890");
        account2.setAccountType(AccountType.SAVINGS);
        account2.setBalance(BigDecimal.valueOf(1000.00));
        account2.setCustomerId(1L);
        account2.setIsDeleted(false);
    }

    @Test
    void testAllArgsConstructor() {
        LocalDateTime now = LocalDateTime.now();
        Account testAccount = new Account(
            1L, "ACC123456789", AccountType.CURRENT, 
            BigDecimal.valueOf(500.00), now, now, 1L, false, null
        );

        assertEquals(1L, testAccount.getAccountId());
        assertEquals("ACC123456789", testAccount.getAccountNumber());
        assertEquals(AccountType.CURRENT, testAccount.getAccountType());
        assertEquals(BigDecimal.valueOf(500.00), testAccount.getBalance());
        assertEquals(now, testAccount.getCreatedAt());
        assertEquals(now, testAccount.getUpdatedAt());
        assertEquals(1L, testAccount.getCustomerId());
        assertFalse(testAccount.getIsDeleted());
        assertNull(testAccount.getDeletedAt());
    }

    @Test
    void testNoArgsConstructor() {
        Account testAccount = new Account();
        assertNull(testAccount.getAccountId());
        assertNull(testAccount.getAccountNumber());
        assertNull(testAccount.getAccountType());
        assertNull(testAccount.getBalance());
        assertNull(testAccount.getCreatedAt());
        assertNull(testAccount.getUpdatedAt());
        assertNull(testAccount.getCustomerId());
        // Lombok sets default value to false
        assertFalse(testAccount.getIsDeleted());
        assertNull(testAccount.getDeletedAt());
    }

    @Test
    void testOnCreate() {
        Account newAccount = new Account();
        newAccount.setAccountNumber("ACC999999999");
        newAccount.setAccountType(AccountType.SAVINGS);
        newAccount.setCustomerId(1L);

        // Simulate @PrePersist
        newAccount.onCreate();

        assertNotNull(newAccount.getCreatedAt());
        assertNotNull(newAccount.getUpdatedAt());
        assertEquals(BigDecimal.ZERO, newAccount.getBalance());
        assertFalse(newAccount.getIsDeleted());
        // Times might be slightly different due to execution time
        assertTrue(newAccount.getCreatedAt().isEqual(newAccount.getUpdatedAt()) || 
                  newAccount.getCreatedAt().isBefore(newAccount.getUpdatedAt()));
    }

    @Test
    void testOnCreateWithExistingBalance() {
        Account newAccount = new Account();
        newAccount.setBalance(BigDecimal.valueOf(100.00));

        // Simulate @PrePersist
        newAccount.onCreate();

        assertEquals(BigDecimal.valueOf(100.00), newAccount.getBalance());
    }

    @Test
    void testOnCreateWithNullIsDeleted() {
        Account newAccount = new Account();
        newAccount.setIsDeleted(null);

        // Simulate @PrePersist
        newAccount.onCreate();

        assertFalse(newAccount.getIsDeleted());
    }

    @Test
    void testOnCreateWithExistingIsDeleted() {
        Account newAccount = new Account();
        newAccount.setIsDeleted(true);

        // Simulate @PrePersist
        newAccount.onCreate();

        assertTrue(newAccount.getIsDeleted());
    }

    @Test
    void testOnUpdate() {
        LocalDateTime originalCreatedAt = LocalDateTime.now().minusDays(1);
        LocalDateTime originalUpdatedAt = LocalDateTime.now().minusDays(1);
        
        account.setCreatedAt(originalCreatedAt);
        account.setUpdatedAt(originalUpdatedAt);

        // Simulate @PreUpdate
        account.onUpdate();

        assertEquals(originalCreatedAt, account.getCreatedAt());
        assertNotEquals(originalUpdatedAt, account.getUpdatedAt());
        assertTrue(account.getUpdatedAt().isAfter(originalUpdatedAt));
    }

    @Test
    void testAccountTypeEnum() {
        assertEquals("SAVINGS", AccountType.SAVINGS.name());
        assertEquals("CURRENT", AccountType.CURRENT.name());
        
        AccountType[] types = AccountType.values();
        assertEquals(2, types.length);
        assertEquals(AccountType.SAVINGS, types[0]);
        assertEquals(AccountType.CURRENT, types[1]);
        
        assertEquals(AccountType.SAVINGS, AccountType.valueOf("SAVINGS"));
        assertEquals(AccountType.CURRENT, AccountType.valueOf("CURRENT"));
    }

    @Test
    void testEquals() {
        assertTrue(account.equals(account2));
        assertTrue(account2.equals(account));
        assertTrue(account.equals(account));
    }

    @Test
    void testNotEquals() {
        account2.setAccountId(2L);
        assertFalse(account.equals(account2));
        assertNotEquals(account, null);
        assertNotEquals(account, "not an account");
    }

    @Test
    void testNotEqualsWithDifferentFields() {
        account2.setAccountNumber("ACC0987654321");
        assertFalse(account.equals(account2));

        account2.setAccountNumber("ACC1234567890");
        account2.setAccountType(AccountType.CURRENT);
        assertFalse(account.equals(account2));

        account2.setAccountType(AccountType.SAVINGS);
        account2.setBalance(BigDecimal.valueOf(2000.00));
        assertFalse(account.equals(account2));
    }

    @Test
    void testHashCode() {
        assertEquals(account.hashCode(), account2.hashCode());
        
        account2.setAccountId(2L);
        assertNotEquals(account.hashCode(), account2.hashCode());
    }

    @Test
    void testToString() {
        String toString = account.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("Account"));
        assertTrue(toString.contains("accountId=1"));
        assertTrue(toString.contains("accountNumber=ACC1234567890"));
        assertTrue(toString.contains("accountType=SAVINGS"));
        assertTrue(toString.contains("balance=1000"));
        assertTrue(toString.contains("customerId=1"));
    }

    @Test
    void testSettersAndGetters() {
        Account newAccount = new Account();
        
        newAccount.setAccountId(99L);
        assertEquals(99L, newAccount.getAccountId());
        
        newAccount.setAccountNumber("ACC555555555");
        assertEquals("ACC555555555", newAccount.getAccountNumber());
        
        newAccount.setAccountType(AccountType.CURRENT);
        assertEquals(AccountType.CURRENT, newAccount.getAccountType());
        
        newAccount.setBalance(BigDecimal.valueOf(750.25));
        assertEquals(BigDecimal.valueOf(750.25), newAccount.getBalance());
        
        LocalDateTime now = LocalDateTime.now();
        newAccount.setCreatedAt(now);
        assertEquals(now, newAccount.getCreatedAt());
        
        newAccount.setUpdatedAt(now);
        assertEquals(now, newAccount.getUpdatedAt());
        
        newAccount.setCustomerId(99L);
        assertEquals(99L, newAccount.getCustomerId());
        
        newAccount.setIsDeleted(true);
        assertTrue(newAccount.getIsDeleted());
        
        newAccount.setDeletedAt(now);
        assertEquals(now, newAccount.getDeletedAt());
    }
}