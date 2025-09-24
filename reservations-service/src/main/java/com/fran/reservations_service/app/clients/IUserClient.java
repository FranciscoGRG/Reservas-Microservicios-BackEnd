package com.fran.reservations_service.app.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.fran.reservations_service.app.dtos.UserDto;

@FeignClient(name = "users-service")
public interface IUserClient {

    @GetMapping("/api/v1/users/profile/{email}")
    UserDto getProfileByEmail(@PathVariable("email") String email);
}
