package com.example.gestionbanco.adapters.persistence.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gestionbanco.domain.models.person.Customer;
import com.example.gestionbanco.domain.models.enums.CustomerStatus;

public interface CustomerJpaRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);
    Customer findByIdentificationNumber(String identificationNumber);
    List<Customer> findByCustomerStatus(CustomerStatus status);
}
