package com.netflux.apigateway.config;

import java.util.Set;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.client.ClientAuthorizationException;
import org.springframework.security.oauth2.client.ReactiveOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.ReactiveOAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.oidc.web.server.logout.OidcClientInitiatedServerLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultReactiveOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.web.server.ServerOAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.client.web.server.WebSessionServerOAuth2AuthorizedClientRepository;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.HttpStatusServerEntryPoint;
import org.springframework.security.web.server.authentication.RedirectServerAuthenticationSuccessHandler;
import org.springframework.security.web.server.authentication.logout.WebSessionServerLogoutHandler;
import org.springframework.security.web.server.csrf.CookieServerCsrfTokenRepository;
import org.springframework.security.web.server.csrf.CsrfToken;
import org.springframework.security.web.server.csrf.ServerCsrfTokenRequestAttributeHandler;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebSession;

import reactor.core.publisher.Mono;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    // code here
    /**
     * Mobile: request có "Authorization: Bearer" thì kiểm JWT, không session, không
     * CSRF.
     */

    @Bean
    SecurityWebFilterChain webChain(ServerHttpSecurity http, ReactiveClientRegistrationRepository clients) {
        var logoutSuccess = new OidcClientInitiatedServerLogoutSuccessHandler(clients);
        logoutSuccess.setPostLogoutRedirectUri("{baseUrl}/");

        return http
                .authorizeExchange(a -> a
                        .pathMatchers("/", "/index.html", "/actuator/health").permitAll()
                        .anyExchange().authenticated())
                // API trả 401 thay vì redirect; SPA tự chuyển sang /oauth2/authorization/keycloak
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(new HttpStatusServerEntryPoint(HttpStatus.UNAUTHORIZED)))
                // Redirect sau khi login success
                // Sau đổi thành URI của SPA (vd: http://localhost:3000)
                .oauth2Login(o -> o.authenticationSuccessHandler(
                        new RedirectServerAuthenticationSuccessHandler("/")))
                .csrf(c -> c
                        .csrfTokenRepository(CookieServerCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new ServerCsrfTokenRequestAttributeHandler()))
                .logout(l -> l
                        // thêm vào handler mặc định, không thay thế
                        .logoutHandler(handlers -> handlers.add(new WebSessionServerLogoutHandler()))
                        .logoutSuccessHandler(logoutSuccess))
                .build();
    }

    /** Lưu token trong WebSession (Redis). Mặc định là bộ nhớ của từng instance. */
    @Bean
    ServerOAuth2AuthorizedClientRepository authorizedClientRepository() {
        return new WebSessionServerOAuth2AuthorizedClientRepository();
    }

    @Bean
    ReactiveOAuth2AuthorizedClientManager authorizedClientManager(
            ReactiveClientRegistrationRepository clients, ServerOAuth2AuthorizedClientRepository repository) {
        var manager = new DefaultReactiveOAuth2AuthorizedClientManager(clients, repository);
        manager.setAuthorizedClientProvider(ReactiveOAuth2AuthorizedClientProviderBuilder.builder()
                .authorizationCode()
                .refreshToken()
                .build());
        return manager;
    }

    /** CSRF token được tạo lười, phải subscribe thì cookie XSRF-TOKEN mới được ghi. */
    @Bean
    WebFilter csrfCookieFilter() {
        return (exchange, chain) -> {
            Mono<CsrfToken> token = exchange.getAttributeOrDefault(CsrfToken.class.getName(), Mono.empty());
            return token.then(chain.filter(exchange));
        };
    }

    /**
     * Nếu session ở Keycloak bị thu hồi hoặc hết hạn
     * -> hủy session ở gateway và return 401.
     */
    @Bean
    WebFilter expiredLoginFilter() {
        var loginGone = Set.of("invalid_grant", "client_authorization_required");
        return (exchange, chain) -> chain.filter(exchange)
                .onErrorResume(ClientAuthorizationException.class, ex -> {
                    // lỗi khác (ví dụ Keycloak đang sập) thì không đăng xuất người dùng
                    if (!loginGone.contains(ex.getError().getErrorCode())) {
                        return Mono.error(ex);
                    }
                    return exchange.getSession()
                            .flatMap(WebSession::invalidate)
                            .then(Mono.defer(() -> {
                                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                                return exchange.getResponse().setComplete();
                            }));
                });
    }
}
