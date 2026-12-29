
package com.enterprise.platform.customer.controller;

import com.enterprise.platform.common.exception.GlobalExceptionHandler;
import com.enterprise.platform.common.exception.ResourceNotFoundException;
import com.enterprise.platform.customer.dto.CustomerRequest;
import com.enterprise.platform.customer.dto.CustomerResponse;
import com.enterprise.platform.customer.service.CustomerService;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
@Import(GlobalExceptionHandler.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CustomerService customerService;

    @Test
    void shouldCreateCustomerSuccessfully() throws Exception {

        CustomerRequest request = new CustomerRequest();
        request.setName("John Smith");
        request.setEmail("john@example.com");

        CustomerResponse response =
                new CustomerResponse(1L, "John Smith", "john@example.com");

        when(customerService.createCustomer(any(CustomerRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("John Smith"));
    }

    @Test
    void shouldReturnValidationErrorForInvalidCustomer() throws Exception {

        CustomerRequest request = new CustomerRequest();
        request.setName("");
        request.setEmail("invalid-email");

        mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.data.name").exists())
                .andExpect(jsonPath("$.data.email").exists());

        verify(customerService, never())
                .createCustomer(any(CustomerRequest.class));
    }

    @Test
    void shouldGetCustomerByIdSuccessfully() throws Exception {

        CustomerResponse response =
                new CustomerResponse(1L, "John Smith", "john@example.com");

        when(customerService.getCustomerById(1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("John Smith"));
    }

    @Test
    void shouldReturnNotFoundWhenCustomerDoesNotExist() throws Exception {

        when(customerService.getCustomerById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Customer not found with id: 999"));

        mockMvc.perform(get("/api/customers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message")
                        .value("Customer not found with id: 999"));
    }

    @Test
    void shouldDeleteCustomerSuccessfully() throws Exception {

        mockMvc.perform(delete("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Customer deleted successfully"));

        verify(customerService).deleteCustomer(1L);
    }

    // New test: Get all customers with pagination and sorting
    @Test
    void shouldGetAllCustomersSuccessfully() throws Exception {

        CustomerResponse response =
                new CustomerResponse(1L, "John Smith", "john@example.com");

        PageImpl<CustomerResponse> customers =
                new PageImpl<>(
                        List.of(response),
                        PageRequest.of(0, 10, Sort.by("id").ascending()),
                        1
                );

        when(customerService.getAllCustomers(0, 10, "id"))
                .thenReturn(customers);

        mockMvc.perform(get("/api/customers")
                .param("page", "0")
                .param("size", "10")
                .param("sortBy", "id"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].id").value(1))
                .andExpect(jsonPath("$.data.content[0].name")
                        .value("John Smith"));

        verify(customerService).getAllCustomers(0, 10, "id");
    }

    // New test: Update customer successfully
    @Test
    void shouldUpdateCustomerSuccessfully() throws Exception {

        CustomerRequest request = new CustomerRequest();
        request.setName("John Updated");
        request.setEmail("john.updated@example.com");

        CustomerResponse response =
                new CustomerResponse(
                        1L,
                        "John Updated",
                        "john.updated@example.com"
                );

        when(customerService.updateCustomer(
                eq(1L),
                any(CustomerRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/customers/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("John Updated"))
                .andExpect(jsonPath("$.data.email")
                        .value("john.updated@example.com"));

        verify(customerService).updateCustomer(
                eq(1L),
                any(CustomerRequest.class));
    }
}
