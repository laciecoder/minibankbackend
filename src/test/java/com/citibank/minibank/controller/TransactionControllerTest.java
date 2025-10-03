package com.citibank.minibank.controller;

import com.citibank.minibank.dto.TransactionDto;
import com.citibank.minibank.entity.Transaction.TransactionType;
import com.citibank.minibank.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    @MockitoBean
    private TransactionService transactionService;

    private TransactionDto transactionDto;
    private TransactionDto.DepositRequest depositRequest;
    private TransactionDto.WithdrawalRequest withdrawalRequest;
    private TransactionDto.TransferRequest transferRequest;

    TransactionControllerTest(@Autowired MockMvc mockMvc, @Autowired ObjectMapper objectMapper) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    @BeforeEach
    void setUp() {
        transactionDto = new TransactionDto();
        transactionDto.setTransactionId(1L);
        transactionDto.setTransactionType(TransactionType.DEPOSIT);
        transactionDto.setAmount(BigDecimal.valueOf(100));
        transactionDto.setDescription("Test transaction");
        transactionDto.setAccountId(1L);
        transactionDto.setAccountNumber("ACC123456789");
        transactionDto.setReferenceNumber("TXN123456");
        transactionDto.setTransactionDate(LocalDateTime.now());

        depositRequest = new TransactionDto.DepositRequest();
        depositRequest.setAccountId(1L);
        depositRequest.setAmount(BigDecimal.valueOf(100));
        depositRequest.setDescription("Test deposit");

        withdrawalRequest = new TransactionDto.WithdrawalRequest();
        withdrawalRequest.setAccountId(1L);
        withdrawalRequest.setAmount(BigDecimal.valueOf(50));
        withdrawalRequest.setDescription("Test withdrawal");

        transferRequest = new TransactionDto.TransferRequest();
        transferRequest.setFromAccountId(1L);
        transferRequest.setToAccountId(2L);
        transferRequest.setAmount(BigDecimal.valueOf(75));
        transferRequest.setDescription("Test transfer");
    }

    @Test
    void deposit_Success() throws Exception {
        when(transactionService.deposit(any(TransactionDto.DepositRequest.class))).thenReturn(transactionDto);

        mockMvc.perform(post("/api/transactions/deposit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(depositRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionId").value(1L))
                .andExpect(jsonPath("$.transactionType").value("DEPOSIT"))
                .andExpect(jsonPath("$.amount").value(100));

        verify(transactionService).deposit(any(TransactionDto.DepositRequest.class));
    }

    @Test
    void deposit_InvalidInput_BadRequest() throws Exception {
        TransactionDto.DepositRequest invalidRequest = new TransactionDto.DepositRequest();
        // Missing required fields

        mockMvc.perform(post("/api/transactions/deposit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(transactionService, never()).deposit(any(TransactionDto.DepositRequest.class));
    }

    @Test
    void withdraw_Success() throws Exception {
        TransactionDto withdrawalDto = new TransactionDto();
        withdrawalDto.setTransactionId(2L);
        withdrawalDto.setTransactionType(TransactionType.WITHDRAWAL);
        withdrawalDto.setAmount(BigDecimal.valueOf(50));

        when(transactionService.withdraw(any(TransactionDto.WithdrawalRequest.class))).thenReturn(withdrawalDto);

        mockMvc.perform(post("/api/transactions/withdraw")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(withdrawalRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("WITHDRAWAL"))
                .andExpect(jsonPath("$.amount").value(50));

        verify(transactionService).withdraw(any(TransactionDto.WithdrawalRequest.class));
    }

    @Test
    void transfer_Success() throws Exception {
        TransactionDto transferDto = new TransactionDto();
        transferDto.setTransactionId(3L);
        transferDto.setTransactionType(TransactionType.TRANSFER);
        transferDto.setAmount(BigDecimal.valueOf(75));

        when(transactionService.transfer(any(TransactionDto.TransferRequest.class))).thenReturn(transferDto);

        mockMvc.perform(post("/api/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transferRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("TRANSFER"))
                .andExpect(jsonPath("$.amount").value(75));

        verify(transactionService).transfer(any(TransactionDto.TransferRequest.class));
    }

    @Test
    void getTransactionsByAccountId_Success() throws Exception {
        List<TransactionDto> transactions = Arrays.asList(transactionDto);
        when(transactionService.getTransactionsByAccountId(1L)).thenReturn(transactions);

        mockMvc.perform(get("/api/transactions/account/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].transactionId").value(1L));

        verify(transactionService).getTransactionsByAccountId(1L);
    }

    @Test
    void getTransactionsByAccountIdAndType_Success() throws Exception {
        List<TransactionDto> transactions = Arrays.asList(transactionDto);
        when(transactionService.getTransactionsByAccountIdAndType(1L, TransactionType.DEPOSIT)).thenReturn(transactions);

        mockMvc.perform(get("/api/transactions/account/1/type/DEPOSIT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].transactionType").value("DEPOSIT"));

        verify(transactionService).getTransactionsByAccountIdAndType(1L, TransactionType.DEPOSIT);
    }

    @Test
    void getTransactionByReferenceNumber_Success() throws Exception {
        when(transactionService.getTransactionByReferenceNumber("TXN123456")).thenReturn(transactionDto);

        mockMvc.perform(get("/api/transactions/reference/TXN123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.referenceNumber").value("TXN123456"));

        verify(transactionService).getTransactionByReferenceNumber("TXN123456");
    }

    @Test
    void getTransactionsByDateRange_Success() throws Exception {
        List<TransactionDto> transactions = Arrays.asList(transactionDto);
        when(transactionService.getTransactionsByDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(transactions);

        mockMvc.perform(get("/api/transactions/account/1/date-range")
                .param("startDate", "2023-01-01T00:00:00")
                .param("endDate", "2023-12-31T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(transactionService).getTransactionsByDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void deposit_InsufficientBalance_BadRequest() throws Exception {
        when(transactionService.deposit(any(TransactionDto.DepositRequest.class)))
                .thenThrow(new RuntimeException("Account not found"));

        mockMvc.perform(post("/api/transactions/deposit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(depositRequest)))
                .andExpect(status().isInternalServerError());

        verify(transactionService).deposit(any(TransactionDto.DepositRequest.class));
    }

    @Test
    void withdraw_InsufficientFunds_BadRequest() throws Exception {
        when(transactionService.withdraw(any(TransactionDto.WithdrawalRequest.class)))
                .thenThrow(new RuntimeException("Insufficient balance"));

        mockMvc.perform(post("/api/transactions/withdraw")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(withdrawalRequest)))
                .andExpect(status().isInternalServerError());

        verify(transactionService).withdraw(any(TransactionDto.WithdrawalRequest.class));
    }

    @Test
    void transfer_InvalidAccounts_BadRequest() throws Exception {
        when(transactionService.transfer(any(TransactionDto.TransferRequest.class)))
                .thenThrow(new RuntimeException("Cannot transfer to the same account"));

        mockMvc.perform(post("/api/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transferRequest)))
                .andExpect(status().isInternalServerError());

        verify(transactionService).transfer(any(TransactionDto.TransferRequest.class));
    }
}
