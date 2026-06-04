package com.webme.common.dto;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ApiResponseTest {

    // ---- success() factory method ----

    @Test
    void success_returnsCode200() {
        ApiResponse<String> response = ApiResponse.success("data");

        assertEquals(200, response.getCode());
    }

    @Test
    void success_returnsOkMessage() {
        ApiResponse<String> response = ApiResponse.success("data");

        assertEquals("OK", response.getMessage());
    }

    @Test
    void success_populatesDataField() {
        String payload = "hello";
        ApiResponse<String> response = ApiResponse.success(payload);

        assertEquals("hello", response.getData());
    }

    @Test
    void success_worksWithNullData() {
        ApiResponse<Object> response = ApiResponse.success(null);

        assertEquals(200, response.getCode());
        assertEquals("OK", response.getMessage());
        assertNull(response.getData());
    }

    @Test
    void success_worksWithComplexData() {
        List<String> list = List.of("a", "b", "c");
        ApiResponse<List<String>> response = ApiResponse.success(list);

        assertEquals(list, response.getData());
        assertEquals(3, response.getData().size());
    }

    @Test
    void success_worksWithMapData() {
        Map<String, Object> data = Map.of("key", "value", "count", 42);
        ApiResponse<Map<String, Object>> response = ApiResponse.success(data);

        assertEquals("value", response.getData().get("key"));
        assertEquals(42, response.getData().get("count"));
    }

    @Test
    void success_worksWithIntegerData() {
        ApiResponse<Integer> response = ApiResponse.success(42);

        assertEquals(42, response.getData());
    }

    // ---- error() factory method ----

    @Test
    void error_returnsSpecifiedCode() {
        ApiResponse<Void> response = ApiResponse.error(404, "Not found");

        assertEquals(404, response.getCode());
    }

    @Test
    void error_returnsSpecifiedMessage() {
        ApiResponse<Void> response = ApiResponse.error(400, "Bad request");

        assertEquals("Bad request", response.getMessage());
    }

    @Test
    void error_returnsNullData() {
        ApiResponse<Void> response = ApiResponse.error(500, "Internal error");

        assertNull(response.getData());
    }

    @Test
    void error_worksWithVariousCodes() {
        assertAll(
                () -> assertEquals(400, ApiResponse.error(400, "bad").getCode()),
                () -> assertEquals(401, ApiResponse.error(401, "unauthorized").getCode()),
                () -> assertEquals(403, ApiResponse.error(403, "forbidden").getCode()),
                () -> assertEquals(404, ApiResponse.error(404, "not found").getCode()),
                () -> assertEquals(429, ApiResponse.error(429, "rate limited").getCode()),
                () -> assertEquals(500, ApiResponse.error(500, "server error").getCode())
        );
    }

    @Test
    void error_worksWithEmptyMessage() {
        ApiResponse<Void> response = ApiResponse.error(400, "");

        assertEquals(400, response.getCode());
        assertEquals("", response.getMessage());
    }

    // ---- Data field population ----

    @Test
    void dataField_isMutableViaSetter() {
        ApiResponse<String> response = ApiResponse.success("initial");
        response.setData("updated");

        assertEquals("updated", response.getData());
    }

    @Test
    void codeField_isMutableViaSetter() {
        ApiResponse<String> response = ApiResponse.success("data");
        response.setCode(201);

        assertEquals(201, response.getCode());
    }

    @Test
    void messageField_isMutableViaSetter() {
        ApiResponse<String> response = ApiResponse.success("data");
        response.setMessage("Custom message");

        assertEquals("Custom message", response.getMessage());
    }

    // ---- Default constructor ----

    @Test
    void defaultConstructor_createsEmptyResponse() {
        ApiResponse<Object> response = new ApiResponse<>();

        assertEquals(0, response.getCode());
        assertNull(response.getMessage());
        assertNull(response.getData());
    }

    // ---- Parameterized constructor ----

    @Test
    void parameterizedConstructor_setsAllFields() {
        ApiResponse<String> response = new ApiResponse<>(201, "Created", "resource");

        assertEquals(201, response.getCode());
        assertEquals("Created", response.getMessage());
        assertEquals("resource", response.getData());
    }

    // ---- Generic type support ----

    @Test
    void supportsBooleanDataType() {
        ApiResponse<Boolean> response = ApiResponse.success(true);

        assertTrue(response.getData());
    }

    @Test
    void supportsNestedGenericType() {
        ApiResponse<List<Map<String, String>>> response = ApiResponse.success(
                List.of(Map.of("id", "1", "name", "test"))
        );

        assertEquals("test", response.getData().get(0).get("name"));
    }
}
