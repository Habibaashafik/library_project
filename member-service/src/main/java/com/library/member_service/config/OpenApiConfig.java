package com.library.member_service.config;

import com.library.member_service.security.CurrentUser;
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
    OpenAPI membersOpenApi() {
        return new OpenAPI().info(new Info().title("Library Member Service API")
                .version("1.0.0")
                .description("Registration, login (JWT) and account management. "
                        + "Register and login are public; the other endpoints get the identity from the "
                        + "X-User-Id / X-User-Role headers set by the API Gateway."));
    }


    @Bean
    OpenApiCustomizer identityHeaders() {
        return openApi -> openApi.getPaths().forEach((path, item) -> {
            if (path.startsWith("/api/auth")) {
                return;
            }
            item.readOperations().forEach(op -> {
                op.addParametersItem(new HeaderParameter().name("X-User-Id")
                        .required(true).schema(new StringSchema()).example("1"));
                op.addParametersItem(new HeaderParameter().name("X-User-Role")
                        .required(true).schema(new StringSchema()).example("ADMIN"));
            });
        });
    }
}
