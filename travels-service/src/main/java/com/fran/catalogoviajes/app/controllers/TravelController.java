package com.fran.catalogoviajes.app.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fran.catalogoviajes.app.entities.Travel;
import com.fran.catalogoviajes.app.services.TravelService;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;




@RestController
@RequestMapping("/api/v1/travels")
public class TravelController {

    @Autowired
    private TravelService service;

    @GetMapping()
    public List<Travel> getAllTravels() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Optional<Travel> getTravelById(@PathVariable Long id){
        return service.findById(id);
    }

    @PostMapping()
    public Travel createTravel(@RequestBody Travel travel) {
        return service.createTrable(travel);
    }

    @DeleteMapping("/{id}")
    public void deleteTravel(@PathVariable Long id){
        service.deleteById(id);
    }
    
    @PutMapping("/{id}")
    public Travel updateTravel(@PathVariable Long id, @RequestBody Travel travel) {
        return service.update(id, travel);
    }
}
