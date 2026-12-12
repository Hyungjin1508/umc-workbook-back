package com.umc.movie.config;

import com.umc.movie.interceptor.AuthInterceptor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.DefaultCorsProcessor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class WebConfigTest {

    @Test
    @DisplayName("운영 프론트 주소가 없어도 로컬 출처의 GET·POST·PATCH·DELETE 사전 요청을 허용한다")
    void allowsLocalOriginWithoutFrontendOrigin() throws IOException {
        for (String method : new String[]{"GET", "POST", "PATCH", "DELETE"}) {
            MockHttpServletResponse response = preflight("", "http://localhost:5173", method);

            assertThat(response.getStatus()).isEqualTo(200);
            assertThat(response.getHeader("Access-Control-Allow-Origin")).isEqualTo("http://localhost:5173");
            assertThat(response.getHeader("Access-Control-Allow-Headers")).contains("Authorization", "Content-Type");
        }
    }

    @Test
    @DisplayName("운영 프론트 주소를 추가하면 로컬과 운영 출처를 모두 허용한다")
    void allowsConfiguredFrontendAndLocalOrigin() throws IOException {
        for (String origin : new String[]{"http://localhost:5173", "https://frontend.example.com"}) {
            MockHttpServletResponse response = preflight(" https://frontend.example.com ", origin, "POST");

            assertThat(response.getStatus()).isEqualTo(200);
            assertThat(response.getHeader("Access-Control-Allow-Origin")).isEqualTo(origin);
        }
    }

    @Test
    @DisplayName("허용하지 않은 출처는 403으로 거부한다")
    void rejectsUnconfiguredOrigin() throws IOException {
        MockHttpServletResponse response = preflight("https://frontend.example.com", "https://other.example.com", "POST");

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getHeader("Access-Control-Allow-Origin")).isNull();
    }

    private MockHttpServletResponse preflight(String configuredOrigin, String requestOrigin, String method) throws IOException {
        WebConfig webConfig = new WebConfig(mock(AuthInterceptor.class));
        ReflectionTestUtils.setField(webConfig, "frontendOrigin", configuredOrigin);
        TestCorsRegistry registry = new TestCorsRegistry();
        webConfig.addCorsMappings(registry);

        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/favorites");
        request.addHeader("Origin", requestOrigin);
        request.addHeader("Access-Control-Request-Method", method);
        request.addHeader("Access-Control-Request-Headers", "Authorization, Content-Type");
        MockHttpServletResponse response = new MockHttpServletResponse();
        new DefaultCorsProcessor().processRequest(registry.configuration(), request, response);
        return response;
    }

    private static class TestCorsRegistry extends CorsRegistry {
        CorsConfiguration configuration() {
            return getCorsConfigurations().get("/**");
        }
    }
}
