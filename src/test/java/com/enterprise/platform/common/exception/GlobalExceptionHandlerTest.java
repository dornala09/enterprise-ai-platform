package com.enterprise.platform.common.exception;

import com.enterprise.platform.common.response.ApiResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    void shouldHandleDuplicateEmailException() {

        EmailAlreadyExistsException exception =
                new EmailAlreadyExistsException(
                        "Email already registered: john@example.com"
                );

        ResponseEntity<ApiResponse<Void>> response =
                exceptionHandler.handleDuplicateEmailException(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());

        assertEquals(
                "Email already registered: john@example.com",
                response.getBody().getMessage()
        );

        assertNull(response.getBody().getData());
    }
}
