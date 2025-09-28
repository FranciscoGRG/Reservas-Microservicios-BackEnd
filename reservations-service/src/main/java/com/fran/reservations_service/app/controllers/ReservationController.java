package com.fran.reservations_service.app.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fran.reservations_service.app.exceptions.ResourceNotFoundException;
import com.fran.reservations_service.app.models.Reservation;
import com.fran.reservations_service.app.services.ReservationService;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController {

    @Autowired
    private ReservationService service;

    @PostMapping("/create/{travelId}")
    public ResponseEntity<Reservation> createReservation(
            @RequestHeader("X-User-Email") String userEmail,
            @PathVariable Long travelId) {

        Reservation createdReservation = service.createReservation(userEmail, travelId);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdReservation);
    }

    @GetMapping
    public ResponseEntity<List<Reservation>> getReservationsByUser(
            @RequestHeader("X-User-Email") String userEmail) {

        return ResponseEntity.ok(service.getReservationByUser(userEmail));
    }

    @GetMapping("/prueba")
    public String prueba() {
        return "Esto es una funcion de prueba para probar la conexion";
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteReservation(@PathVariable("id") Long reservationId) {
        try {
            service.deleteReservation(reservationId);
            return ResponseEntity.noContent().build();
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("{id}")
    public ResponseEntity<Reservation> updateReservation(@PathVariable("id") Long id, @RequestBody Reservation updatedReservation) {
        try {
            service.update(updatedReservation, id);
            updatedReservation.setId(id);
            return ResponseEntity.ok(updatedReservation);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

}
