package com.fran.reservations_service.app.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fran.reservations_service.app.clients.ITravelCliente;
import com.fran.reservations_service.app.dtos.Travel;
import com.fran.reservations_service.app.exceptions.ResourceNotFoundException;
import com.fran.reservations_service.app.models.Reservation;
import com.fran.reservations_service.app.repositories.IReservationRepository;

import feign.FeignException;

@Service
public class ReservationService {

    @Autowired
    private IReservationRepository reservationRepository;

    @Autowired
    private ITravelCliente travelClient;

    public Reservation createReservation(String userEmail, Long travelId) {

        Travel travelDto;

        try {
            travelDto = travelClient.getTravelById(travelId);
        } catch (FeignException e) {
            throw new RuntimeException("Error al comunicarse con el servicio de viajes: " + e.getMessage());
        }

        if (travelDto == null) {
            throw new ResourceNotFoundException("El viaje con ID: " + travelId + " no existe.");
        }

        Reservation reservation = new Reservation();
        reservation.setUserEmail(userEmail);

        reservation.setTravelId(travelDto.getId());
        reservation.setReservationDate(LocalDateTime.now());

        return reservationRepository.save(reservation);
    }

    public List<Reservation> getReservationByUser(String userEmail) {
        return reservationRepository.findByUserEmail(userEmail);
    }

    public void deleteReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("La reserva con el id: " + id + " no existe"));
        reservationRepository.delete(reservation);
    }

    // public Reservation update(Reservation updatedReservation, Long id) {
    //     Reservation existingReservation = reservationRepository.findById(id)
    //             .orElseThrow(() -> new ResourceNotFoundException("La reserva con el id: " + id + " no existe"));

    //     Travel travelDto;

    //     try {
    //         travelDto = travelClient.getTravelById(updatedReservation.getTravelId());
    //     } catch (FeignException e) {
    //         throw new RuntimeException("Error al comunicarse con el servicio de viajes: " + e.getMessage());
    //     }

    //     if (travelDto == null) {
    //         throw new ResourceNotFoundException("El viaje con ID: " + updatedReservation.getTravelId() + " no existe.");
    //     }

    //     existingReservation.setTravelId(updatedReservation.getTravelId());

    //     return reservationRepository.save(existingReservation);
    // }
}
