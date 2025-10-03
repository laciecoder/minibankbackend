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

import com.citibank.minibank.entity.Transaction.TransactionType;

class TransactionTest {

    private Transaction transaction;
    private Transaction transaction2;

    @BeforeEach
    void setUp() {
        transaction = new Transaction();
        transaction.setTransactionId(1L);
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setAmount(BigDecimal.valueOf(100.00));
        transaction.setDescription("Test deposit");
        transaction.setAccountId(1L);
        transaction.setReferenceNumber("TXN123456");
        transaction.setIsDeleted(false);

        transaction2 = new Transaction();
        transaction2.setTransactionId(1L);
        transaction2.setTransactionType(TransactionType.DEPOSIT);
        transaction2.setAmount(BigDecimal.valueOf(100.00));
        transaction2.setDescription("Test deposit");
        transaction2.setAccountId(1L);
        transaction2.setReferenceNumber("TXN123456");
        transaction2.setIsDeleted(false);
    }

    @Test
    void testAllArgsConstructor() {
        LocalDateTime now = LocalDateTime.now();
        Transaction testTransaction = new Transaction(
            1L, TransactionType.WITHDRAWAL, BigDecimal.valueOf(50.00),
            "Test withdrawal", now, 1L, null, "TXN789012", false, null
        );

        assertEquals(1L, testTransaction.getTransactionId());
        assertEquals(TransactionType.WITHDRAWAL, testTransaction.getTransactionType());
        assertEquals(BigDecimal.valueOf(50.00), testTransaction.getAmount());
        assertEquals("Test withdrawal", testTransaction.getDescription());
        assertEquals(now, testTransaction.getTransactionDate());
        assertEquals(1L, testTransaction.getAccountId());
        assertNull(testTransaction.getToAccountId());
        assertEquals("TXN789012", testTransaction.getReferenceNumber());
        assertFalse(testTransaction.getIsDeleted());
        assertNull(testTransaction.getDeletedAt());
    }

    @Test
    void testNoArgsConstructor() {
        Transaction testTransaction = new Transaction();
        assertNull(testTransaction.getTransactionId());
        assertNull(testTransaction.getTransactionType());
        assertNull(testTransaction.getAmount());
        assertNull(testTransaction.getDescription());
        assertNull(testTransaction.getTransactionDate());
        assertNull(testTransaction.getAccountId());
        assertNull(testTransaction.getToAccountId());
        assertNull(testTransaction.getReferenceNumber());
        // Lombok sets default value to false
        assertFalse(testTransaction.getIsDeleted());
        assertNull(testTransaction.getDeletedAt());
    }

    @Test
    void testOnCreate() {
        Transaction newTransaction = new Transaction();
        newTransaction.setTransactionType(TransactionType.DEPOSIT);
        newTransaction.setAmount(BigDecimal.valueOf(100.00));
        newTransaction.setAccountId(1L);
        newTransaction.setReferenceNumber("TXN999999");

        // Simulate @PrePersist
        newTransaction.onCreate();

        assertNotNull(newTransaction.getTransactionDate());
        assertFalse(newTransaction.getIsDeleted());
    }

    @Test
    void testOnCreateWithNullIsDeleted() {
        Transaction newTransaction = new Transaction();
        newTransaction.setIsDeleted(null);

        // Simulate @PrePersist
        newTransaction.onCreate();

        assertFalse(newTransaction.getIsDeleted());
    }

    @Test
    void testOnCreateWithExistingIsDeleted() {
        Transaction newTransaction = new Transaction();
        newTransaction.setIsDeleted(true);

        // Simulate @PrePersist
        newTransaction.onCreate();

        assertTrue(newTransaction.getIsDeleted());
    }

    @Test
    void testTransactionTypeEnum() {
        assertEquals("DEPOSIT", TransactionType.DEPOSIT.name());
        assertEquals("WITHDRAWAL", TransactionType.WITHDRAWAL.name());
        assertEquals("TRANSFER", TransactionType.TRANSFER.name());
        
        TransactionType[] types = TransactionType.values();
        assertEquals(3, types.length);
        assertEquals(TransactionType.DEPOSIT, types[0]);
        assertEquals(TransactionType.WITHDRAWAL, types[1]);
        assertEquals(TransactionType.TRANSFER, types[2]);
        
        assertEquals(TransactionType.DEPOSIT, TransactionType.valueOf("DEPOSIT"));
        assertEquals(TransactionType.WITHDRAWAL, TransactionType.valueOf("WITHDRAWAL"));
        assertEquals(TransactionType.TRANSFER, TransactionType.valueOf("TRANSFER"));
    }

