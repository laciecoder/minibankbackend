package com.citibank.minibank.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.citibank.minibank.dto.TransactionDto;
import com.citibank.minibank.entity.Transaction.TransactionType;
import com.citibank.minibank.service.TransactionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/transactions")
@Tag(name = "Transaction Management", description = "APIs for managing bank transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    @Operation(summary = "Deposit money", description = "Deposits money into an account")
    @ApiResponse(responseCode = "201", description = "Deposit successful")
    @ApiResponse(responseCode = "400", description = "Invalid input data")
    @ApiResponse(responseCode = "404", description = "Account not found")
    public ResponseEntity<TransactionDto> deposit(@Valid @RequestBody TransactionDto.DepositRequest request) {
        TransactionDto transaction = transactionService.deposit(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    @PostMapping("/withdraw")
    @Operation(summary = "Withdraw money", description = "Withdraws money from an account")
    @ApiResponse(responseCode = "201", description = "Withdrawal successful")
    @ApiResponse(responseCode = "400", description = "Invalid input data or insufficient balance")
    @ApiResponse(responseCode = "404", description = "Account not found")
    public ResponseEntity<TransactionDto> withdraw(@Valid @RequestBody TransactionDto.WithdrawalRequest request) {
        TransactionDto transaction = transactionService.withdraw(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    @PostMapping("/transfer")
    @Operation(summary = "Transfer money", description = "Transfers money between accounts")
    @ApiResponse(responseCode = "201", description = "Transfer successful")
    @ApiResponse(responseCode = "400", description = "Invalid input data or insufficient balance")
    @ApiResponse(responseCode = "404", description = "Account not found")
    public ResponseEntity<TransactionDto> transfer(@Valid @RequestBody TransactionDto.TransferRequest request) {
        TransactionDto transaction = transactionService.transfer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    @GetMapping("/account/{accountId}")
    @Operation(summary = "Get transactions by account", description = "Retrieves all transactions for a specific account")
    @ApiResponse(responseCode = "200", description = "Transactions retrieved successfully")
    public ResponseEntity<List<TransactionDto>> getTransactionsByAccountId(
            @Parameter(description = "Account ID") @PathVariable Long accountId) {
        List<TransactionDto> transactions = transactionService.getTransactionsByAccountId(accountId);
        return ResponseEntity.status(HttpStatus.OK).body(transactions);
    }

    @GetMapping("/account/{accountId}/type/{transactionType}")
    @Operation(summary = "Get transactions by account and type", description = "Retrieves transactions for an account filtered by transaction type")
    @ApiResponse(responseCode = "200", description = "Transactions retrieved successfully")
    public ResponseEntity<List<TransactionDto>> getTransactionsByAccountIdAndType(
            @Parameter(description = "Account ID") @PathVariable Long accountId,
            @Parameter(description = "Transaction type") @PathVariable TransactionType transactionType) {
        List<TransactionDto> transactions = transactionService.getTransactionsByAccountIdAndType(accountId, transactionType);
        return ResponseEntity.status(HttpStatus.OK).body(transactions);
    }

    @GetMapping("/account/{accountId}/date-range")
    @Operation(summary = "Get transactions by date range", description = "Retrieves transactions for an account within a date range")
    @ApiResponse(responseCode = "200", description = "Transactions retrieved successfully")
    public ResponseEntity<List<TransactionDto>> getTransactionsByDateRange(
            @Parameter(description = "Account ID") @PathVariable Long accountId,
            @Parameter(description = "Start date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<TransactionDto> transactions = transactionService.getTransactionsByDateRange(accountId, startDate, endDate);
        return ResponseEntity.status(HttpStatus.OK).body(transactions);
    }

    @GetMapping("/reference/{referenceNumber}")
    @Operation(summary = "Get transaction by reference number", description = "Retrieves a transaction by its reference number")
    @ApiResponse(responseCode = "200", description = "Transaction found")
    @ApiResponse(responseCode = "404", description = "Transaction not found")
    public ResponseEntity<TransactionDto> getTransactionByReferenceNumber(
            @Parameter(description = "Reference number") @PathVariable String referenceNumber) {
        TransactionDto transaction = transactionService.getTransactionByReferenceNumber(referenceNumber);
        return ResponseEntity.status(HttpStatus.OK).body(transaction);
    }

    @DeleteMapping("/{transactionId}")
    @Operation(summary = "Delete transaction", description = "Soft deletes a transaction by its ID")
    @ApiResponse(responseCode = "204", description = "Transaction deleted successfully")
    @ApiResponse(responseCode = "404", description = "Transaction not found")
    public ResponseEntity<Void> deleteTransaction(
            @Parameter(description = "Transaction ID") @PathVariable Long transactionId) {
        transactionService.deleteTransaction(transactionId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(null);
    }
}
