package com.citibank.minibank.controller;

import com.citibank.minibank.dto.AccountDto;
import com.citibank.minibank.entity.Account.AccountType;
import com.citibank.minibank.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@Tag(name = "Account Management", description = "APIs for managing bank accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @Operation(summary = "Create a new account", description = "Creates a new bank account for a customer")
    @ApiResponse(responseCode = "201", description = "Account created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input data")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    public ResponseEntity<AccountDto> createAccount(@Valid @RequestBody AccountDto.CreateAccountRequest request) {
        AccountDto createdAccount = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAccount);
    }

    @GetMapping("/{accountId}")
    @Operation(summary = "Get account by ID", description = "Retrieves an account by its unique ID")
    @ApiResponse(responseCode = "200", description = "Account found")
    @ApiResponse(responseCode = "404", description = "Account not found")
    public ResponseEntity<AccountDto> getAccountById(
            @Parameter(description = "Account ID") @PathVariable Long accountId) {
        AccountDto account = accountService.getAccountById(accountId);
        return ResponseEntity.status(HttpStatus.OK).body(account);
    }

    @GetMapping("/number/{accountNumber}")
    @Operation(summary = "Get account by account number", description = "Retrieves an account by its account number")
    @ApiResponse(responseCode = "200", description = "Account found")
    @ApiResponse(responseCode = "404", description = "Account not found")
    public ResponseEntity<AccountDto> getAccountByAccountNumber(
            @Parameter(description = "Account number") @PathVariable String accountNumber) {
        AccountDto account = accountService.getAccountByAccountNumber(accountNumber);
        return ResponseEntity.status(HttpStatus.OK).body(account);
    }

    @GetMapping
    @Operation(summary = "Get all accounts", description = "Retrieves all accounts")
    @ApiResponse(responseCode = "200", description = "Accounts retrieved successfully")
    public ResponseEntity<List<AccountDto>> getAllAccounts() {
        List<AccountDto> accounts = accountService.getAllAccounts();
        return ResponseEntity.status(HttpStatus.OK).body(accounts);
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get accounts by customer ID", description = "Retrieves all accounts for a specific customer")
    @ApiResponse(responseCode = "200", description = "Accounts retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    public ResponseEntity<List<AccountDto>> getAccountsByCustomerId(
            @Parameter(description = "Customer ID") @PathVariable Long customerId) {
        List<AccountDto> accounts = accountService.getAccountsByCustomerId(customerId);
        return ResponseEntity.status(HttpStatus.OK).body(accounts);
    }

    @GetMapping("/customer/{customerId}/type/{accountType}")
    @Operation(summary = "Get accounts by customer and type", description = "Retrieves accounts for a customer filtered by account type")
    @ApiResponse(responseCode = "200", description = "Accounts retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    public ResponseEntity<List<AccountDto>> getAccountsByCustomerAndType(
            @Parameter(description = "Customer ID") @PathVariable Long customerId,
            @Parameter(description = "Account type") @PathVariable AccountType accountType) {
        List<AccountDto> accounts = accountService.getAccountsByCustomerAndType(customerId, accountType);
        return ResponseEntity.status(HttpStatus.OK).body(accounts);
    }

    @DeleteMapping("/{accountId}")
    @Operation(summary = "Delete account", description = "Deletes an account by its ID")
    @ApiResponse(responseCode = "204", description = "Account deleted successfully")
    @ApiResponse(responseCode = "404", description = "Account not found")
    @ApiResponse(responseCode = "400", description = "Cannot delete account with non-zero balance")
    public ResponseEntity<Void> deleteAccount(
            @Parameter(description = "Account ID") @PathVariable Long accountId) {
        accountService.deleteAccount(accountId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(null);
    }
}
