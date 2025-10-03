package com.citibank.minibank.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.citibank.minibank.dto.TransactionDto;
import com.citibank.minibank.dto.TransactionMapper;
import com.citibank.minibank.entity.Account;
import com.citibank.minibank.entity.Account.AccountType;
import com.citibank.minibank.entity.Transaction;
import com.citibank.minibank.entity.Transaction.TransactionType;
import com.citibank.minibank.exception.NoBalanceException;
import com.citibank.minibank.exception.TransactionNotFoundException;
import com.citibank.minibank.repo.AccountRepo;
import com.citibank.minibank.repo.TransactionRepo;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepo transactionRepo;

    @Mock
    private AccountService accountService;

    @Mock
    private AccountRepo accountRepo;

    @Mock
    private TransactionMapper transactionMapper;

    @InjectMocks
    private TransactionService transactionService;

    private Account account;
    private Account toAccount;
    private Transaction transaction;
    private TransactionDto transactionDto;
    private TransactionDto.DepositRequest depositRequest;
    private TransactionDto.WithdrawalRequest withdrawalRequest;
    private TransactionDto.TransferRequest transferRequest;

    @BeforeEach
    void setUp() {
        // Setup account
        account = new Account();
        account.setAccountId(1L);
        account.setAccountNumber("ACC1234567890");
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(BigDecimal.valueOf(1000.00));
        account.setCustomerId(1L);
        account.setIsDeleted(false);

        // Setup destination account for transfers
        toAccount = new Account();
        toAccount.setAccountId(2L);
        toAccount.setAccountNumber("ACC0987654321");
        toAccount.setAccountType(AccountType.CURRENT);
        toAccount.setBalance(BigDecimal.valueOf(500.00));
        toAccount.setCustomerId(2L);
        toAccount.setIsDeleted(false);

        // Setup transaction
        transaction = new Transaction();
        transaction.setTransactionId(1L);
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setAmount(BigDecimal.valueOf(100.00));
        transaction.setDescription("Test deposit");
        transaction.setAccountId(1L);
        transaction.setReferenceNumber("TXN123456");
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setIsDeleted(false);

        // Setup transaction DTO
        transactionDto = new TransactionDto();
        transactionDto.setTransactionId(1L);
        transactionDto.setTransactionType(TransactionType.DEPOSIT);
        transactionDto.setAmount(BigDecimal.valueOf(100.00));
        transactionDto.setDescription("Test deposit");
        transactionDto.setAccountId(1L);

        // Setup request objects
        depositRequest = new TransactionDto.DepositRequest();
        depositRequest.setAccountId(1L);
        depositRequest.setAmount(BigDecimal.valueOf(100.00));
        depositRequest.setDescription("Test deposit");

        withdrawalRequest = new TransactionDto.WithdrawalRequest();
        withdrawalRequest.setAccountId(1L);
        withdrawalRequest.setAmount(BigDecimal.valueOf(50.00));
        withdrawalRequest.setDescription("Test withdrawal");

        transferRequest = new TransactionDto.TransferRequest();
        transferRequest.setFromAccountId(1L);
        transferRequest.setToAccountId(2L);
        transferRequest.setAmount(BigDecimal.valueOf(200.00));
        transferRequest.setDescription("Test transfer");
    }

    @Test
    void deposit_Success() {
        when(accountService.getAccountEntity(1L)).thenReturn(account);
        when(accountService.updateAccount(any(Account.class))).thenReturn(account);
        when(transactionRepo.save(any(Transaction.class))).thenReturn(transaction);
        when(transactionMapper.toDto(any(Transaction.class))).thenReturn(transactionDto);

        TransactionDto result = transactionService.deposit(depositRequest);

        assertNotNull(result);
        assertEquals(TransactionType.DEPOSIT, result.getTransactionType());
        verify(accountService).getAccountEntity(1L);
        verify(accountService).updateAccount(any(Account.class));
        verify(transactionRepo).save(any(Transaction.class));
    }

    @Test
    void deposit_AccountNotFound_ThrowsException() {
        when(accountService.getAccountEntity(1L)).thenThrow(new RuntimeException("Account not found"));

        assertThrows(RuntimeException.class, () -> transactionService.deposit(depositRequest));

        verify(accountService).getAccountEntity(1L);
        verify(transactionRepo, never()).save(any(Transaction.class));
    }

    @Test
    void withdraw_Success() {
        when(accountService.getAccountEntity(1L)).thenReturn(account);
        when(accountService.updateAccount(any(Account.class))).thenReturn(account);
        when(transactionRepo.save(any(Transaction.class))).thenReturn(transaction);
        when(transactionMapper.toDto(any(Transaction.class))).thenReturn(transactionDto);

        TransactionDto result = transactionService.withdraw(withdrawalRequest);

        assertNotNull(result);
        verify(accountService).getAccountEntity(1L);
        verify(accountService).updateAccount(any(Account.class));
        verify(transactionRepo).save(any(Transaction.class));
    }

    @Test
    void withdraw_InsufficientBalance_ThrowsException() {
        account.setBalance(BigDecimal.valueOf(10.00));
        when(accountService.getAccountEntity(1L)).thenReturn(account);

        NoBalanceException exception = assertThrows(
            NoBalanceException.class,
            () -> transactionService.withdraw(withdrawalRequest)
        );

        assertNotNull(exception.getMessage());
        verify(accountService).getAccountEntity(1L);
        verify(transactionRepo, never()).save(any(Transaction.class));
    }

    @Test
    void transfer_Success() {
        when(accountService.getAccountEntity(1L)).thenReturn(account);
        when(accountService.getAccountEntity(2L)).thenReturn(toAccount);
        when(accountService.updateAccount(any(Account.class))).thenReturn(account, toAccount);
        when(transactionRepo.save(any(Transaction.class))).thenReturn(transaction);
        when(transactionMapper.toDto(any(Transaction.class))).thenReturn(transactionDto);

        TransactionDto result = transactionService.transfer(transferRequest);

        assertNotNull(result);
        verify(accountService).getAccountEntity(1L);
        verify(accountService).getAccountEntity(2L);
        verify(accountService, times(2)).updateAccount(any(Account.class));
        verify(transactionRepo).save(any(Transaction.class));
    }

    @Test
    void transfer_InsufficientBalance_ThrowsException() {
        account.setBalance(BigDecimal.valueOf(50.00));
        when(accountService.getAccountEntity(1L)).thenReturn(account);
        when(accountService.getAccountEntity(2L)).thenReturn(toAccount);

        NoBalanceException exception = assertThrows(
            NoBalanceException.class,
            () -> transactionService.transfer(transferRequest)
        );

        assertNotNull(exception.getMessage());
        verify(transactionRepo, never()).save(any(Transaction.class));
    }

    @Test
    void transfer_SameAccount_ThrowsException() {
        transferRequest.setToAccountId(1L); // Same as fromAccountId
        when(accountService.getAccountEntity(1L)).thenReturn(account);

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> transactionService.transfer(transferRequest)
        );

        assertTrue(exception.getMessage().contains("Cannot transfer to the same account"));
        verify(transactionRepo, never()).save(any(Transaction.class));
    }

    @Test
    void getTransactionById_Success() {
        when(transactionRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.of(transaction));
        when(transactionMapper.toDto(any(Transaction.class))).thenReturn(transactionDto);

        TransactionDto result = transactionService.getTransactionById(1L);

        assertNotNull(result);
        assertEquals(transactionDto.getTransactionId(), result.getTransactionId());
        verify(transactionRepo).findByIdAndNotDeleted(1L);
    }

    @Test
    void getTransactionById_NotFound_ThrowsException() {
        when(transactionRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.empty());

        TransactionNotFoundException exception = assertThrows(
            TransactionNotFoundException.class,
            () -> transactionService.getTransactionById(1L)
        );

        assertNotNull(exception.getMessage());
    }

    @Test
    void getTransactionsByAccountId_Success() {
        List<Transaction> transactions = Arrays.asList(transaction);
        List<TransactionDto> transactionDtos = Arrays.asList(transactionDto);

        when(accountService.getAccountEntity(1L)).thenReturn(account);
        when(transactionRepo.findByAccountIdOrderByTransactionDateDesc(1L)).thenReturn(transactions);
        when(transactionMapper.toDtoList(transactions)).thenReturn(transactionDtos);

        List<TransactionDto> result = transactionService.getTransactionsByAccountId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(accountService).getAccountEntity(1L);
        verify(transactionRepo).findByAccountIdOrderByTransactionDateDesc(1L);
    }

    @Test
    void getTransactionsByAccountId_ExcludesSoftDeleted() {
        when(accountService.getAccountEntity(1L)).thenReturn(account);
        when(transactionRepo.findByAccountIdOrderByTransactionDateDesc(1L)).thenReturn(Collections.emptyList());
        when(transactionMapper.toDtoList(any())).thenReturn(Collections.emptyList());

        List<TransactionDto> result = transactionService.getTransactionsByAccountId(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(transactionRepo).findByAccountIdOrderByTransactionDateDesc(1L);
    }

    @Test
    void getAllTransactionsByAccountId_Success() {
        List<Transaction> transactions = Arrays.asList(transaction);
        List<TransactionDto> transactionDtos = Arrays.asList(transactionDto);

        when(accountService.getAccountEntity(1L)).thenReturn(account);
        when(transactionRepo.findAllTransactionsByAccountId(1L)).thenReturn(transactions);
        when(transactionMapper.toDtoList(transactions)).thenReturn(transactionDtos);

        List<TransactionDto> result = transactionService.getAllTransactionsByAccountId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(accountService).getAccountEntity(1L);
        verify(transactionRepo).findAllTransactionsByAccountId(1L);
    }

    @Test
    void getTransactionsByAccountIdAndType_Success() {
        List<Transaction> transactions = Arrays.asList(transaction);
        List<TransactionDto> transactionDtos = Arrays.asList(transactionDto);

        when(accountService.getAccountEntity(1L)).thenReturn(account);
        when(transactionRepo.findByAccountIdAndTransactionType(1L, TransactionType.DEPOSIT)).thenReturn(transactions);
        when(transactionMapper.toDtoList(transactions)).thenReturn(transactionDtos);

        List<TransactionDto> result = transactionService.getTransactionsByAccountIdAndType(1L, TransactionType.DEPOSIT);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(accountService).getAccountEntity(1L);
        verify(transactionRepo).findByAccountIdAndTransactionType(1L, TransactionType.DEPOSIT);
    }

    @Test
    void getTransactionByReferenceNumber_Success() {
        when(transactionRepo.findByReferenceNumber("TXN123456")).thenReturn(Optional.of(transaction));
        when(transactionMapper.toDto(any(Transaction.class))).thenReturn(transactionDto);

        TransactionDto result = transactionService.getTransactionByReferenceNumber("TXN123456");

        assertNotNull(result);
        verify(transactionRepo).findByReferenceNumber("TXN123456");
    }

    @Test
    void getTransactionByReferenceNumber_NotFound_ThrowsException() {
        when(transactionRepo.findByReferenceNumber("INVALID")).thenReturn(Optional.empty());

        TransactionNotFoundException exception = assertThrows(
            TransactionNotFoundException.class,
            () -> transactionService.getTransactionByReferenceNumber("INVALID")
        );

        assertTrue(exception.getMessage().contains("Transaction not found with reference number"));
    }

    @Test
    void deleteTransaction_Success() {
        when(transactionRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.of(transaction));

        transactionService.deleteTransaction(1L);

        verify(transactionRepo).findByIdAndNotDeleted(1L);
        verify(transactionRepo).softDeleteById(eq(1L), any(LocalDateTime.class));
    }

    @Test
    void deleteTransaction_NotFound_ThrowsException() {
        when(transactionRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.empty());

        TransactionNotFoundException exception = assertThrows(
            TransactionNotFoundException.class,
            () -> transactionService.deleteTransaction(1L)
        );

        assertNotNull(exception.getMessage());
        verify(transactionRepo, never()).softDeleteById(anyLong(), any(LocalDateTime.class));
    }

    @Test
    void getTransactionsByDateRange_Success() {
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        LocalDateTime endDate = LocalDateTime.now();
        List<Transaction> transactions = Arrays.asList(transaction);
        List<TransactionDto> transactionDtos = Arrays.asList(transactionDto);

        when(accountService.getAccountEntity(1L)).thenReturn(account);
        when(transactionRepo.findByAccountIdAndDateRange(1L, startDate, endDate)).thenReturn(transactions);
        when(transactionMapper.toDtoList(transactions)).thenReturn(transactionDtos);

        List<TransactionDto> result = transactionService.getTransactionsByDateRange(1L, startDate, endDate);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(accountService).getAccountEntity(1L);
        verify(transactionRepo).findByAccountIdAndDateRange(1L, startDate, endDate);
    }

    // BRANCH COVERAGE IMPROVEMENT TESTS

    @Test
    void deposit_WithNullDescription_UsesDefaultDescription() {
        depositRequest.setDescription(null);
        
        when(accountService.getAccountEntity(1L)).thenReturn(account);
        when(accountService.updateAccount(any(Account.class))).thenReturn(account);
        when(transactionRepo.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction savedTransaction = invocation.getArgument(0);
            assertEquals("Deposit", savedTransaction.getDescription());
            return savedTransaction;
        });
        when(transactionMapper.toDto(any(Transaction.class))).thenReturn(transactionDto);

        TransactionDto result = transactionService.deposit(depositRequest);

        assertNotNull(result);
        verify(transactionRepo).save(argThat(t -> "Deposit".equals(t.getDescription())));
    }

    @Test
    void withdraw_WithNullDescription_UsesDefaultDescription() {
        withdrawalRequest.setDescription(null);
        
        when(accountService.getAccountEntity(1L)).thenReturn(account);
        when(accountService.updateAccount(any(Account.class))).thenReturn(account);
        when(transactionRepo.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction savedTransaction = invocation.getArgument(0);
            assertEquals("Withdrawal", savedTransaction.getDescription());
            return savedTransaction;
        });
        when(transactionMapper.toDto(any(Transaction.class))).thenReturn(transactionDto);

        TransactionDto result = transactionService.withdraw(withdrawalRequest);

        assertNotNull(result);
        verify(transactionRepo).save(argThat(t -> "Withdrawal".equals(t.getDescription())));
    }

    @Test
    void transfer_WithNullDescription_UsesDefaultDescription() {
        transferRequest.setDescription(null);
        
        when(accountService.getAccountEntity(1L)).thenReturn(account);
        when(accountService.getAccountEntity(2L)).thenReturn(toAccount);
        when(accountService.updateAccount(any(Account.class))).thenReturn(account, toAccount);
        when(transactionRepo.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction savedTransaction = invocation.getArgument(0);
            assertTrue(savedTransaction.getDescription().startsWith("Transfer to " + toAccount.getAccountNumber()));
            return savedTransaction;
        });
        when(transactionMapper.toDto(any(Transaction.class))).thenReturn(transactionDto);

        TransactionDto result = transactionService.transfer(transferRequest);

        assertNotNull(result);
        verify(transactionRepo).save(argThat(t -> 
            t.getDescription().startsWith("Transfer to " + toAccount.getAccountNumber())));
    }

    @Test
    void transfer_WithDescription_UsesCustomDescription() {
        transferRequest.setDescription("Monthly allowance");
        
        when(accountService.getAccountEntity(1L)).thenReturn(account);
        when(accountService.getAccountEntity(2L)).thenReturn(toAccount);
        when(accountService.updateAccount(any(Account.class))).thenReturn(account, toAccount);
        when(transactionRepo.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction savedTransaction = invocation.getArgument(0);
            assertTrue(savedTransaction.getDescription().contains("Monthly allowance"));
            assertTrue(savedTransaction.getDescription().contains("Transfer to " + toAccount.getAccountNumber()));
            return savedTransaction;
        });
        when(transactionMapper.toDto(any(Transaction.class))).thenReturn(transactionDto);

        TransactionDto result = transactionService.transfer(transferRequest);

        assertNotNull(result);
        verify(transactionRepo).save(argThat(t -> 
            t.getDescription().contains("Monthly allowance") && 
            t.getDescription().contains("Transfer to " + toAccount.getAccountNumber())));
    }


}
