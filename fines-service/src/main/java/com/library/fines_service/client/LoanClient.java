package com.library.fines_service.client;

import com.library.fines_service.config.LoanFeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Calls the Loan Service through Eureka using its registered service ID. */
@FeignClient(name = "loan-service", configuration = LoanFeignConfig.class)
public interface LoanClient {
    @GetMapping("/internal/loans/{loanId}")
    LoanResponse getLoan(@PathVariable("loanId") Long loanId);
}
