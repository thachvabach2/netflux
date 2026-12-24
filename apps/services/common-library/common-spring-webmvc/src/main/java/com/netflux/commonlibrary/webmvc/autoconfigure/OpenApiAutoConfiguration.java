package com.netflux.commonlibrary.webmvc.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import com.netflux.commonlibrary.webmvc.openapi.OpenApiFactory;
import com.netflux.commonlibrary.webmvc.openapi.OpenApiProperties;

import io.swagger.v3.oas.models.OpenAPI;

/**
 * Publishes a default {@link OpenAPI} bean (Bearer-JWT scheme + service metadata).
 * Service overrides by simply declaring its own {@code OpenAPI} bean.
 */
@AutoConfiguration
@ConditionalOnClass(OpenAPI.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(OpenApiProperties.class)
public class OpenApiAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(OpenAPI.class)
    public OpenAPI commonOpenAPI(OpenApiProperties props) {
        return OpenApiFactory.build(props);
    }
}
