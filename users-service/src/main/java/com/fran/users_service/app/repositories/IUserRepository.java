package com.fran.users_service.app.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.fran.users_service.app.dtos.UserDTO;
import com.fran.users_service.app.models.User;

@Repository
public interface IUserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    Optional<UserDTO> findUserDTOByEmail(String email);
}
