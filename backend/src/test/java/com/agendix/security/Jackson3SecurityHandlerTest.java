package com.agendix.security;

import com.agendix.dto.response.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import tools.jackson.databind.json.JsonMapper;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@JsonTest
@Import({RestAccessDeniedHandler.class, RestAuthenticationEntryPoint.class})
class Jackson3SecurityHandlerTest {

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private RestAccessDeniedHandler accessDeniedHandler;

    @Autowired
    private RestAuthenticationEntryPoint authenticationEntryPoint;

    @Test
    void autoconfiguresJackson3JsonMapperAndInjectsBothHandlers() {
        assertNotNull(jsonMapper);
        assertNotNull(accessDeniedHandler);
        assertNotNull(authenticationEntryPoint);
    }

    @Test
    void serializesErrorResponseWithJackson3() throws Exception {
        String json = jsonMapper.writeValueAsString(new ErrorResponse(
                422,
                "VALIDATION_ERROR",
                "La solicitud no es válida.",
                OffsetDateTime.of(2026, 11, 28, 12, 0, 0, 0, ZoneOffset.ofHours(-5))));

        assertTrue(json.contains("\"codigo\":422"));
        assertTrue(json.contains("\"error\":\"VALIDATION_ERROR\""));
        assertTrue(json.contains("\"mensaje\":\"La solicitud no es válida.\""));
        assertTrue(json.contains("\"fechaHora\""));
        assertTrue(!json.contains("password"));
    }

    @Test
    void returnsHttp401WithTheExpectedErrorFormat() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/protegido");
        MockHttpServletResponse response = new MockHttpServletResponse();

        authenticationEntryPoint.commence(request, response,
                new InsufficientAuthenticationException("Token ausente"));

        assertEquals(401, response.getStatus());
        assertEquals("application/json", response.getContentType());
        assertTrue(response.getContentAsString().contains("\"error\":\"UNAUTHORIZED\""));
        assertTrue(!response.getContentAsString().contains("Token ausente"));
        assertTrue(!response.getContentAsString().contains("JWT_SECRET"));
    }

    @Test
    void returnsHttp403WithTheExpectedErrorFormat() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/admin");
        MockHttpServletResponse response = new MockHttpServletResponse();

        accessDeniedHandler.handle(request, response,
                new AccessDeniedException("Acceso insuficiente"));

        assertEquals(403, response.getStatus());
        assertEquals("application/json", response.getContentType());
        assertTrue(response.getContentAsString().contains("\"error\":\"FORBIDDEN\""));
        assertTrue(!response.getContentAsString().contains("Acceso insuficiente"));
        assertTrue(!response.getContentAsString().contains("password"));
    }
}
