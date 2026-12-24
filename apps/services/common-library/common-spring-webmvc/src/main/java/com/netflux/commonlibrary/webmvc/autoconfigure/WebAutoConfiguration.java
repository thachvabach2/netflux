package com.netflux.commonlibrary.webmvc.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.netflux.commonlibrary.webmvc.web.advice.ApiExceptionHandler;

import jakarta.servlet.Servlet;

@AutoConfiguration
@ConditionalOnClass({ Servlet.class, WebMvcConfigurer.class })
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class WebAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(ApiExceptionHandler.class)
    @ConditionalOnProperty(prefix = "netflux.web.exception-handler", name = "enabled", havingValue = "true", matchIfMissing = true)
    public ApiExceptionHandler apiExceptionHandler() {
        return new ApiExceptionHandler();
    }

}
