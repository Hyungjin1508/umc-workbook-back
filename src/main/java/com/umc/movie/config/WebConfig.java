// src/main/java/com/umc/movie/config/WebConfig.java
package com.umc.movie.config;

import com.umc.movie.interceptor.AuthInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;


@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Value("${FRONTEND_ORIGIN:}")
    private String frontendOrigin;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] origins = StringUtils.hasText(frontendOrigin)
                ? new String[]{"http://localhost:5173", frontendOrigin.trim()}
                : new String[]{"http://localhost:5173"};
        registry.addMapping("/**") // 모든 경로에 대해
                .allowedOrigins(origins)
                .allowedMethods("GET", "POST", "PATCH", "DELETE")
                .allowedHeaders("*");
    }

    // src/main/java/com/umc/movie/config/WebConfig.java
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                // 일단 모든 경로를 잠그고
                .addPathPatterns("/**")
                // 로그인 없이도 써야 하는 경로만 예외로 열어줍니다
                .excludePathPatterns(
                        "/auth/**",              // 로그인
                        "/members",              // 회원가입 (POST /members)
                        "/members/nickname/**",  // 닉네임 중복 체크
                        "/members/email/**",     // 이메일 중복 체크
                        "/members/*/ratings",    // 유저별 평점 조회 (누구나 볼 수 있는 목록)
                        "/error",                // 스프링이 내부적으로 쓰는 경로
                        "/swagger-ui.html",      // Swagger UI로 보내주는 주소
                        "/swagger-ui/**",        // Swagger UI 화면
                        "/v3/api-docs/**"        // Swagger UI가 읽어가는 API 문서(JSON)
                );
    }


}
