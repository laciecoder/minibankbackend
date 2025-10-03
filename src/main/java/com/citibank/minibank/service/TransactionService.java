package com.citibank.minibank.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.citibank.minibank.dto.TransactionDto;
import com.citibank.minibank.dto.TransactionMapper;
import com.citibank.minibank.entity.Account;
import com.citibank.minibank.entity.Transaction;
import com.citibank.minibank.entity.Transaction.TransactionType;
import com.citibank.minibank.exception.NoBalanceException;
import com.citibank.minibank.exception.TransactionNotFoundException;
import com.citibank.minibank.repo.AccountRepo;
import com.citibank.minibank.repo.TransactionRepo;

/**
 * Service layer for Transaction management with soft delete functionality.
 * Uses manual relationship management instead of JPA cascade operations.
 */
@Service
@Transactional
public class TransactionService {

    private final TransactionRepo transactionRepo;
    private final AccountService accountService;
    private final AccountRepo accountRepo;
    private final TransactionMapper transactionMapper;

    public TransactionService(TransactionRepo transactionRepo, AccountService accountService,
                            AccountRepo accountRepo, TransactionMapper transactionMapper) {
        this.transactionRepo = transactionRepo;
        this.accountService = accountService;
        this.accountRepo = accountRepo;
        this.transactionMapper = transactionMapper;
    }

    /**
     * Processes a deposit transaction with proper balance update.
     * @param request Deposit request details
     * @return Created transaction DTO
     */
    @Transactional
    public TransactionDto deposit(TransactionDto.DepositRequest request) {
        Account account = accountService.getAccountEntity(request.getAccountId());

        Transaction transaction = new Transaction();
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setAmount(request.getAmount());
        transaction.setDescription(request.getDescription() != null ? request.getDescription() : "Deposit");
        transaction.setAccountId(account.getAccountId());
        transaction.setReferenceNumber(generateReferenceNumber());

        // Update account balance
        account.setBalance(account.getBalance().add(request.getAmount()));
        accountService.updateAccount(account);

        Transaction savedTransaction = transactionRepo.save(transaction);
        return transactionMapper.toDto(savedTransaction);
    }

    /**
     * Processes a withdrawal transaction with balance validation.
     * @param request Withdrawal request details
     * @return Created transaction DTO
     */
    @Transactional
    public TransactionDto withdraw(TransactionDto.WithdrawalRequest request) {
        Account account = accountService.getAccountEntity(request.getAccountId());

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new NoBalanceException(account.getBalance(), request.getAmount());
        }

        Transaction transaction = new Transaction();
        transaction.setTransactionType(TransactionType.WITHDRAWAL);
        transaction.setAmount(request.getAmount());
        transaction.setDescription(request.getDescription() != null ? request.getDescription() : "Withdrawal");
        transaction.setAccountId(account.getAccountId());
        transaction.setReferenceNumber(generateReferenceNumber());

        // Update account balance
        account.setBalance(account.getBalance().subtract(request.getAmount()));
        accountService.updateAccount(account);

