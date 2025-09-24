package com.fran.reservations_service.app.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fran.reservations_service.app.clients.ITravelCliente;
import com.fran.reservations_service.app.clients.IUserClient;
import com.fran.reservations_service.app.models.Reservation;
import com.fran.reservations_service.app.repositories.IReservationRepository;

import feign.FeignException;

@Service
public class ReservationService {

    @Autowired
    private IReservationRepository reservationRepository;

    @Autowired
    private IUserClient userClient;

    @Autowired
    private ITravelCliente travelClient;

    public Reservation createReservation(String userEmail, Long travelId){
        try {
            userClient.getProfileByEmail(userEmail);
        } catch (FeignException e) {
            throw new RuntimeException("El usuario con email " + userEmail + " no existe");
        }

        try {
            travelClient.getTravelById(travelId);
        } catch (FeignException e) {
            throw new RuntimeException("El viaje con id: " + travelId + " no existe");
        }

        Reservation reservation = new Reservation();
        reservation.setUserEmail(userEmail);
        reservation.setTravelId(travelId);
        reservation.setReservationDate(LocalDateTime.now());

        return reservationRepository.save(reservation);
    }

    public List<Reservation> getReservationByUser(String userEmail) {
        return reservationRepository.findByUserEmail(userEmail);
    }
}
