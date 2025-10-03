package com.citibank.minibank.exception;

import com.citibank.minibank.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {com.citibank.minibank.controller.CustomerController.class, GlobalExceptionHandler.class})
class GlobalExceptionHandlerTest {

    private final MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    @Autowired
    GlobalExceptionHandlerTest(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void handleCustomerNotFound_ReturnsNotFound() throws Exception {
        when(customerService.getCustomerById(999L))
                .thenThrow(new CustomerNotFoundException(999L));

        mockMvc.perform(get("/api/customers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Customer not found with ID: 999"));
    }

    @Test
    void handleIllegalArgument_ReturnsBadRequest() throws Exception {
        when(customerService.getCustomerById(anyLong()))
                .thenThrow(new IllegalArgumentException("Invalid argument provided"));

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid argument provided"));
    }

    @Test
    void handleGeneral_ReturnsInternalServerError() throws Exception {
        when(customerService.getCustomerById(anyLong()))
                .thenThrow(new RuntimeException("Something went wrong"));

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Internal server error occurred"));
    }
}