        Transaction savedTransaction = transactionRepo.save(transaction);
        return transactionMapper.toDto(savedTransaction);
    }

    /**
     * Processes a transfer between two accounts with balance validation.
     * @param request Transfer request details
     * @return Created transaction DTO
     */
    @Transactional
    public TransactionDto transfer(TransactionDto.TransferRequest request) {
        Account fromAccount = accountService.getAccountEntity(request.getFromAccountId());
        Account toAccount = accountService.getAccountEntity(request.getToAccountId());

        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new NoBalanceException(fromAccount.getBalance(), request.getAmount());
        }

        if (fromAccount.getAccountId().equals(toAccount.getAccountId())) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        String referenceNumber = generateReferenceNumber();

        // Create debit transaction for sender
        Transaction debitTransaction = new Transaction();
        debitTransaction.setTransactionType(TransactionType.TRANSFER);
        debitTransaction.setAmount(request.getAmount());
        debitTransaction.setDescription(request.getDescription() != null ?
            "Transfer to " + toAccount.getAccountNumber() + " - " + request.getDescription() :
            "Transfer to " + toAccount.getAccountNumber());
        debitTransaction.setAccountId(fromAccount.getAccountId());
        debitTransaction.setToAccountId(toAccount.getAccountId());
        debitTransaction.setReferenceNumber(referenceNumber);

        // Update account balances
        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));

        accountService.updateAccount(fromAccount);
        accountService.updateAccount(toAccount);

        Transaction savedTransaction = transactionRepo.save(debitTransaction);
        return transactionMapper.toDto(savedTransaction);
    }

    /**
     * Retrieves transaction by ID, excluding soft deleted records.
     * @param transactionId Transaction ID
     * @return Transaction DTO
     */
    @Transactional(readOnly = true)
    public TransactionDto getTransactionById(Long transactionId) {
        Transaction transaction = transactionRepo.findByIdAndNotDeleted(transactionId)
            .orElseThrow(() -> new TransactionNotFoundException(transactionId));
        return transactionMapper.toDto(transaction);
    }

    /**
     * Retrieves all transactions for an account, excluding soft deleted records.
     * @param accountId Account ID
     * @return List of transaction DTOs
     */
    @Transactional(readOnly = true)
    public List<TransactionDto> getTransactionsByAccountId(Long accountId) {
        // Verify account exists and is not deleted
        accountService.getAccountEntity(accountId);

        List<Transaction> transactions = transactionRepo.findByAccountIdOrderByTransactionDateDesc(accountId);
        return transactionMapper.toDtoList(transactions);
    }

    /**
     * Retrieves all transactions (both outgoing and incoming) for an account.
     * @param accountId Account ID
     * @return List of transaction DTOs
     */
    @Transactional(readOnly = true)
    public List<TransactionDto> getAllTransactionsByAccountId(Long accountId) {
        // Verify account exists and is not deleted
        accountService.getAccountEntity(accountId);

        List<Transaction> transactions = transactionRepo.findAllTransactionsByAccountId(accountId);
        return transactionMapper.toDtoList(transactions);
    }

    /**
     * Retrieves transactions by account and type, excluding soft deleted records.
     * @param accountId Account ID
     * @param transactionType Transaction type filter
     * @return List of transaction DTOs
     */
    @Transactional(readOnly = true)
    public List<TransactionDto> getTransactionsByAccountIdAndType(Long accountId, TransactionType transactionType) {
        // Verify account exists and is not deleted
        accountService.getAccountEntity(accountId);

        List<Transaction> transactions = transactionRepo.findByAccountIdAndTransactionType(accountId, transactionType);
        return transactionMapper.toDtoList(transactions);
    }

    /**
     * Retrieves transactions within a date range, excluding soft deleted records.
     * @param accountId Account ID
     * @param startDate Start date
     * @param endDate End date
     * @return List of transaction DTOs
     */
    @Transactional(readOnly = true)
    public List<TransactionDto> getTransactionsByDateRange(Long accountId, LocalDateTime startDate, LocalDateTime endDate) {
        // Verify account exists and is not deleted
        accountService.getAccountEntity(accountId);

        List<Transaction> transactions = transactionRepo.findByAccountIdAndDateRange(accountId, startDate, endDate);
        return transactionMapper.toDtoList(transactions);
    }

    /**
     * Retrieves transaction by reference number, excluding soft deleted records.
     * @param referenceNumber Reference number
     * @return Transaction DTO
     */
    @Transactional(readOnly = true)
    public TransactionDto getTransactionByReferenceNumber(String referenceNumber) {
        Transaction transaction = transactionRepo.findByReferenceNumber(referenceNumber)
            .orElseThrow(() -> new TransactionNotFoundException("Transaction not found with reference number: " + referenceNumber));
        return transactionMapper.toDto(transaction);
    }

    /**
     * Soft deletes a transaction.
     * @param transactionId Transaction ID to delete
     */
    @Transactional
    public void deleteTransaction(Long transactionId) {
        Transaction transaction = transactionRepo.findByIdAndNotDeleted(transactionId)
            .orElseThrow(() -> new TransactionNotFoundException(transactionId));

        LocalDateTime deletedAt = LocalDateTime.now();
        transactionRepo.softDeleteById(transactionId, deletedAt);
    }

    /**
     * Generates a unique reference number for transactions.
     * @return Generated reference number
     */
    private String generateReferenceNumber() {
        return "TXN" + System.currentTimeMillis() + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
    }
}
