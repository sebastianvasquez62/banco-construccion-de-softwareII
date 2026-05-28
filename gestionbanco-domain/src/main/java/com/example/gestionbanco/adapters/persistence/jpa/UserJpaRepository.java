package com.example.gestionbanco.adapters.persistence.jpa;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gestionbanco.domain.models.user.User;

public interface UserJpaRepository extends JpaRepository<User, Long> {
    Optional<User> findByUserName(String userName);
    Optional<User> findByEmail(String email);
    Optional<User> findByIdentificationNumber(String identificationNumber);
}
