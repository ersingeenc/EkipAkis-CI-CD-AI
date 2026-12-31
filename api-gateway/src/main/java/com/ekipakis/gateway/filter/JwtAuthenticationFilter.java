package com.ekipakis.gateway.filter;

import com.ekipakis.gateway.service.JwtService;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter
        implements GlobalFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(
            JwtService jwtService) {

        this.jwtService =
                jwtService;
    }

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        String path =
                exchange
                        .getRequest()
                        .getURI()
                        .getPath();

        HttpMethod method =
                exchange
                        .getRequest()
                        .getMethod();

        /*
         * Browser CORS preflight isteği.
         */
        if (method == HttpMethod.OPTIONS) {

            return chain.filter(
                    exchange
            );
        }

        /*
         * Login ve Register
         * herkese açık.
         */
        if (
                path.equals("/auth/login")
                        ||
                        path.equals("/auth/register")
        ) {

            return chain.filter(
                    exchange
            );
        }

        String authorization =
                exchange
                        .getRequest()
                        .getHeaders()
                        .getFirst(
                                "Authorization"
                        );

        if (
                authorization == null
                        ||
                        !authorization
                                .startsWith(
                                        "Bearer "
                                )
        ) {

            return unauthorized(
                    exchange
            );
        }

        String token =
                authorization
                        .substring(7);

        if (
                !jwtService
                        .isTokenValid(
                                token
                        )
        ) {

            return unauthorized(
                    exchange
            );
        }

        Long userId =
                jwtService
                        .getUserId(
                                token
                        );

        String email =
                jwtService
                        .getEmail(
                                token
                        );

        String role =
                jwtService
                        .getRole(
                                token
                        );

        if (
                !hasPermission(
                        path,
                        method,
                        role
                )
        ) {

            return forbidden(
                    exchange
            );
        }

        ServerWebExchange
                modifiedExchange =
                exchange
                        .mutate()
                        .request(
                                exchange
                                        .getRequest()
                                        .mutate()

                                        .header(
                                                "X-User-Id",
                                                userId.toString()
                                        )

                                        .header(
                                                "X-User-Email",
                                                email
                                        )

                                        .header(
                                                "X-User-Role",
                                                role
                                        )

                                        .build()
                        )
                        .build();

        return chain.filter(
                modifiedExchange
        );
    }

    private boolean hasPermission(
            String path,
            HttpMethod method,
            String role) {

        /*
         * Yönetici her işlemi yapabilir.
         */
        if (
                "YONETICI"
                        .equals(role)
        ) {

            return true;
        }

        /*
         * DASHBOARD
         */
        if (
                path.startsWith(
                        "/dashboard"
                )
        ) {

            return method
                    == HttpMethod.GET;
        }

        /*
         * WORKSPACE
         */
        if (
                path.startsWith(
                        "/workspaces"
                )
        ) {

            if (
                    method
                            == HttpMethod.GET
            ) {

                return true;
            }

            return "TAKIM_LIDERI"
                    .equals(role);
        }

        /*
         * TASK
         */
        if (
                path.startsWith(
                        "/tasks"
                )
        ) {

            if (
                    method
                            == HttpMethod.GET
            ) {

                return true;
            }

            if (
                    method
                            == HttpMethod.POST
                            &&
                            path.contains(
                                    "/comments"
                            )
            ) {

                return true;
            }

            if (
                    method
                            == HttpMethod.PATCH
            ) {

                return true;
            }

            return "TAKIM_LIDERI"
                    .equals(role);
        }

        /*
         * STATUS
         */
        if (
                path.startsWith(
                        "/statuses"
                )
        ) {

            if (
                    method
                            == HttpMethod.GET
                            ||
                            method
                                    == HttpMethod.POST
            ) {

                return true;
            }

            if (
                    method
                            == HttpMethod.DELETE
            ) {

                return "TAKIM_LIDERI"
                        .equals(role);
            }
        }

        /*
         * BLOCKER
         */
        if (
                path.startsWith(
                        "/blockers"
                )
        ) {

            if (
                    method
                            == HttpMethod.GET
                            ||
                            method
                                    == HttpMethod.POST
                            ||
                            method
                                    == HttpMethod.PATCH
            ) {

                return true;
            }

            if (
                    method
                            == HttpMethod.DELETE
            ) {

                return "TAKIM_LIDERI"
                        .equals(role);
            }
        }

        return false;
    }

    private Mono<Void> unauthorized(
            ServerWebExchange exchange) {

        exchange
                .getResponse()
                .setStatusCode(
                        HttpStatus.UNAUTHORIZED
                );

        return exchange
                .getResponse()
                .setComplete();
    }

    private Mono<Void> forbidden(
            ServerWebExchange exchange) {

        exchange
                .getResponse()
                .setStatusCode(
                        HttpStatus.FORBIDDEN
                );

        return exchange
                .getResponse()
                .setComplete();
    }
}