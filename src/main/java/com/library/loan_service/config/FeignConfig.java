package com.library.loan_service.config;

import feign.RequestInterceptor;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;


@Configuration
public class FeignConfig {

    private static final List<String> FORWARDED = List.of("Authorization", "X-User-Id", "X-User-Role");

    @Bean
    public RequestInterceptor identityForwardingInterceptor() {
        return template -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
                for (String header : FORWARDED) {
                    String value = attrs.getRequest().getHeader(header);
                    if (value != null) {
                        template.header(header, value);
                    }
                }
            }
        };
    }
}
