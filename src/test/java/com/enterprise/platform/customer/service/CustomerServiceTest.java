
package com.enterprise.platform.customer.service;

import com.enterprise.platform.common.exception.EmailAlreadyExistsException;
import com.enterprise.platform.common.exception.ResourceNotFoundException;
import com.enterprise.platform.customer.dto.CustomerRequest;
import com.enterprise.platform.customer.dto.CustomerResponse;
import com.enterprise.platform.customer.entity.Customer;
import com.enterprise.platform.customer.repository.CustomerRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    // Test 1: Create customer successfully
    @Test
    void shouldCreateCustomerSuccessfully() {

        CustomerRequest request = new CustomerRequest();
        request.setName("John Smith");
        request.setEmail("john@example.com");

        Customer savedCustomer = new Customer(
                "John Smith",
                "john@example.com"
        );

        when(customerRepository.existsByEmail("john@example.com"))
                .thenReturn(false);

        when(customerRepository.save(any(Customer.class)))
                .thenReturn(savedCustomer);

        CustomerResponse response =
                customerService.createCustomer(request);

        assertNotNull(response);
        assertEquals("John Smith", response.getName());
        assertEquals("john@example.com", response.getEmail());

        verify(customerRepository).existsByEmail("john@example.com");
        verify(customerRepository).save(any(Customer.class));
    }

    // Test 2: Prevent duplicate email during creation
    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        CustomerRequest request = new CustomerRequest();
        request.setName("John Smith");
        request.setEmail("john@example.com");

        when(customerRepository.existsByEmail("john@example.com"))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> customerService.createCustomer(request)
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    // Test 3: Retrieve customer successfully
    @Test
    void shouldGetCustomerByIdSuccessfully() {

        Customer customer = new Customer(
                "John Smith",
                "john@example.com"
        );

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        CustomerResponse response =
                customerService.getCustomerById(1L);

        assertNotNull(response);
        assertEquals("John Smith", response.getName());
        assertEquals("john@example.com", response.getEmail());

        verify(customerRepository).findById(1L);
    }

    // Test 4: Handle customer not found
    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {

        when(customerRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.getCustomerById(999L)
        );

        verify(customerRepository).findById(999L);
    }

    // Test 5: Update customer successfully
    @Test
    void shouldUpdateCustomerSuccessfully() {

        Customer existingCustomer = new Customer(
                "John Smith",
                "john@example.com"
        );

        CustomerRequest request = new CustomerRequest();
        request.setName("John Updated");
        request.setEmail("john.updated@example.com");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(existingCustomer));

        when(customerRepository.existsByEmail(
                "john.updated@example.com"))
                .thenReturn(false);

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResponse response =
                customerService.updateCustomer(1L, request);

        assertNotNull(response);
        assertEquals("John Updated", response.getName());
        assertEquals(
                "john.updated@example.com",
                response.getEmail()
        );

        verify(customerRepository).save(existingCustomer);
    }

    // Test 6: Prevent duplicate email during update
    @Test
    void shouldThrowExceptionWhenUpdatingToExistingEmail() {

        Customer existingCustomer = new Customer(
                "John Smith",
                "john@example.com"
        );

        CustomerRequest request = new CustomerRequest();
        request.setName("John Updated");
        request.setEmail("jane@example.com");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(existingCustomer));

        when(customerRepository.existsByEmail("jane@example.com"))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> customerService.updateCustomer(1L, request)
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    // Test 7: Delete customer successfully
    @Test
    void shouldDeleteCustomerSuccessfully() {

        when(customerRepository.existsById(1L))
                .thenReturn(true);

        assertDoesNotThrow(
                () -> customerService.deleteCustomer(1L)
        );

        verify(customerRepository).existsById(1L);
        verify(customerRepository).deleteById(1L);
    }

    // Test 8: Handle deletion when customer does not exist
    @Test
    void shouldThrowExceptionWhenDeletingNonExistingCustomer() {

        when(customerRepository.existsById(999L))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.deleteCustomer(999L)
        );

        verify(customerRepository).existsById(999L);
        verify(customerRepository, never()).deleteById(999L);
    }

    // Test 9: Get all customers with pagination and sorting
    @Test
    void shouldGetAllCustomersSuccessfully() {

        Customer customer1 = new Customer(
                "John Smith",
                "john@example.com"
        );

        Customer customer2 = new Customer(
                "Jane Smith",
                "jane@example.com"
        );

        Pageable pageable = PageRequest.of(
                0,
                2,
                Sort.by("name").ascending()
        );

        Page<Customer> customerPage = new PageImpl<>(
                List.of(customer1, customer2),
                pageable,
                2
        );

        when(customerRepository.findAll(any(Pageable.class)))
                .thenReturn(customerPage);

        Page<CustomerResponse> response =
                customerService.getAllCustomers(0, 2, "name");

        assertNotNull(response);
        assertEquals(2, response.getTotalElements());
        assertEquals("John Smith", response.getContent().get(0).getName());
        assertEquals("Jane Smith", response.getContent().get(1).getName());

        verify(customerRepository).findAll(any(Pageable.class));
    }

    // Test 10: Handle update when customer does not exist
    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingCustomer() {

        CustomerRequest request = new CustomerRequest();
        request.setName("John Updated");
        request.setEmail("john.updated@example.com");

        when(customerRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.updateCustomer(999L, request)
        );

        verify(customerRepository).findById(999L);
        verify(customerRepository, never()).save(any(Customer.class));
    }

    // Test 11: Update customer while keeping the same email
    @Test
    void shouldUpdateCustomerSuccessfullyWhenEmailRemainsSame() {

        Customer existingCustomer = new Customer(
                "John Smith",
                "john@example.com"
        );

        CustomerRequest request = new CustomerRequest();
        request.setName("John Updated");
        request.setEmail("john@example.com");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(existingCustomer));

        when(customerRepository.existsByEmail("john@example.com"))
                .thenReturn(true);

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResponse response =
                customerService.updateCustomer(1L, request);

        assertNotNull(response);
        assertEquals("John Updated", response.getName());
        assertEquals("john@example.com", response.getEmail());

        verify(customerRepository).save(existingCustomer);
    }
}
