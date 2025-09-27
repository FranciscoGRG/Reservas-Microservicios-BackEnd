package com.fran.users_service.app.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fran.users_service.app.services.JwtService;

import io.jsonwebtoken.Claims;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@RestController
@RequestMapping("/api/v1/security")
public class SecurityController {

    private final JwtService jwtService;

    public SecurityController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @GetMapping("/validate-token")
    public ResponseEntity<String> validateToken(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader) {
        // Asume que el formato es "Bearer [token]"
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // Esto ya debería ser capturado por el Gateway, pero es buena práctica
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String token = authHeader.substring(7); // Extraer el token sin "Bearer "

        if (jwtService.isTokenValid(token)) {
            Claims claims = jwtService.extractAllClaims(token);
            // DEVOLVEMOS SOLO EL EMAIL (SUBJECT) COMO UN STRING
            return ResponseEntity.ok(claims.getSubject());
        } else {
            // Token inválido/expirado
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
