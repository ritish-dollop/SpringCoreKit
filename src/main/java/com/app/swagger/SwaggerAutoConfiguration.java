package com.app.swagger;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.*;
import io.swagger.v3.oas.models.security.*;
import lombok.Data;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(name = "io.swagger.v3.oas.models.OpenAPI")
@ConditionalOnProperty(prefix = "common.swagger", name = "enabled",
        havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(SwaggerAutoConfiguration.SwaggerProperties.class)
public class SwaggerAutoConfiguration {

    @Data
    @ConfigurationProperties(prefix = "common.swagger")
    public static class SwaggerProperties {
        private boolean enabled       = true;
        private String  title         = "API Documentation";
        private String  description   = "Spring Boot REST API";
        private String  version       = "1.0.0";
        private String  contactName   = "";
        private String  contactEmail  = "";
        private String  contactUrl    = "";
        private String  license       = "MIT License";
        private String  licenseUrl    = "https://opensource.org/licenses/MIT";
        private boolean enableBearerAuth = true;
    }

    private static final String SCHEME = "bearerAuth";

    @Bean
    @ConditionalOnMissingBean(OpenAPI.class)
    public OpenAPI openAPI(SwaggerProperties p) {
        OpenAPI api = new OpenAPI()
                .info(new Info()
                        .title(p.getTitle())
                        .description(p.getDescription())
                        .version(p.getVersion())
                        .contact(new Contact().name(p.getContactName())
                                .email(p.getContactEmail()).url(p.getContactUrl()))
                        .license(new License().name(p.getLicense()).url(p.getLicenseUrl())));

        if (p.isEnableBearerAuth()) {
            api.components(new Components().addSecuritySchemes(SCHEME,
                            new SecurityScheme().type(SecurityScheme.Type.HTTP)
                                    .scheme("bearer").bearerFormat("JWT")))
               .addSecurityItem(new SecurityRequirement().addList(SCHEME));
        }
        return api;
    }
}