
package com.enterprise.platform.customer.integration;

import com.enterprise.platform.customer.dto.CustomerRequest;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CustomerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCompleteCustomerLifecycle() throws Exception {

        String email = "integration-" + UUID.randomUUID()
                + "@example.com";

        // 1. Create customer
        CustomerRequest request = new CustomerRequest();
        request.setName("Integration Test Customer");
        request.setEmail(email);

        MvcResult createResult = mockMvc.perform(
                post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name")
                        .value("Integration Test Customer"))
                .andReturn();

        String responseBody =
                createResult.getResponse().getContentAsString();

        Long customerId = objectMapper.readTree(responseBody)
                .get("data")
                .get("id")
                .asLong();

        assertTrue(customerId > 0);

        // 2. Get customer by ID
        mockMvc.perform(
                get("/api/customers/{id}", customerId)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value(email));

        // 3. Get all customers
        mockMvc.perform(
                get("/api/customers")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "id")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 4. Update customer
        CustomerRequest updateRequest = new CustomerRequest();
        updateRequest.setName("Updated Integration Customer");
        updateRequest.setEmail(email);

        mockMvc.perform(
                put("/api/customers/{id}", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest))
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name")
                        .value("Updated Integration Customer"));

        // 5. Delete customer
        mockMvc.perform(
                delete("/api/customers/{id}", customerId)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 6. Verify customer no longer exists
        mockMvc.perform(
                get("/api/customers/{id}", customerId)
        )
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidCustomerRequest() throws Exception {

        CustomerRequest request = new CustomerRequest();
        request.setName("");
        request.setEmail("invalid-email");

        mockMvc.perform(
                post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message")
                        .value("Validation failed"));
    }
}
