package com.library.book_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import org.springdoc.core.customizers.OpenApiCustomizer;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI booksOpenApi() {
        return new OpenAPI().info(new Info().title("Library Book Service API")
                .version("1.0.0")
                .description("Book catalog and physical copies. "
                        + "Identity comes from the X-User-Id / X-User-Role headers set by the API Gateway."));
    }

@Bean
OpenApiCustomizer identityHeaders() {
    return openApi -> openApi.getPaths().values().forEach(path ->
        path.readOperations().forEach(op -> {
            op.addParametersItem(new HeaderParameter().name("X-User-Id")
                .required(true).schema(new StringSchema()).example("1"));
            op.addParametersItem(new HeaderParameter().name("X-User-Role")
                .required(true).schema(new StringSchema()).example("LIBRARIAN"));
        }));
}
}
