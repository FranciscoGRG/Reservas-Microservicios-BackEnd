package com.fran.reservations_service.app.repositories;

import org.springframework.stereotype.Repository;

import com.fran.reservations_service.app.models.Reservation;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface IReservationRepository extends JpaRepository<Reservation, Long> {
List<Reservation> findByUserEmail(String userEmail);
}
