package com.webme.common.exception;

import com.webme.common.dto.ApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    // ---- IllegalArgumentException -> 400 ----

    @Test
    void handleBadRequest_returns400() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleBadRequest(new IllegalArgumentException("Invalid input"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void handleBadRequest_containsErrorMessage() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleBadRequest(new IllegalArgumentException("Name is required"));

        ApiResponse<Void> body = response.getBody();
        assertNotNull(body);
        assertEquals(400, body.getCode());
        assertEquals("Name is required", body.getMessage());
    }

    @Test
    void handleBadRequest_hasNullData() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleBadRequest(new IllegalArgumentException("error"));

        ApiResponse<Void> body = response.getBody();
        assertNotNull(body);
        assertNull(body.getData());
    }

    // ---- IllegalStateException -> 400 (non-rate-limit) or 429 (rate limit) ----

    @Test
    void handleIllegalState_returns400_forNonRateLimitMessage() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleIllegalState(new IllegalStateException("Already processed"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void handleIllegalState_returns400_withCorrectBody_forNonRateLimit() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleIllegalState(new IllegalStateException("Invalid state"));

        ApiResponse<Void> body = response.getBody();
        assertNotNull(body);
        assertEquals(400, body.getCode());
        assertEquals("Invalid state", body.getMessage());
    }

    @Test
    void handleIllegalState_returns429_forRateLimitMessage() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleIllegalState(new IllegalStateException("Rate limit exceeded"));

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, response.getStatusCode());
    }

    @Test
    void handleIllegalState_returns429_withCorrectBody_forRateLimit() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleIllegalState(new IllegalStateException("Rate limit exceeded"));

        ApiResponse<Void> body = response.getBody();
        assertNotNull(body);
        assertEquals(429, body.getCode());
        assertEquals("Rate limit exceeded", body.getMessage());
    }

    // ---- BadCredentialsException -> 401 ----

    @Test
    void handleBadCredentials_returns401() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleBadCredentials(new BadCredentialsException("Bad credentials"));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void handleBadCredentials_returnsGenericErrorMessage() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleBadCredentials(new BadCredentialsException("raw details"));

        ApiResponse<Void> body = response.getBody();
        assertNotNull(body);
        assertEquals(401, body.getCode());
        // Should return a generic message, not the raw exception message
        assertEquals("Username or password incorrect", body.getMessage());
    }

    // ---- AuthenticationException -> 401 ----

    @Test
    void handleAuth_returns401() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleAuth(new AuthenticationException("auth failed") {});

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void handleAuth_returnsGenericAuthMessage() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleAuth(new AuthenticationException("detail") {});

        ApiResponse<Void> body = response.getBody();
        assertNotNull(body);
        assertEquals(401, body.getCode());
        assertEquals("Authentication failed", body.getMessage());
    }

    // ---- Generic Exception -> 500 ----

    @Test
    void handleGeneric_returns500() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleGeneric(new RuntimeException("something broke"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void handleGeneric_returnsInternalServerError() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleGeneric(new RuntimeException("secret detail"));

        ApiResponse<Void> body = response.getBody();
        assertNotNull(body);
        assertEquals(500, body.getCode());
        // Should return generic message, not leak internal details
        assertEquals("Internal server error", body.getMessage());
    }

    @Test
    void handleGeneric_returnsNullData() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleGeneric(new Exception("error"));

        ApiResponse<Void> body = response.getBody();
        assertNotNull(body);
        assertNull(body.getData());
    }

    // ---- Multiple exception types produce consistent ApiResponse structure ----

    @Test
    void allHandlers_returnApiResponseWithCodeMessageAndNullData() {
        ResponseEntity<ApiResponse<Void>> badRequest =
                handler.handleBadRequest(new IllegalArgumentException("bad"));
        ResponseEntity<ApiResponse<Void>> unauthorized =
                handler.handleBadCredentials(new BadCredentialsException("bad"));
        ResponseEntity<ApiResponse<Void>> serverError =
                handler.handleGeneric(new Exception("bad"));

        assertAll(
                () -> assertNotNull(badRequest.getBody()),
                () -> assertNotNull(unauthorized.getBody()),
                () -> assertNotNull(serverError.getBody()),
                () -> assertNull(badRequest.getBody().getData()),
                () -> assertNull(unauthorized.getBody().getData()),
                () -> assertNull(serverError.getBody().getData())
        );
    }
}
