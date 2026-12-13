package com.library.loan_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;


@FeignClient(name = "fines-service")
public interface FineClient {

    @PostMapping("/internal/fines/loans/{loanId}/calculate")
    void calculateFine(@PathVariable("loanId") Long loanId,
                       @RequestHeader("X-Internal-Service-Key") String apiKey);
}
