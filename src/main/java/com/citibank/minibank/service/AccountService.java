package com.citibank.minibank.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.citibank.minibank.dto.AccountDto;
import com.citibank.minibank.dto.AccountMapper;
import com.citibank.minibank.entity.Account;
import com.citibank.minibank.entity.Account.AccountType;
import com.citibank.minibank.entity.Customer;
import com.citibank.minibank.exception.AccountNotFoundException;
import com.citibank.minibank.exception.CustomerNotFoundException;
import com.citibank.minibank.repo.AccountRepo;
import com.citibank.minibank.repo.CustomerRepo;
import com.citibank.minibank.repo.TransactionRepo;

/**
 * Service layer for Account management with soft delete functionality.
 * Uses manual relationship management instead of JPA cascade operations.
 */
@Service
@Transactional
public class AccountService {

    private final AccountRepo accountRepo;
    private final CustomerRepo customerRepo;
    private final TransactionRepo transactionRepo;
    private final AccountMapper accountMapper;

    public AccountService(AccountRepo accountRepo, CustomerRepo customerRepo,
                         TransactionRepo transactionRepo, AccountMapper accountMapper) {
        this.accountRepo = accountRepo;
        this.customerRepo = customerRepo;
        this.transactionRepo = transactionRepo;
        this.accountMapper = accountMapper;
    }

    /**
     * Creates a new account for an existing customer.
     * @param request Account creation request
     * @return Created account DTO
     */
    @Transactional
    public AccountDto createAccount(AccountDto.CreateAccountRequest request) {
        Customer customer = customerRepo.findByIdAndNotDeleted(request.getCustomerId())
            .orElseThrow(() -> new CustomerNotFoundException(request.getCustomerId()));

        Account account = new Account();
        account.setAccountNumber(generateAccountNumber());
        account.setAccountType(request.getAccountType());
        account.setBalance(request.getInitialDeposit() != null ? request.getInitialDeposit() : BigDecimal.ZERO);
        account.setCustomerId(customer.getCustomerId());

        Account savedAccount = accountRepo.save(account);
        return accountMapper.toDto(savedAccount);
    }

    /**
     * Retrieves account by ID, excluding soft deleted records.
     * @param accountId Account ID to find
     * @return Account DTO
     */
    @Transactional(readOnly = true)
    public AccountDto getAccountById(Long accountId) {
        Account account = accountRepo.findByIdAndNotDeleted(accountId)
            .orElseThrow(() -> new AccountNotFoundException(accountId));
        return accountMapper.toDto(account);
    }

    /**
     * Retrieves account by account number, excluding soft deleted records.
     * @param accountNumber Account number to find
     * @return Account DTO
     */
    @Transactional(readOnly = true)
    public AccountDto getAccountByAccountNumber(String accountNumber) {
        Account account = accountRepo.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with account number: " + accountNumber));
        
        AccountDto accountDto = accountMapper.toDto(account);
        
        // Populate customer name
        accountRepo.findCustomerByAccountId(account.getAccountId())
                .ifPresent(customer -> {
                    String fullName = customer.getFirstName() + " " + customer.getLastName();
                    accountDto.setCustomerName(fullName);
                });
        
        return accountDto;
    }

    /**
     * Retrieves all accounts for a customer, excluding soft deleted records.
     * @param customerId Customer ID
     * @return List of account DTOs
     */
    @Transactional(readOnly = true)
    public List<AccountDto> getAccountsByCustomerId(Long customerId) {
        // Verify customer exists and is not deleted
        customerRepo.findByIdAndNotDeleted(customerId)
            .orElseThrow(() -> new CustomerNotFoundException(customerId));

        List<Account> accounts = accountRepo.findByCustomerId(customerId);
        return accountMapper.toDtoList(accounts);
    }

    /**
     * Retrieves accounts by customer and account type, excluding soft deleted records.
     * @param customerId Customer ID
     * @param accountType Account type filter
     * @return List of account DTOs
     */
    @Transactional(readOnly = true)
    public List<AccountDto> getAccountsByCustomerAndType(Long customerId, AccountType accountType) {
        // Verify customer exists and is not deleted
        customerRepo.findByIdAndNotDeleted(customerId)
            .orElseThrow(() -> new CustomerNotFoundException(customerId));

        List<Account> accounts = accountRepo.findByCustomerIdAndAccountType(customerId, accountType);
        return accountMapper.toDtoList(accounts);
    }

    /**
     * Retrieves all non-deleted accounts.
     * @return List of account DTOs
     */
    @Transactional(readOnly = true)
    public List<AccountDto> getAllAccounts() {
        List<Account> accounts = accountRepo.findAllNotDeleted();
        return accountMapper.toDtoList(accounts);
    }

    /**
     * Soft deletes an account and all associated transactions.
     * Uses manual cascade deletion instead of JPA cascade operations.
     * @param accountId Account ID to delete
     */
    @Transactional
    public void deleteAccount(Long accountId) {
        Account account = accountRepo.findByIdAndNotDeleted(accountId)
            .orElseThrow(() -> new AccountNotFoundException(accountId));

        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException("Cannot delete account with non-zero balance");
        }

        LocalDateTime deletedAt = LocalDateTime.now();

        // First, soft delete all transactions for this account
        transactionRepo.softDeleteAllByAccountId(accountId, deletedAt);

        // Then, soft delete the account
        accountRepo.softDeleteById(accountId, deletedAt, deletedAt);
    }

    /**
     * Gets account entity for internal service use, excluding soft deleted records.
     * @param accountId Account ID
     * @return Account entity
     */
    @Transactional(readOnly = true)
    public Account getAccountEntity(Long accountId) {
        return accountRepo.findByIdAndNotDeleted(accountId)
            .orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    /**
     * Gets account entity by account number for internal service use, excluding soft deleted records.
     * @param accountNumber Account number
     * @return Account entity
     */
    @Transactional(readOnly = true)
    public Account getAccountEntityByAccountNumber(String accountNumber) {
        return accountRepo.findByAccountNumber(accountNumber)
            .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    /**
     * Updates account balance (used by TransactionService).
     * @param account Account to update
     * @return Updated account
     */
    @Transactional
    public Account updateAccount(Account account) {
        return accountRepo.save(account);
    }

    /**
     * Generates a unique account number.
     * @return Generated account number
     */
    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = "ACC" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        } while (accountRepo.existsByAccountNumber(accountNumber));
        return accountNumber;
    }
}
