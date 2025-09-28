package com.fran.catalogoviajes.app.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fran.catalogoviajes.app.entities.Travel;
import com.fran.catalogoviajes.app.repositories.TravelRepository;

@Service
public class TravelService {

    @Autowired
    private TravelRepository repository;

    public Travel createTrable(Travel travle) {
        return repository.save(travle);
    }

    public List<Travel> findAll() {
        return repository.findAll();
    }

    public Optional<Travel> findById(Long id) {
        return repository.findById(id);
    }

    public void deleteById(Long id){
        repository.deleteById(id);
    }

    public Travel update(Long id, Travel updatedTravel) {
        Travel existingTravel = repository.findById(id).orElseThrow(() -> new RuntimeException("No se ha encontrado el travel con id: " + id));

        existingTravel.setCity(updatedTravel.getCity());
        existingTravel.setCountry(updatedTravel.getCountry());
        existingTravel.setDescription(updatedTravel.getDescription());
        existingTravel.setBasePrice(updatedTravel.getBasePrice());

        return repository.save(existingTravel);
    }
}