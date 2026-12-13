package com.library.loan_service.config;

import com.library.loan_service.security.CurrentUser;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    static {
       
        SpringDocUtils.getConfig().addRequestWrapperToIgnore(CurrentUser.class);
    }

    @Bean
    OpenAPI loansOpenApi() {
        return new OpenAPI().info(new Info().title("Library Loan Service API")
                .version("1.0.0")
                .description("Borrow requests, loans, renewals and returns. "
                        + "Identity comes from the X-User-Id / X-User-Role headers set by the API Gateway."));
    }

    
    @Bean
    OpenApiCustomizer identityHeaders() {
        return openApi -> openApi.getPaths().forEach((path, item) -> {
            if (path.startsWith("/internal")) {
                return; 
            }
            item.readOperations().forEach(op -> {
                op.addParametersItem(new HeaderParameter().name("X-User-Id")
                        .required(true).schema(new StringSchema()).example("5"));
                op.addParametersItem(new HeaderParameter().name("X-User-Role")
                        .required(true).schema(new StringSchema()).example("MEMBER"));
            });
        });
    }
}