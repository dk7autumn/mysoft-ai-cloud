package com.mysoft.ai.config;


import com.mysoft.ai.interceptor.AuthInterceptor;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author wgq
 * @since 2026/3/11 15:52
 */
@Configuration
@AllArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/ssoLogin",
                        "/login",
                        "/static/**",
                        "/error",
                        "/swagger-ui/**",
                        "/doc.html",
                        "/v3/api-docs/**",
                        "/favicon.ico",
                        "/webjars/**",
                        "/ai/chat/openChat"
                );
    }
}
