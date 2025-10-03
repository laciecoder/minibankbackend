package com.citibank.minibank.service;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepo accountRepo;

    @Mock
    private CustomerRepo customerRepo;

    @Mock
    private TransactionRepo transactionRepo;

    @Mock
    private AccountMapper accountMapper;

    @InjectMocks
    private AccountService accountService;

    private Customer customer;
    private Account account;
    private AccountDto accountDto;
    private AccountDto.CreateAccountRequest createRequest;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setCustomerId(1L);
        customer.setFirstName("John");
        customer.setLastName("Doe");
        customer.setEmail("john.doe@example.com");
        customer.setIsDeleted(false);

        account = new Account();
        account.setAccountId(1L);
        account.setAccountNumber("ACC1234567890");
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(BigDecimal.valueOf(1000.00));
        account.setCustomerId(1L);
        account.setCreatedAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());
        account.setIsDeleted(false);

        accountDto = new AccountDto();
        accountDto.setAccountId(1L);
        accountDto.setAccountNumber("ACC1234567890");
        accountDto.setAccountType(AccountType.SAVINGS);
        accountDto.setBalance(BigDecimal.valueOf(1000.00));
        accountDto.setCustomerId(1L);

        createRequest = new AccountDto.CreateAccountRequest();
        createRequest.setCustomerId(1L);
        createRequest.setAccountType(AccountType.SAVINGS);
        createRequest.setInitialDeposit(BigDecimal.valueOf(500.00));
    }

    @Test
    void createAccount_Success() {
        when(customerRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.of(customer));
        when(accountRepo.existsByAccountNumber(anyString())).thenReturn(false);
        when(accountRepo.save(any(Account.class))).thenReturn(account);
        when(accountMapper.toDto(any(Account.class))).thenReturn(accountDto);

        AccountDto result = accountService.createAccount(createRequest);

        assertNotNull(result);
        assertEquals(AccountType.SAVINGS, result.getAccountType());
        verify(customerRepo).findByIdAndNotDeleted(1L);
        verify(accountRepo).save(any(Account.class));
    }

    @Test
    void createAccount_CustomerNotFound_ThrowsException() {
        when(customerRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.empty());

        CustomerNotFoundException exception = assertThrows(
            CustomerNotFoundException.class,
            () -> accountService.createAccount(createRequest)
        );

        assertNotNull(exception.getMessage());
        verify(accountRepo, never()).save(any(Account.class));
    }

    @Test
    void createAccount_CustomerSoftDeleted_ThrowsException() {
        when(customerRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.empty());

        CustomerNotFoundException exception = assertThrows(
            CustomerNotFoundException.class,
            () -> accountService.createAccount(createRequest)
        );

        assertNotNull(exception.getMessage());
        verify(customerRepo).findByIdAndNotDeleted(1L);
        verify(accountRepo, never()).save(any(Account.class));
    }

    @Test
    void getAccountById_Success() {
        when(accountRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.of(account));
        when(accountMapper.toDto(any(Account.class))).thenReturn(accountDto);

        AccountDto result = accountService.getAccountById(1L);

        assertNotNull(result);
        assertEquals(accountDto.getAccountId(), result.getAccountId());
        verify(accountRepo).findByIdAndNotDeleted(1L);
    }

    @Test
    void getAccountById_NotFound_ThrowsException() {
        when(accountRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.empty());

        AccountNotFoundException exception = assertThrows(
            AccountNotFoundException.class,
            () -> accountService.getAccountById(1L)
        );

        assertNotNull(exception.getMessage());
    }

    @Test
    void getAccountById_SoftDeleted_ThrowsException() {
        when(accountRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.empty());

        AccountNotFoundException exception = assertThrows(
            AccountNotFoundException.class,
            () -> accountService.getAccountById(1L)
        );

        assertNotNull(exception.getMessage());
        verify(accountRepo).findByIdAndNotDeleted(1L);
    }

    @Test
    void getAccountByAccountNumber_Success() {
        when(accountRepo.findByAccountNumber("ACC1234567890")).thenReturn(Optional.of(account));
        when(accountMapper.toDto(any(Account.class))).thenReturn(accountDto);

        AccountDto result = accountService.getAccountByAccountNumber("ACC1234567890");

        assertNotNull(result);
        assertEquals(accountDto.getAccountNumber(), result.getAccountNumber());
        verify(accountRepo).findByAccountNumber("ACC1234567890");
    }

    @Test
    void getAccountsByCustomerId_Success() {
        List<Account> accounts = Arrays.asList(account);
        List<AccountDto> accountDtos = Arrays.asList(accountDto);

        when(customerRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.of(customer));
        when(accountRepo.findByCustomerId(1L)).thenReturn(accounts);
        when(accountMapper.toDtoList(accounts)).thenReturn(accountDtos);

        List<AccountDto> result = accountService.getAccountsByCustomerId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(customerRepo).findByIdAndNotDeleted(1L);
        verify(accountRepo).findByCustomerId(1L);
    }

    @Test
    void getAccountsByCustomerId_CustomerNotFound_ThrowsException() {
        when(customerRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.empty());

        CustomerNotFoundException exception = assertThrows(
            CustomerNotFoundException.class,
            () -> accountService.getAccountsByCustomerId(1L)
        );

        assertNotNull(exception.getMessage());
        verify(accountRepo, never()).findByCustomerId(anyLong());
    }

    @Test
    void getAccountsByCustomerId_ExcludesSoftDeleted() {
        when(customerRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.of(customer));
        when(accountRepo.findByCustomerId(1L)).thenReturn(Collections.emptyList());
        when(accountMapper.toDtoList(any())).thenReturn(Collections.emptyList());

        List<AccountDto> result = accountService.getAccountsByCustomerId(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(accountRepo).findByCustomerId(1L);
    }

    @Test
    void getAllAccounts_Success() {
        List<Account> accounts = Arrays.asList(account);
        List<AccountDto> accountDtos = Arrays.asList(accountDto);

        when(accountRepo.findAllNotDeleted()).thenReturn(accounts);
        when(accountMapper.toDtoList(accounts)).thenReturn(accountDtos);

        List<AccountDto> result = accountService.getAllAccounts();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(accountRepo).findAllNotDeleted();
    }

    @Test
    void deleteAccount_Success_CascadesSoftDelete() {
        account.setBalance(BigDecimal.ZERO);
        when(accountRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.of(account));

        accountService.deleteAccount(1L);

        verify(accountRepo).findByIdAndNotDeleted(1L);
        verify(transactionRepo).softDeleteAllByAccountId(eq(1L), any(LocalDateTime.class));
        verify(accountRepo).softDeleteById(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void deleteAccount_NonZeroBalance_ThrowsException() {
        account.setBalance(BigDecimal.valueOf(100.00));
        when(accountRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.of(account));

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> accountService.deleteAccount(1L)
        );

        assertTrue(exception.getMessage().contains("non-zero balance"));
        verify(accountRepo, never()).softDeleteById(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void deleteAccount_NotFound_ThrowsException() {
        when(accountRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.empty());

        AccountNotFoundException exception = assertThrows(
            AccountNotFoundException.class,
            () -> accountService.deleteAccount(1L)
        );

        assertNotNull(exception.getMessage());
        verify(accountRepo, never()).softDeleteById(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void getAccountEntity_Success() {
        when(accountRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.of(account));

        Account result = accountService.getAccountEntity(1L);

        assertNotNull(result);
        assertEquals(account.getAccountId(), result.getAccountId());
        verify(accountRepo).findByIdAndNotDeleted(1L);
    }

    @Test
    void getAccountEntityByAccountNumber_Success() {
        when(accountRepo.findByAccountNumber("ACC1234567890")).thenReturn(Optional.of(account));

        Account result = accountService.getAccountEntityByAccountNumber("ACC1234567890");

        assertNotNull(result);
        assertEquals(account.getAccountNumber(), result.getAccountNumber());
        verify(accountRepo).findByAccountNumber("ACC1234567890");
    }

    @Test
    void updateAccount_Success() {
        when(accountRepo.save(any(Account.class))).thenReturn(account);

        Account result = accountService.updateAccount(account);

        assertNotNull(result);
        verify(accountRepo).save(account);
    }
}
