package com.citibank.minibank.dto;

import com.citibank.minibank.entity.Transaction;
import com.citibank.minibank.entity.Transaction.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TransactionMapperTest {

    @InjectMocks
    private TransactionMapper transactionMapper;

    private Transaction transaction;
    private TransactionDto transactionDto;

    @BeforeEach
    void setUp() {
        transaction = new Transaction();
        transaction.setTransactionId(1L);
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setAmount(BigDecimal.valueOf(100.00));
        transaction.setDescription("Test deposit");
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setReferenceNumber("TXN123456");
        transaction.setAccountId(1L); // Use account ID instead of Account object
        transaction.setToAccountId(2L); // Use account ID instead of Account object
        transaction.setIsDeleted(false);

        transactionDto = new TransactionDto();
        transactionDto.setTransactionId(1L);
        transactionDto.setTransactionType(TransactionType.DEPOSIT);
        transactionDto.setAmount(BigDecimal.valueOf(100.00));
        transactionDto.setDescription("Test deposit");
        transactionDto.setAccountId(1L);
        transactionDto.setToAccountId(2L);
        transactionDto.setAccountNumber("ACC123456789");
        transactionDto.setToAccountNumber("ACC987654321");
    }

    @Test
    void toDto_Success() {
        TransactionDto result = transactionMapper.toDto(transaction);

        assertNotNull(result);
        assertEquals(transaction.getTransactionId(), result.getTransactionId());
        assertEquals(transaction.getTransactionType(), result.getTransactionType());
        assertEquals(transaction.getAmount(), result.getAmount());
        assertEquals(transaction.getDescription(), result.getDescription());
        assertEquals(transaction.getTransactionDate(), result.getTransactionDate());
        assertEquals(transaction.getReferenceNumber(), result.getReferenceNumber());
        assertEquals(transaction.getAccountId(), result.getAccountId());
        assertEquals(transaction.getToAccountId(), result.getToAccountId());
    }

    @Test
    void toDto_NullTransaction_ReturnsNull() {
        TransactionDto result = transactionMapper.toDto(null);
        assertNull(result);
    }

    @Test
    void toDto_TransactionWithoutToAccount_Success() {
        transaction.setToAccountId(null);

        TransactionDto result = transactionMapper.toDto(transaction);

        assertNotNull(result);
        assertEquals(transaction.getTransactionId(), result.getTransactionId());
        assertNull(result.getToAccountId());
    }

    @Test
    void toDto_TransferTransaction_Success() {
        transaction.setTransactionType(TransactionType.TRANSFER);

        TransactionDto result = transactionMapper.toDto(transaction);

        assertNotNull(result);
        assertEquals(TransactionType.TRANSFER, result.getTransactionType());
        assertEquals(transaction.getAccountId(), result.getAccountId());
        assertEquals(transaction.getToAccountId(), result.getToAccountId());
    }

    @Test
    void toEntity_Success() {
        Transaction result = transactionMapper.toEntity(transactionDto);

        assertNotNull(result);
        assertEquals(transactionDto.getTransactionId(), result.getTransactionId());
        assertEquals(transactionDto.getTransactionType(), result.getTransactionType());
        assertEquals(transactionDto.getAmount(), result.getAmount());
        assertEquals(transactionDto.getDescription(), result.getDescription());
        assertEquals(transactionDto.getTransactionDate(), result.getTransactionDate());
        assertEquals(transactionDto.getReferenceNumber(), result.getReferenceNumber());
        assertEquals(transactionDto.getAccountId(), result.getAccountId());
        assertEquals(transactionDto.getToAccountId(), result.getToAccountId());
    }

    @Test
    void toEntity_NullDto_ReturnsNull() {
        Transaction result = transactionMapper.toEntity(null);
        assertNull(result);
    }

    @Test
    void toDtoList_Success() {
        Transaction transaction2 = new Transaction();
        transaction2.setTransactionId(2L);
        transaction2.setTransactionType(TransactionType.WITHDRAWAL);
        transaction2.setAmount(BigDecimal.valueOf(50.00));
        transaction2.setDescription("Test withdrawal");
        transaction2.setAccountId(1L);
        transaction2.setReferenceNumber("TXN654321");
        transaction2.setIsDeleted(false);

        List<Transaction> transactions = Arrays.asList(transaction, transaction2);

        List<TransactionDto> result = transactionMapper.toDtoList(transactions);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(transaction.getTransactionId(), result.get(0).getTransactionId());
        assertEquals(transaction2.getTransactionId(), result.get(1).getTransactionId());
    }

    @Test
    void toDtoList_EmptyList_ReturnsEmptyList() {
        List<TransactionDto> result = transactionMapper.toDtoList(Arrays.asList());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
