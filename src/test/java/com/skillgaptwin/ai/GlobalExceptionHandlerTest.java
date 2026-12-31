package com.skillgaptwin.ai;

import com.skillgaptwin.ai.dto.ApiResponse;
import com.skillgaptwin.ai.exception.BadRequestException;
import com.skillgaptwin.ai.exception.DuplicateResourceException;
import com.skillgaptwin.ai.exception.GlobalExceptionHandler;
import com.skillgaptwin.ai.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleNotFoundReturns404AndStandardFormat() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleNotFound(new ResourceNotFoundException("Skill not found"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
        assertEquals("Skill not found", response.getBody().getMessage());
        assertNotNull(response.getBody().getTimestamp());
    }

    @Test
    void handleBadRequestReturns400() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleBadRequest(new BadRequestException("Invalid score range"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    void handleDuplicateReturns409() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleDuplicate(new DuplicateResourceException("Email already registered"));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    void handleNoResourceFoundReturns404WithoutLeakingPath() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleNoResourceFound(new NoResourceFoundException(HttpMethod.GET, "secret/internal/path.css"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
        assertEquals("Resource not found", response.getBody().getMessage());
    }
}
