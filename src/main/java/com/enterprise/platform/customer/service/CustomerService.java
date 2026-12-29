
package com.enterprise.platform.customer.service;

import com.enterprise.platform.common.exception.EmailAlreadyExistsException;
import com.enterprise.platform.common.exception.ResourceNotFoundException;
import com.enterprise.platform.customer.dto.CustomerRequest;
import com.enterprise.platform.customer.dto.CustomerResponse;
import com.enterprise.platform.customer.entity.Customer;
import com.enterprise.platform.customer.repository.CustomerRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private static final Logger logger =
            LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Create customer
    public CustomerResponse createCustomer(CustomerRequest request) {

        logger.info("Creating customer");

        if (customerRepository.existsByEmail(request.getEmail())) {

            logger.warn("Customer registration failed: email already exists");

            throw new EmailAlreadyExistsException(
                    "Email already registered: " + request.getEmail()
            );
        }

        Customer customer = new Customer(
                request.getName(),
                request.getEmail()
        );

        Customer savedCustomer = customerRepository.save(customer);

        logger.info("Customer created successfully with id: {}",
                savedCustomer.getId());

        return new CustomerResponse(
                savedCustomer.getId(),
                savedCustomer.getName(),
                savedCustomer.getEmail()
        );
    }

    // Get all customers with pagination and sorting
    public Page<CustomerResponse> getAllCustomers(
            int page,
            int size,
            String sortBy) {

        logger.info("Fetching customers - page: {}, size: {}", page, size);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortBy).ascending()
        );

        return customerRepository.findAll(pageable)
                .map(customer -> new CustomerResponse(
                        customer.getId(),
                        customer.getName(),
                        customer.getEmail()
                ));
    }

    // Get customer by ID
    public CustomerResponse getCustomerById(Long id) {

        logger.info("Fetching customer with id: {}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + id
                ));

        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail()
        );
    }

    // Update customer
    public CustomerResponse updateCustomer(
            Long id,
            CustomerRequest request) {

        logger.info("Updating customer with id: {}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + id
                ));

        if (customerRepository.existsByEmail(request.getEmail())
                && !customer.getEmail().equalsIgnoreCase(request.getEmail())) {

            logger.warn("Customer update failed: email already exists");

            throw new EmailAlreadyExistsException(
                    "Email already registered: " + request.getEmail()
            );
        }

        customer.setName(request.getName());
        customer.setEmail(request.getEmail());

        Customer updatedCustomer = customerRepository.save(customer);

        logger.info("Customer updated successfully with id: {}", id);

        return new CustomerResponse(
                updatedCustomer.getId(),
                updatedCustomer.getName(),
                updatedCustomer.getEmail()
        );
    }

    // Delete customer
    public void deleteCustomer(Long id) {

        logger.info("Deleting customer with id: {}", id);

        if (!customerRepository.existsById(id)) {

            logger.warn(
                    "Customer deletion failed: customer not found, id: {}",
                    id
            );

            throw new ResourceNotFoundException(
                    "Customer not found with id: " + id
            );
        }

        customerRepository.deleteById(id);

        logger.info("Customer deleted successfully with id: {}", id);
    }
}
