package com.citibank.minibank.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.citibank.minibank.dto.CustomerDto;
import com.citibank.minibank.dto.CustomerMapper;
import com.citibank.minibank.entity.Customer;
import com.citibank.minibank.exception.CustomerNotFoundException;
import com.citibank.minibank.repo.AccountRepo;
import com.citibank.minibank.repo.CustomerRepo;
import com.citibank.minibank.repo.TransactionRepo;

/**
 * Service layer for Customer management with soft delete functionality.
 * Uses manual relationship management instead of JPA cascade operations.
 */
@Service
@Transactional
public class CustomerService {

    private final CustomerRepo customerRepo;
    private final AccountRepo accountRepo;
    private final TransactionRepo transactionRepo;
    private final CustomerMapper customerMapper;

    public CustomerService(CustomerRepo customerRepo, AccountRepo accountRepo,
                          TransactionRepo transactionRepo, CustomerMapper customerMapper) {
        this.customerRepo = customerRepo;
        this.accountRepo = accountRepo;
        this.transactionRepo = transactionRepo;
        this.customerMapper = customerMapper;
    }

    /**
     * Creates a new customer after validating email and phone uniqueness.
     * @param customerDto Customer data to create
     * @return Created customer DTO
     */
    @Transactional
    public CustomerDto createCustomer(CustomerDto customerDto) {
        if (customerRepo.existsByEmail(customerDto.getEmail())) {
            throw new IllegalArgumentException("Customer with email " + customerDto.getEmail() + " already exists");
        }

        if (customerRepo.existsByPhoneNumber(customerDto.getPhoneNumber())) {
            throw new IllegalArgumentException("Customer with phone number " + customerDto.getPhoneNumber() + " already exists");
        }

        Customer customer = customerMapper.toEntity(customerDto);
        Customer savedCustomer = customerRepo.save(customer);
        return customerMapper.toDto(savedCustomer);
    }

    /**
     * Retrieves customer by ID, excluding soft deleted records.
     * @param customerId Customer ID to find
     * @return Customer DTO
     */
    @Transactional(readOnly = true)
    public CustomerDto getCustomerById(Long customerId) {
        Customer customer = customerRepo.findByIdAndNotDeleted(customerId)
            .orElseThrow(() -> new CustomerNotFoundException(customerId));
        return customerMapper.toDto(customer);
    }

    /**
     * Retrieves all non-deleted customers.
     * @return List of customer DTOs
     */
    @Transactional(readOnly = true)
    public List<CustomerDto> getAllCustomers() {
        List<Customer> customers = customerRepo.findAllNotDeleted();
        return customerMapper.toDtoList(customers);
    }

    /**
     * Updates customer information with validation.
     * @param customerId Customer ID to update
     * @param customerDto New customer data
     * @return Updated customer DTO
     */
    @Transactional
    public CustomerDto updateCustomer(Long customerId, CustomerDto customerDto) {
        Customer existingCustomer = customerRepo.findByIdAndNotDeleted(customerId)
            .orElseThrow(() -> new CustomerNotFoundException(customerId));

        if (!existingCustomer.getEmail().equals(customerDto.getEmail()) &&
            customerRepo.existsByEmail(customerDto.getEmail())) {
            throw new IllegalArgumentException("Customer with email " + customerDto.getEmail() + " already exists");
        }

        if (!existingCustomer.getPhoneNumber().equals(customerDto.getPhoneNumber()) &&
            customerRepo.existsByPhoneNumber(customerDto.getPhoneNumber())) {
            throw new IllegalArgumentException("Customer with phone number " + customerDto.getPhoneNumber() + " already exists");
        }

        existingCustomer.setFirstName(customerDto.getFirstName());
        existingCustomer.setLastName(customerDto.getLastName());
        existingCustomer.setEmail(customerDto.getEmail());
        existingCustomer.setPhoneNumber(customerDto.getPhoneNumber());
        existingCustomer.setAddress(customerDto.getAddress());

        Customer updatedCustomer = customerRepo.save(existingCustomer);
        return customerMapper.toDto(updatedCustomer);
    }

    /**
     * Soft deletes a customer and all associated accounts and transactions.
     * Uses manual cascade deletion instead of JPA cascade operations.
     * @param customerId Customer ID to delete
     */
    @Transactional
    public void deleteCustomer(Long customerId) {
        Customer customer = customerRepo.findByIdAndNotDeleted(customerId)
            .orElseThrow(() -> new CustomerNotFoundException(customerId));

        LocalDateTime deletedAt = LocalDateTime.now();

        // First, soft delete all transactions for all customer's accounts
        accountRepo.findByCustomerId(customerId).forEach(account -> {
            transactionRepo.softDeleteAllByAccountId(account.getAccountId(), deletedAt);
        });

        // Then, soft delete all customer's accounts
        accountRepo.softDeleteByCustomerId(customerId, deletedAt, deletedAt);

        // Finally, soft delete the customer
        customerRepo.softDeleteById(customerId, deletedAt, deletedAt);
    }

    /**
     * Retrieves customer by email, excluding soft deleted records.
     * @param email Customer email to find
     * @return Customer DTO
     */
    @Transactional(readOnly = true)
    public CustomerDto getCustomerByEmail(String email) {
        Customer customer = customerRepo.findByEmail(email)
            .orElseThrow(() -> new CustomerNotFoundException("Customer not found with email: " + email));
        return customerMapper.toDto(customer);
    }
}
