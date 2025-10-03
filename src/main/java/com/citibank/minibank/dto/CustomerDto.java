package com.citibank.minibank.dto;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Customer data transfer object")
public class CustomerDto {

    @Schema(description = "Unique identifier for the customer", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long customerId;

    @NotBlank(message = "First name is required")
    @Schema(description = "Customer's first name", example = "John", required = true)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Schema(description = "Customer's last name", example = "Doe", required = true)
    private String lastName;

    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    @Schema(description = "Customer's email address", example = "john.doe@example.com", required = true)
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Phone number should be valid")
    @Schema(description = "Customer's phone number", example = "+1234567890", required = true)
    private String phoneNumber;

    @NotBlank(message = "Address is required")
    @Schema(description = "Customer's address", example = "123 Main St, City, State, 12345", required = true)
    private String address;

    @Schema(description = "Timestamp when customer was created", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;
    
    @Schema(description = "Timestamp when customer was last updated", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;
    
    @Schema(description = "List of accounts associated with the customer", accessMode = Schema.AccessMode.READ_ONLY)
    private List<AccountDto> accounts;
}
