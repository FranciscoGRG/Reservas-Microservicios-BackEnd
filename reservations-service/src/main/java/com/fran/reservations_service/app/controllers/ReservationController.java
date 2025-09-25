package com.fran.reservations_service.app.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fran.reservations_service.app.models.Reservation;
import com.fran.reservations_service.app.services.ReservationService;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController {

    @Autowired
    private ReservationService service;

    @PostMapping("/create/{userEmail}/{travelId}")
    public ResponseEntity<Reservation> createReservation(@PathVariable String userEmail, @PathVariable Long travelId) {
        return ResponseEntity.ok(service.createReservation(userEmail, travelId));
    }

    @GetMapping("/{userEmail}")
    public ResponseEntity<List<Reservation>> getReservationsByUser(@PathVariable String userEmail) {
        return ResponseEntity.ok(service.getReservationByUser(userEmail));
    }

    @GetMapping("/prueba")
    public String prueba() {
        return "Esto es una funcion de prueba para probar la conexion";
    }
    
    
    
}
