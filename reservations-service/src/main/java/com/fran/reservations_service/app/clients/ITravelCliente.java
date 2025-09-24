package com.fran.reservations_service.app.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.fran.reservations_service.app.dtos.Travel;

@FeignClient(name = "travels-service")
public interface ITravelCliente {
    @GetMapping("/api/v1/travels/{id}")
    Travel getTravelById(@PathVariable("id") Long id);
}
