package com.citibank.minibank.service;

import com.citibank.minibank.dto.CustomerDto;
import com.citibank.minibank.dto.CustomerMapper;
import com.citibank.minibank.entity.Customer;
import com.citibank.minibank.exception.CustomerNotFoundException;
import com.citibank.minibank.repo.CustomerRepo;
import com.citibank.minibank.repo.AccountRepo;
import com.citibank.minibank.repo.TransactionRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepo customerRepo;

    @Mock
    private AccountRepo accountRepo;

    @Mock
    private TransactionRepo transactionRepo;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;
    private CustomerDto customerDto;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setCustomerId(1L);
        customer.setFirstName("John");
        customer.setLastName("Doe");
        customer.setEmail("john.doe@example.com");
        customer.setPhoneNumber("1234567890");
        customer.setAddress("123 Main St");
        customer.setCreatedAt(LocalDateTime.now());
        customer.setUpdatedAt(LocalDateTime.now());
        customer.setIsDeleted(false);

        customerDto = new CustomerDto();
        customerDto.setCustomerId(1L);
        customerDto.setFirstName("John");
        customerDto.setLastName("Doe");
        customerDto.setEmail("john.doe@example.com");
        customerDto.setPhoneNumber("1234567890");
        customerDto.setAddress("123 Main St");
    }

    @Test
    void createCustomer_Success() {
        when(customerRepo.existsByEmail(anyString())).thenReturn(false);
        when(customerRepo.existsByPhoneNumber(anyString())).thenReturn(false);
        when(customerMapper.toEntity(any(CustomerDto.class))).thenReturn(customer);
        when(customerRepo.save(any(Customer.class))).thenReturn(customer);
        when(customerMapper.toDto(any(Customer.class))).thenReturn(customerDto);

        CustomerDto result = customerService.createCustomer(customerDto);

        assertNotNull(result);
        assertEquals(customerDto.getEmail(), result.getEmail());
        verify(customerRepo).save(any(Customer.class));
    }

    @Test
    void createCustomer_EmailExists_ThrowsException() {
        when(customerRepo.existsByEmail(anyString())).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> customerService.createCustomer(customerDto)
        );

        assertTrue(exception.getMessage().contains("already exists"));
        verify(customerRepo, never()).save(any(Customer.class));
    }

    @Test
    void createCustomer_PhoneExists_ThrowsException() {
        when(customerRepo.existsByEmail(anyString())).thenReturn(false);
        when(customerRepo.existsByPhoneNumber(anyString())).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> customerService.createCustomer(customerDto)
        );

        assertTrue(exception.getMessage().contains("already exists"));
        verify(customerRepo, never()).save(any(Customer.class));
    }

    @Test
    void getCustomerById_Success() {
        when(customerRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.of(customer));
        when(customerMapper.toDto(any(Customer.class))).thenReturn(customerDto);

        CustomerDto result = customerService.getCustomerById(1L);

        assertNotNull(result);
        assertEquals(customerDto.getCustomerId(), result.getCustomerId());
        verify(customerRepo).findByIdAndNotDeleted(1L);
    }

    @Test
    void getCustomerById_NotFound_ThrowsException() {
        when(customerRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.empty());

        CustomerNotFoundException exception = assertThrows(
            CustomerNotFoundException.class,
            () -> customerService.getCustomerById(1L)
        );

        assertNotNull(exception.getMessage());
    }

    @Test
    void getCustomerById_SoftDeleted_ThrowsException() {
        // Test that soft deleted customers are not found
        when(customerRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.empty());

        CustomerNotFoundException exception = assertThrows(
            CustomerNotFoundException.class,
            () -> customerService.getCustomerById(1L)
        );

        assertNotNull(exception.getMessage());
        verify(customerRepo).findByIdAndNotDeleted(1L);
    }

    @Test
    void getAllCustomers_Success() {
        List<Customer> customers = Arrays.asList(customer);
        List<CustomerDto> customerDtos = Arrays.asList(customerDto);

        when(customerRepo.findAllNotDeleted()).thenReturn(customers);
        when(customerMapper.toDtoList(customers)).thenReturn(customerDtos);

        List<CustomerDto> result = customerService.getAllCustomers();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(customerRepo).findAllNotDeleted();
    }

    @Test
    void getAllCustomers_ExcludesSoftDeleted() {
        // Test that soft deleted customers are excluded
        when(customerRepo.findAllNotDeleted()).thenReturn(Collections.emptyList());
        when(customerMapper.toDtoList(any())).thenReturn(Collections.emptyList());

        List<CustomerDto> result = customerService.getAllCustomers();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(customerRepo).findAllNotDeleted();
    }

    @Test
    void updateCustomer_Success() {
        Customer existingCustomer = new Customer();
        existingCustomer.setCustomerId(1L);
        existingCustomer.setEmail("old@example.com");
        existingCustomer.setPhoneNumber("0987654321");
        existingCustomer.setIsDeleted(false);

        when(customerRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.of(existingCustomer));
        when(customerRepo.existsByEmail(anyString())).thenReturn(false);
        when(customerRepo.existsByPhoneNumber(anyString())).thenReturn(false);
        when(customerRepo.save(any(Customer.class))).thenReturn(existingCustomer);
        when(customerMapper.toDto(any(Customer.class))).thenReturn(customerDto);

        CustomerDto result = customerService.updateCustomer(1L, customerDto);

        assertNotNull(result);
        verify(customerRepo).findByIdAndNotDeleted(1L);
        verify(customerRepo).save(any(Customer.class));
    }

    @Test
    void updateCustomer_NotFound_ThrowsException() {
        when(customerRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.empty());

        CustomerNotFoundException exception = assertThrows(
            CustomerNotFoundException.class,
            () -> customerService.updateCustomer(1L, customerDto)
        );

        assertNotNull(exception.getMessage());
        verify(customerRepo, never()).save(any(Customer.class));
    }

    @Test
    void deleteCustomer_Success_CascadesSoftDelete() {
        when(customerRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.of(customer));
        when(accountRepo.findByCustomerId(1L)).thenReturn(Collections.emptyList());

        customerService.deleteCustomer(1L);

        verify(customerRepo).findByIdAndNotDeleted(1L);
        verify(accountRepo).findByCustomerId(1L);
        verify(accountRepo).softDeleteByCustomerId(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class));
        verify(customerRepo).softDeleteById(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void deleteCustomer_NotFound_ThrowsException() {
        when(customerRepo.findByIdAndNotDeleted(1L)).thenReturn(Optional.empty());

        CustomerNotFoundException exception = assertThrows(
            CustomerNotFoundException.class,
            () -> customerService.deleteCustomer(1L)
        );

        assertNotNull(exception.getMessage());
        verify(customerRepo, never()).softDeleteById(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void getCustomerByEmail_Success() {
        when(customerRepo.findByEmail("john.doe@example.com")).thenReturn(Optional.of(customer));
        when(customerMapper.toDto(any(Customer.class))).thenReturn(customerDto);

        CustomerDto result = customerService.getCustomerByEmail("john.doe@example.com");

        assertNotNull(result);
        assertEquals(customerDto.getEmail(), result.getEmail());
        verify(customerRepo).findByEmail("john.doe@example.com");
    }

    @Test
    void getCustomerByEmail_NotFound_ThrowsException() {
        when(customerRepo.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        CustomerNotFoundException exception = assertThrows(
            CustomerNotFoundException.class,
            () -> customerService.getCustomerByEmail("nonexistent@example.com")
        );

        assertTrue(exception.getMessage().contains("Customer not found with email"));
    }
}