    @Test
    void testEquals() {
        assertTrue(transaction.equals(transaction2));
        assertTrue(transaction2.equals(transaction));
        assertTrue(transaction.equals(transaction));
    }

    @Test
    void testNotEquals() {
        transaction2.setTransactionId(2L);
        assertFalse(transaction.equals(transaction2));
        assertNotEquals(transaction, null);
        assertNotEquals(transaction, "not a transaction");
    }

    @Test
    void testNotEqualsWithDifferentFields() {
        transaction2.setTransactionType(TransactionType.WITHDRAWAL);
        assertFalse(transaction.equals(transaction2));

        transaction2.setTransactionType(TransactionType.DEPOSIT);
        transaction2.setAmount(BigDecimal.valueOf(200.00));
        assertFalse(transaction.equals(transaction2));

        transaction2.setAmount(BigDecimal.valueOf(100.00));
        transaction2.setDescription("Different description");
        assertFalse(transaction.equals(transaction2));

        transaction2.setDescription("Test deposit");
        transaction2.setAccountId(2L);
        assertFalse(transaction.equals(transaction2));
    }

    @Test
    void testHashCode() {
        assertEquals(transaction.hashCode(), transaction2.hashCode());
        
        transaction2.setTransactionId(2L);
        assertNotEquals(transaction.hashCode(), transaction2.hashCode());
    }

    @Test
    void testToString() {
        String toString = transaction.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("Transaction"));
        assertTrue(toString.contains("transactionId=1"));
        assertTrue(toString.contains("transactionType=DEPOSIT"));
        assertTrue(toString.contains("amount=100"));
        assertTrue(toString.contains("description=Test deposit"));
        assertTrue(toString.contains("accountId=1"));
        assertTrue(toString.contains("referenceNumber=TXN123456"));
    }

    @Test
    void testSettersAndGetters() {
        Transaction newTransaction = new Transaction();
        
        newTransaction.setTransactionId(99L);
        assertEquals(99L, newTransaction.getTransactionId());
        
        newTransaction.setTransactionType(TransactionType.TRANSFER);
        assertEquals(TransactionType.TRANSFER, newTransaction.getTransactionType());
        
        newTransaction.setAmount(BigDecimal.valueOf(750.50));
        assertEquals(BigDecimal.valueOf(750.50), newTransaction.getAmount());
        
        newTransaction.setDescription("Transfer to account");
        assertEquals("Transfer to account", newTransaction.getDescription());
        
        LocalDateTime now = LocalDateTime.now();
        newTransaction.setTransactionDate(now);
        assertEquals(now, newTransaction.getTransactionDate());
        
        newTransaction.setAccountId(99L);
        assertEquals(99L, newTransaction.getAccountId());
        
        newTransaction.setToAccountId(88L);
        assertEquals(88L, newTransaction.getToAccountId());
        
        newTransaction.setReferenceNumber("TXN999999");
        assertEquals("TXN999999", newTransaction.getReferenceNumber());
        
        newTransaction.setIsDeleted(true);
        assertTrue(newTransaction.getIsDeleted());
        
        newTransaction.setDeletedAt(now);
        assertEquals(now, newTransaction.getDeletedAt());
    }

    @Test
    void testTransferTransaction() {
        Transaction transferTransaction = new Transaction();
        transferTransaction.setTransactionType(TransactionType.TRANSFER);
        transferTransaction.setAmount(BigDecimal.valueOf(500.00));
        transferTransaction.setAccountId(1L);
        transferTransaction.setToAccountId(2L);
        transferTransaction.setReferenceNumber("TXN-TRANSFER-123");

        assertEquals(TransactionType.TRANSFER, transferTransaction.getTransactionType());
        assertEquals(1L, transferTransaction.getAccountId());
        assertEquals(2L, transferTransaction.getToAccountId());
        assertEquals("TXN-TRANSFER-123", transferTransaction.getReferenceNumber());
    }
}