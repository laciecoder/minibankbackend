package com.citibank.minibank.dto;

import com.citibank.minibank.entity.Account;
import com.citibank.minibank.entity.Account.AccountType;
import com.citibank.minibank.entity.Customer;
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
class AccountMapperTest {

    @InjectMocks
    private AccountMapper accountMapper;

    private Account account;
    private AccountDto accountDto;
    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setCustomerId(1L);
        customer.setFirstName("John");
        customer.setLastName("Doe");

        account = new Account();
        account.setAccountId(1L);
        account.setAccountNumber("ACC123456789");
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(BigDecimal.valueOf(1000));
        account.setCreatedAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());
        account.setCustomerId(1L); // Use customer ID instead of Customer object

        accountDto = new AccountDto();
        accountDto.setAccountId(1L);
        accountDto.setAccountNumber("ACC123456789");
        accountDto.setAccountType(AccountType.SAVINGS);
        accountDto.setBalance(BigDecimal.valueOf(1000));
        accountDto.setCustomerId(1L);
        accountDto.setCustomerName("John Doe");
    }

    @Test
    void toDto_Success() {
        AccountDto result = accountMapper.toDto(account);

        assertNotNull(result);
        assertEquals(account.getAccountId(), result.getAccountId());
        assertEquals(account.getAccountNumber(), result.getAccountNumber());
        assertEquals(account.getAccountType(), result.getAccountType());
        assertEquals(account.getBalance(), result.getBalance());
        assertEquals(account.getCustomerId(), result.getCustomerId());
        assertEquals(account.getCreatedAt(), result.getCreatedAt());
        assertEquals(account.getUpdatedAt(), result.getUpdatedAt());
    }

    @Test
    void toDto_NullAccount_ReturnsNull() {
        AccountDto result = accountMapper.toDto(null);
        assertNull(result);
    }

    @Test
    void toDto_AccountWithoutCustomer_Success() {
        account.setCustomerId(null);

        AccountDto result = accountMapper.toDto(account);

        assertNotNull(result);
        assertEquals(account.getAccountId(), result.getAccountId());
        assertNull(result.getCustomerId());
    }

    @Test
    void toEntity_Success() {
        Account result = accountMapper.toEntity(accountDto);

        assertNotNull(result);
        assertEquals(accountDto.getAccountId(), result.getAccountId());
        assertEquals(accountDto.getAccountNumber(), result.getAccountNumber());
        assertEquals(accountDto.getAccountType(), result.getAccountType());
        assertEquals(accountDto.getBalance(), result.getBalance());
        assertEquals(accountDto.getCustomerId(), result.getCustomerId());
    }

    @Test
    void toEntity_NullDto_ReturnsNull() {
        Account result = accountMapper.toEntity(null);
        assertNull(result);
    }

    @Test
    void toDtoList_Success() {
        Account account2 = new Account();
        account2.setAccountId(2L);
        account2.setAccountNumber("ACC987654321");
        account2.setAccountType(AccountType.CURRENT);
        account2.setBalance(BigDecimal.valueOf(500));
        account2.setCustomerId(1L);

        List<Account> accounts = Arrays.asList(account, account2);

        List<AccountDto> result = accountMapper.toDtoList(accounts);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(account.getAccountId(), result.get(0).getAccountId());
        assertEquals(account2.getAccountId(), result.get(1).getAccountId());
    }

    @Test
    void toDtoList_EmptyList_ReturnsEmptyList() {
        List<AccountDto> result = accountMapper.toDtoList(Arrays.asList());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
