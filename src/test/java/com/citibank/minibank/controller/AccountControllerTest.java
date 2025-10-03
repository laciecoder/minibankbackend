package com.citibank.minibank.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.citibank.minibank.dto.AccountDto;
import com.citibank.minibank.entity.Account.AccountType;
import com.citibank.minibank.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    @MockitoBean
    private AccountService accountService;

    private AccountDto accountDto;
    private AccountDto.CreateAccountRequest createRequest;

    @Autowired
    AccountControllerTest(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    @BeforeEach
    void setUp() {
        accountDto = new AccountDto();
        accountDto.setAccountId(1L);
        accountDto.setAccountNumber("ACC123456789");
        accountDto.setAccountType(AccountType.SAVINGS);
        accountDto.setBalance(BigDecimal.valueOf(1000));
        accountDto.setCustomerId(1L);
        accountDto.setCustomerName("John Doe");
        accountDto.setCreatedAt(LocalDateTime.now());
        accountDto.setUpdatedAt(LocalDateTime.now());

        createRequest = new AccountDto.CreateAccountRequest();
        createRequest.setCustomerId(1L);
        createRequest.setAccountType(AccountType.SAVINGS);
        createRequest.setInitialDeposit(BigDecimal.valueOf(500));
    }

    @Test
    void createAccount_Success() throws Exception {
        when(accountService.createAccount(any(AccountDto.CreateAccountRequest.class))).thenReturn(accountDto);

        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountId").value(1L))
                .andExpect(jsonPath("$.accountType").value("SAVINGS"))
                .andExpect(jsonPath("$.balance").value(1000));

        verify(accountService).createAccount(any(AccountDto.CreateAccountRequest.class));
    }

    @Test
    void createAccount_InvalidInput_BadRequest() throws Exception {
        AccountDto.CreateAccountRequest invalidRequest = new AccountDto.CreateAccountRequest();
        // Missing required fields

        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(accountService, never()).createAccount(any(AccountDto.CreateAccountRequest.class));
    }

    @Test
    void getAccountById_Success() throws Exception {
        when(accountService.getAccountById(1L)).thenReturn(accountDto);

        mockMvc.perform(get("/api/accounts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(1L))
                .andExpect(jsonPath("$.accountNumber").value("ACC123456789"));

        verify(accountService).getAccountById(1L);
    }

    @Test
    void getAccountByAccountNumber_Success() throws Exception {
        when(accountService.getAccountByAccountNumber("ACC123456789")).thenReturn(accountDto);

        mockMvc.perform(get("/api/accounts/number/ACC123456789"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("ACC123456789"));

        verify(accountService).getAccountByAccountNumber("ACC123456789");
    }

    @Test
    void getAllAccounts_Success() throws Exception {
        List<AccountDto> accounts = Arrays.asList(accountDto);
        when(accountService.getAllAccounts()).thenReturn(accounts);

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].accountId").value(1L));

        verify(accountService).getAllAccounts();
    }

    @Test
    void getAccountsByCustomerId_Success() throws Exception {
        List<AccountDto> accounts = Arrays.asList(accountDto);
        when(accountService.getAccountsByCustomerId(1L)).thenReturn(accounts);

        mockMvc.perform(get("/api/accounts/customer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].customerId").value(1L));

        verify(accountService).getAccountsByCustomerId(1L);
    }

    @Test
    void getAccountsByCustomerAndType_Success() throws Exception {
        List<AccountDto> accounts = Arrays.asList(accountDto);
        when(accountService.getAccountsByCustomerAndType(1L, AccountType.SAVINGS)).thenReturn(accounts);

        mockMvc.perform(get("/api/accounts/customer/1/type/SAVINGS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].accountType").value("SAVINGS"));

        verify(accountService).getAccountsByCustomerAndType(1L, AccountType.SAVINGS);
    }

    @Test
    void deleteAccount_Success() throws Exception {
        doNothing().when(accountService).deleteAccount(1L);

        mockMvc.perform(delete("/api/accounts/1"))
                .andExpect(status().isNoContent());

        verify(accountService).deleteAccount(1L);
    }

    @Test
    void createAccount_CustomerNotFound_NotFound() throws Exception {
        when(accountService.createAccount(any(AccountDto.CreateAccountRequest.class)))
                .thenThrow(new RuntimeException("Customer not found"));

        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isInternalServerError());

        verify(accountService).createAccount(any(AccountDto.CreateAccountRequest.class));
    }

    @Test
    void getAccountById_NotFound() throws Exception {
        when(accountService.getAccountById(999L))
                .thenThrow(new RuntimeException("Account not found"));

        mockMvc.perform(get("/api/accounts/999"))
                .andExpect(status().isInternalServerError());

        verify(accountService).getAccountById(999L);
    }
}
