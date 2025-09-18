package com.fran.catalogoviajes.app.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.fran.catalogoviajes.app.entities.Travel;

@Repository
public interface TravelRepository extends JpaRepository<Travel, Long> {

}
