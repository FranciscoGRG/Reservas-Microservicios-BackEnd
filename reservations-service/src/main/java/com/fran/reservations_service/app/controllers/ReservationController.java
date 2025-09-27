package com.fran.reservations_service.app.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fran.reservations_service.app.models.Reservation;
import com.fran.reservations_service.app.services.ReservationService;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController {

    @Autowired
    private ReservationService service;

    // Método createReservation: NO necesita cambios (ya lo corregimos)
    @PostMapping("/create/{travelId}")
    public ResponseEntity<Reservation> createReservation(
            @RequestHeader("X-User-Email") String userEmail,
            @PathVariable Long travelId) {

        Reservation createdReservation = service.createReservation(userEmail, travelId);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdReservation);
    }

    // CAMBIO CLAVE: Eliminar la variable de la URL y usar la cabecera.
    @GetMapping // Nueva ruta: /api/v1/reservations
    public ResponseEntity<List<Reservation>> getReservationsByUser(
            @RequestHeader("X-User-Email") String userEmail) { // <-- Lee el email validado

        // El usuario solo puede ver sus propias reservas
        return ResponseEntity.ok(service.getReservationByUser(userEmail));
    }

    // Método prueba: NO necesita cambios
    @GetMapping("/prueba")
    public String prueba() {
        return "Esto es una funcion de prueba para probar la conexion";
    }

}
