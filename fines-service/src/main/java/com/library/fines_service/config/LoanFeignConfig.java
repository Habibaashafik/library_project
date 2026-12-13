package com.library.fines_service.config;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

/** Adds the shared internal-service key to calls from Fines Service to Loan Service. */
public class LoanFeignConfig {
    @Bean
    RequestInterceptor internalServiceKeyInterceptor(
            @Value("${security.internal.api-key}") String apiKey) {
        return template -> template.header("X-Internal-Service-Key", apiKey);
    }
}
