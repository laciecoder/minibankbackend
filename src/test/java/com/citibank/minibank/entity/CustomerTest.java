package com.citibank.minibank.entity;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomerTest {

    private Customer customer;
    private Customer customer2;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setCustomerId(1L);
        customer.setFirstName("John");
        customer.setLastName("Doe");
        customer.setEmail("john.doe@example.com");
        customer.setPhoneNumber("1234567890");
        customer.setAddress("123 Main St");
        customer.setIsDeleted(false);

        customer2 = new Customer();
        customer2.setCustomerId(1L);
        customer2.setFirstName("John");
        customer2.setLastName("Doe");
        customer2.setEmail("john.doe@example.com");
        customer2.setPhoneNumber("1234567890");
        customer2.setAddress("123 Main St");
        customer2.setIsDeleted(false);
    }

    @Test
    void testAllArgsConstructor() {
        LocalDateTime now = LocalDateTime.now();
        Customer testCustomer = new Customer(
            1L, "John", "Doe", "john@example.com",
            "1234567890", "123 Main St", now, now, false, null
        );

        assertEquals(1L, testCustomer.getCustomerId());
        assertEquals("John", testCustomer.getFirstName());
        assertEquals("Doe", testCustomer.getLastName());
        assertEquals("john@example.com", testCustomer.getEmail());
        assertEquals("1234567890", testCustomer.getPhoneNumber());
        assertEquals("123 Main St", testCustomer.getAddress());
        assertEquals(now, testCustomer.getCreatedAt());
        assertEquals(now, testCustomer.getUpdatedAt());
        assertFalse(testCustomer.getIsDeleted());
        assertNull(testCustomer.getDeletedAt());
    }

    @Test
    void testNoArgsConstructor() {
        Customer testCustomer = new Customer();
        assertNull(testCustomer.getCustomerId());
        assertNull(testCustomer.getFirstName());
        assertNull(testCustomer.getLastName());
        assertNull(testCustomer.getEmail());
        assertNull(testCustomer.getPhoneNumber());
        assertNull(testCustomer.getAddress());
        assertNull(testCustomer.getCreatedAt());
        assertNull(testCustomer.getUpdatedAt());
        // Lombok sets default value to false
        assertFalse(testCustomer.getIsDeleted());
        assertNull(testCustomer.getDeletedAt());
    }

    @Test
    void testOnCreate() {
        Customer newCustomer = new Customer();
        newCustomer.setFirstName("Jane");
        newCustomer.setLastName("Smith");
        newCustomer.setEmail("jane@example.com");
        newCustomer.setPhoneNumber("0987654321");
        newCustomer.setAddress("456 Oak St");

        // Simulate @PrePersist
        newCustomer.onCreate();

        assertNotNull(newCustomer.getCreatedAt());
        assertNotNull(newCustomer.getUpdatedAt());
        assertFalse(newCustomer.getIsDeleted());
        // Times might be slightly different due to execution time
        assertTrue(newCustomer.getCreatedAt().isEqual(newCustomer.getUpdatedAt()) || 
                  newCustomer.getCreatedAt().isBefore(newCustomer.getUpdatedAt()));
    }

    @Test
    void testOnCreateWithNullIsDeleted() {
        Customer newCustomer = new Customer();
        newCustomer.setIsDeleted(null);

        // Simulate @PrePersist
        newCustomer.onCreate();

        assertFalse(newCustomer.getIsDeleted());
    }

    @Test
    void testOnCreateWithExistingIsDeleted() {
        Customer newCustomer = new Customer();
        newCustomer.setIsDeleted(true);

        // Simulate @PrePersist
        newCustomer.onCreate();

        assertTrue(newCustomer.getIsDeleted());
    }

    @Test
    void testOnUpdate() {
        LocalDateTime originalCreatedAt = LocalDateTime.now().minusDays(1);
        LocalDateTime originalUpdatedAt = LocalDateTime.now().minusDays(1);
        
        customer.setCreatedAt(originalCreatedAt);
        customer.setUpdatedAt(originalUpdatedAt);

        // Simulate @PreUpdate
        customer.onUpdate();

        assertEquals(originalCreatedAt, customer.getCreatedAt());
        assertNotEquals(originalUpdatedAt, customer.getUpdatedAt());
        assertTrue(customer.getUpdatedAt().isAfter(originalUpdatedAt));
    }

    @Test
    void testEquals() {
        assertTrue(customer.equals(customer2));
        assertTrue(customer2.equals(customer));
        assertTrue(customer.equals(customer));
    }

    @Test
    void testNotEquals() {
        customer2.setCustomerId(2L);
        assertFalse(customer.equals(customer2));
        assertNotEquals(customer, null);
        assertNotEquals(customer, "not a customer");
    }

    @Test
    void testNotEqualsWithDifferentFields() {
        customer2.setFirstName("Jane");
        assertFalse(customer.equals(customer2));

        customer2.setFirstName("John");
        customer2.setLastName("Smith");
        assertFalse(customer.equals(customer2));

        customer2.setLastName("Doe");
        customer2.setEmail("jane@example.com");
        assertFalse(customer.equals(customer2));
    }

    @Test
    void testHashCode() {
        assertEquals(customer.hashCode(), customer2.hashCode());
        
        customer2.setCustomerId(2L);
        assertNotEquals(customer.hashCode(), customer2.hashCode());
    }

    @Test
    void testToString() {
        String toString = customer.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("Customer"));
        assertTrue(toString.contains("customerId=1"));
        assertTrue(toString.contains("firstName=John"));
        assertTrue(toString.contains("lastName=Doe"));
        assertTrue(toString.contains("email=john.doe@example.com"));
        assertTrue(toString.contains("phoneNumber=1234567890"));
        assertTrue(toString.contains("address=123 Main St"));
    }

    @Test
    void testSettersAndGetters() {
        Customer newCustomer = new Customer();
        
        newCustomer.setCustomerId(99L);
        assertEquals(99L, newCustomer.getCustomerId());
        
        newCustomer.setFirstName("Alice");
        assertEquals("Alice", newCustomer.getFirstName());
        
        newCustomer.setLastName("Johnson");
        assertEquals("Johnson", newCustomer.getLastName());
        
        newCustomer.setEmail("alice@example.com");
        assertEquals("alice@example.com", newCustomer.getEmail());
        
        newCustomer.setPhoneNumber("5555555555");
        assertEquals("5555555555", newCustomer.getPhoneNumber());
        
        newCustomer.setAddress("789 Pine St");
        assertEquals("789 Pine St", newCustomer.getAddress());
        
        LocalDateTime now = LocalDateTime.now();
        newCustomer.setCreatedAt(now);
        assertEquals(now, newCustomer.getCreatedAt());
        
        newCustomer.setUpdatedAt(now);
        assertEquals(now, newCustomer.getUpdatedAt());
        
        newCustomer.setIsDeleted(true);
        assertTrue(newCustomer.getIsDeleted());
        
        newCustomer.setDeletedAt(now);
        assertEquals(now, newCustomer.getDeletedAt());
    }
}