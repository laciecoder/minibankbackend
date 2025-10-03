package com.citibank.minibank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.citibank.minibank.entity.Transaction.TransactionType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Transaction data transfer object")
public class TransactionDto {

    @Schema(description = "Unique identifier for the transaction", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long transactionId;
    
    @Schema(description = "Type of transaction", example = "DEPOSIT", accessMode = Schema.AccessMode.READ_ONLY)
    private TransactionType transactionType;
    
    @Schema(description = "Transaction amount", example = "100.00", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal amount;
    
    @Schema(description = "Transaction description", example = "Deposit to savings account", accessMode = Schema.AccessMode.READ_ONLY)
    private String description;
    
    @Schema(description = "Timestamp when transaction was created", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime transactionDate;
    
    @Schema(description = "ID of the account involved in transaction", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long accountId;
    
    @Schema(description = "Account number involved in transaction", example = "ACC123456789", accessMode = Schema.AccessMode.READ_ONLY)
    private String accountNumber;
    
    @Schema(description = "ID of the destination account (for transfers)", example = "2", accessMode = Schema.AccessMode.READ_ONLY)
    private Long toAccountId;
    
    @Schema(description = "Destination account number (for transfers)", example = "ACC987654321", accessMode = Schema.AccessMode.READ_ONLY)
    private String toAccountNumber;
    
    @Schema(description = "Unique reference number for the transaction", example = "REF123456789", accessMode = Schema.AccessMode.READ_ONLY)
    private String referenceNumber;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request object for depositing money into an account")
    public static class DepositRequest {
        @NotNull(message = "Account ID is required")
        @Schema(description = "ID of the account to deposit into", example = "1", required = true)
        private Long accountId;

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        @Schema(description = "Amount to deposit", example = "100.00", required = true)
        private BigDecimal amount;

        @Schema(description = "Optional description for the deposit", example = "Salary deposit")
        private String description;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request object for withdrawing money from an account")
    public static class WithdrawalRequest {
        @NotNull(message = "Account ID is required")
        @Schema(description = "ID of the account to withdraw from", example = "1", required = true)
        private Long accountId;

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        @Schema(description = "Amount to withdraw", example = "50.00", required = true)
        private BigDecimal amount;

        @Schema(description = "Optional description for the withdrawal", example = "ATM withdrawal")
        private String description;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request object for transferring money between accounts")
    public static class TransferRequest {
        @NotNull(message = "From account ID is required")
        @Schema(description = "ID of the source account", example = "1", required = true)
        private Long fromAccountId;

        @NotNull(message = "To account ID is required")
        @Schema(description = "ID of the destination account", example = "2", required = true)
        private Long toAccountId;

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        @Schema(description = "Amount to transfer", example = "200.00", required = true)
        private BigDecimal amount;

        @Schema(description = "Optional description for the transfer", example = "Payment to friend")
        private String description;
    }
}
