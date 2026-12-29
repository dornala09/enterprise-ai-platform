
package com.enterprise.platform.customer.controller;

import com.enterprise.platform.customer.dto.CustomerRequest;
import com.enterprise.platform.customer.dto.CustomerResponse;
import com.enterprise.platform.customer.service.CustomerService;
import com.enterprise.platform.common.response.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // Create customer
    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(
            @Valid @RequestBody CustomerRequest request) {

        CustomerResponse customer =
                customerService.createCustomer(request);

        return ResponseEntity.status(201).body(
                new ApiResponse<>(
                        true,
                        "Customer created successfully",
                        customer
                )
        );
    }

    // Get all customers with pagination and sorting
    @GetMapping
    public ResponseEntity<ApiResponse<Page<CustomerResponse>>> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy) {

        Page<CustomerResponse> customers =
                customerService.getAllCustomers(page, size, sortBy);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Customers retrieved successfully",
                        customers
                )
        );
    }

    // Get customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> getCustomerById(
            @PathVariable Long id) {

        CustomerResponse customer =
                customerService.getCustomerById(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Customer retrieved successfully",
                        customer
                )
        );
    }

    // Update customer
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequest request) {

        CustomerResponse customer =
                customerService.updateCustomer(id, request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Customer updated successfully",
                        customer
                )
        );
    }

    // Delete customer
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCustomer(
            @PathVariable Long id) {

        customerService.deleteCustomer(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Customer deleted successfully",
                        null
                )
        );
    }
}
