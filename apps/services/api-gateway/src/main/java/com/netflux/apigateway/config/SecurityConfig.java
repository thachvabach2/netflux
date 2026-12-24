package com.netflux.apigateway.config;

import java.util.Set;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.client.ClientAuthorizationException;
import org.springframework.security.oauth2.client.web.DefaultReactiveOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.ReactiveOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.ReactiveOAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.oidc.web.server.logout.OidcClientInitiatedServerLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.server.ServerOAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.client.web.server.WebSessionServerOAuth2AuthorizedClientRepository;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.HttpStatusServerEntryPoint;
import org.springframework.security.web.server.authentication.RedirectServerAuthenticationSuccessHandler;
import org.springframework.security.web.server.authentication.logout.WebSessionServerLogoutHandler;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.security.web.server.csrf.CookieServerCsrfTokenRepository;
import org.springframework.security.web.server.csrf.CsrfToken;
import org.springframework.security.web.server.csrf.ServerCsrfTokenRequestAttributeHandler;
import org.springframework.security.web.server.savedrequest.NoOpServerRequestCache;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatcher;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebSession;

import reactor.core.publisher.Mono;

@Configuration
@EnableWebFluxSecurity
class SecurityConfig {

    /**
     * Mobile: request có "Authorization: Bearer" thì kiểm JWT, không session, không
     * CSRF.
     */
    @Bean
    @Order(1)
    SecurityWebFilterChain mobileChain(ServerHttpSecurity http) {
        ServerWebExchangeMatcher hasBearer = exchange -> {
            String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            return auth != null && auth.regionMatches(true, 0, "Bearer ", 0, 7)
                    ? ServerWebExchangeMatcher.MatchResult.match()
                    : ServerWebExchangeMatcher.MatchResult.notMatch();
        };
        return http
                .securityMatcher(hasBearer)
                .authorizeExchange(a -> a.anyExchange().authenticated())
                .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()))
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .requestCache(c -> c.requestCache(NoOpServerRequestCache.getInstance()))
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .build();
    }

    /**
     * Web: đăng nhập OIDC, token nằm trong session (Redis), trình duyệt chỉ giữ cookie.
     */
    @Bean
    @Order(2)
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
                // Đích sau đăng nhập để test; đổi thành trang chủ của SPA
                .oauth2Login(o -> o.authenticationSuccessHandler(
                        new RedirectServerAuthenticationSuccessHandler("/api/v1/accounts/me")))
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
     * Phiên bên Keycloak đã bị thu hồi hoặc hết hạn: hủy session ở gateway và trả 401.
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
