package com.finance.dashboard.config;

import com.finance.dashboard.security.MockAuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final MockAuthInterceptor mockAuthInterceptor;

    public WebConfig(MockAuthInterceptor mockAuthInterceptor) {
        this.mockAuthInterceptor = mockAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(mockAuthInterceptor).addPathPatterns("/api/**");
    }
}
