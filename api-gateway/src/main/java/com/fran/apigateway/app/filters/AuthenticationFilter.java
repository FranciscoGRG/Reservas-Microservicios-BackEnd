package com.fran.apigateway.app.filters;

import java.util.List;

import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.http.HttpStatusCode;

import reactor.core.publisher.Mono;

@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    private static final List<String> OPEN_API_ENDPOINTS = List.of(
            "/api/v1/users/register",
            "/api/v1/users/login"); 

    private final WebClient.Builder webClientBuilder;

    public AuthenticationFilter(WebClient.Builder webClientBuilder) {
        super(Config.class);
        this.webClientBuilder = webClientBuilder;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String requestPath = exchange.getRequest().getURI().getPath();

            // 1. Verificar si la ruta es pública
            if (OPEN_API_ENDPOINTS.stream().noneMatch(requestPath::contains)) {

                // 2. Verificar el header de autorización
                if (!exchange.getRequest().getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                    return this.onError(exchange, "Authorization header is missing", HttpStatus.UNAUTHORIZED);
                }

                String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

                // 3. Llamada NO BLOQUEANTE al users-service (esperando String: el email)
                Mono<String> validationMono = webClientBuilder.build()
                        .get()
                        .uri("http://users-service/api/v1/security/validate-token")
                        .header(HttpHeaders.AUTHORIZATION, authHeader)
                        .retrieve()
                        .onStatus(HttpStatusCode::is4xxClientError, response -> 
                            // Si users-service devuelve 4xx (Token inválido, etc.)
                            Mono.error(new WebClientResponseException(
                                response.statusCode().value(), 
                                "Token validation failed in Users-Service", 
                                response.headers().asHttpHeaders(), 
                                null, 
                                null
                            ))
                        )
                        .onStatus(HttpStatusCode::is5xxServerError, response -> 
                            // Si users-service devuelve 5xx (Error interno del servicio)
                            Mono.error(new Exception("Users-Service Internal Error"))
                        )
                        .bodyToMono(String.class);


                // 4. Manejo reactivo de la respuesta (flatMap para el éxito)
                return validationMono.flatMap(userEmail -> {
                    // CASO DE ÉXITO: El token es válido y tenemos el email.

                    // Mutamos la petición para añadir el email a la cabecera (propagación de identidad)
                    ServerWebExchange mutatedExchange = exchange.mutate()
                            .request(r -> r.header("X-User-Email", userEmail))
                            .build();

                    // Continuamos con el siguiente filtro.
                    return chain.filter(mutatedExchange);
                })
                .onErrorResume(WebClientResponseException.class, e -> {
                    // Si el users-service devolvió un 4xx (lo capturamos con onStatus)
                    return this.onError(exchange, "Token validation failed", HttpStatus.UNAUTHORIZED);
                })
                .onErrorResume(e -> e.getMessage().contains("Users-Service Internal Error"), e -> {
                    // Si el users-service devolvió un 5xx
                    return this.onError(exchange, "Users Service internal error", HttpStatus.INTERNAL_SERVER_ERROR);
                })
                .onErrorResume(Exception.class, e -> {
                    // Manejo genérico de errores de red o conexión
                    return this.onError(exchange, "Internal Service Error: Cannot connect to Users-Service", HttpStatus.INTERNAL_SERVER_ERROR);
                });
            }

            // Para rutas públicas, simplemente continuamos
            return chain.filter(exchange);
        };
    }

    private Mono<Void> onError(ServerWebExchange exchange, String error, HttpStatus httpStatus) {
        exchange.getResponse().setStatusCode(httpStatus);
        exchange.getResponse().getHeaders().add("Content-Type", "application/json");
        exchange.getResponse().getHeaders().add("X-Error-Reason", error); 
        return exchange.getResponse().setComplete();
    }
    
    public static class Config {
    }
}