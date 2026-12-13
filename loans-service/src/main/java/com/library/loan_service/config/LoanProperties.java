package com.library.loan_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "library.loan")
public record LoanProperties(int defaultDurationDays, int renewalDurationDays) {
}
