package com.citibank.minibank.dto;

import com.citibank.minibank.entity.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CustomerMapperTest {

    @InjectMocks
    private CustomerMapper customerMapper;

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
    void toDto_Success() {
        CustomerDto result = customerMapper.toDto(customer);

        assertNotNull(result);
        assertEquals(customer.getCustomerId(), result.getCustomerId());
        assertEquals(customer.getFirstName(), result.getFirstName());
        assertEquals(customer.getLastName(), result.getLastName());
        assertEquals(customer.getEmail(), result.getEmail());
        assertEquals(customer.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(customer.getAddress(), result.getAddress());
        assertEquals(customer.getCreatedAt(), result.getCreatedAt());
        assertEquals(customer.getUpdatedAt(), result.getUpdatedAt());
    }

    @Test
    void toDto_NullCustomer_ReturnsNull() {
        CustomerDto result = customerMapper.toDto(null);
        assertNull(result);
    }

    @Test
    void toEntity_Success() {
        Customer result = customerMapper.toEntity(customerDto);

        assertNotNull(result);
        assertEquals(customerDto.getCustomerId(), result.getCustomerId());
        assertEquals(customerDto.getFirstName(), result.getFirstName());
        assertEquals(customerDto.getLastName(), result.getLastName());
        assertEquals(customerDto.getEmail(), result.getEmail());
        assertEquals(customerDto.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(customerDto.getAddress(), result.getAddress());
    }

    @Test
    void toEntity_NullDto_ReturnsNull() {
        Customer result = customerMapper.toEntity(null);
        assertNull(result);
    }

    @Test
    void toDtoList_Success() {
        Customer customer2 = new Customer();
        customer2.setCustomerId(2L);
        customer2.setFirstName("Jane");
        customer2.setLastName("Smith");
        customer2.setEmail("jane.smith@example.com");
        customer2.setPhoneNumber("0987654321");
        customer2.setAddress("456 Oak Ave");
        customer2.setIsDeleted(false);

        List<Customer> customers = Arrays.asList(customer, customer2);

        List<CustomerDto> result = customerMapper.toDtoList(customers);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(customer.getCustomerId(), result.get(0).getCustomerId());
        assertEquals(customer2.getCustomerId(), result.get(1).getCustomerId());
    }

    @Test
    void toDtoList_EmptyList_ReturnsEmptyList() {
        List<CustomerDto> result = customerMapper.toDtoList(Arrays.asList());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
