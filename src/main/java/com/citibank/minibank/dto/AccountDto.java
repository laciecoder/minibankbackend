package com.citibank.minibank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.citibank.minibank.entity.Account.AccountType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Account data transfer object")
public class AccountDto {

    @Schema(description = "Unique identifier for the account", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long accountId;
    
    @Schema(description = "Unique account number", example = "ACC123456789", accessMode = Schema.AccessMode.READ_ONLY)
    private String accountNumber;

    @NotNull(message = "Account type is required")
    @Schema(description = "Type of account", example = "SAVINGS", required = true)
    private AccountType accountType;

    @DecimalMin(value = "0.0", inclusive = true, message = "Balance cannot be negative")
    @Schema(description = "Current account balance", example = "1500.00", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal balance;

    @Schema(description = "Timestamp when account was created", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;
    
    @Schema(description = "Timestamp when account was last updated", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;
    
    @Schema(description = "ID of the customer who owns this account", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long customerId;
    
    @Schema(description = "Name of the customer who owns this account", example = "John Doe", accessMode = Schema.AccessMode.READ_ONLY)
    private String customerName;

    @Schema(description = "Request object for creating a new account")
    public static class CreateAccountRequest {
        @NotNull(message = "Customer ID is required")
        @Schema(description = "ID of the customer who will own this account", example = "1", required = true)
        private Long customerId;

        @NotNull(message = "Account type is required")
        @Schema(description = "Type of account to create", example = "SAVINGS", required = true)
        private AccountType accountType;

        @DecimalMin(value = "0.0", inclusive = true, message = "Initial deposit cannot be negative")
        @Schema(description = "Initial deposit amount", example = "100.00", defaultValue = "0.00")
        private BigDecimal initialDeposit = BigDecimal.ZERO;

        public Long getCustomerId() { return customerId; }
        public void setCustomerId(Long customerId) { this.customerId = customerId; }
        public AccountType getAccountType() { return accountType; }
        public void setAccountType(AccountType accountType) { this.accountType = accountType; }
        public BigDecimal getInitialDeposit() { return initialDeposit; }
        public void setInitialDeposit(BigDecimal initialDeposit) { this.initialDeposit = initialDeposit; }
    }
}
