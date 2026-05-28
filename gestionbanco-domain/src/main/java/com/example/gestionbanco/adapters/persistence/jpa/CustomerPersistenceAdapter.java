package com.example.gestionbanco.adapters.persistence.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.example.gestionbanco.domain.models.enums.CustomerStatus;
import com.example.gestionbanco.domain.models.person.Customer;
import com.example.gestionbanco.domain.ports.out.CustomerPort;

@Component
public class CustomerPersistenceAdapter implements CustomerPort {

    private final CustomerJpaRepository repo;

    public CustomerPersistenceAdapter(CustomerJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public Customer save(Customer customer) {
        return repo.save(customer);
    }

    @Override
    public Customer update(Customer customer) {
        return repo.save(customer);
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return repo.findById(id);
    }

    @Override
    public Customer findByIdentificationNumber(String identificationNumber) {
        return repo.findByIdentificationNumber(identificationNumber);
    }

    @Override
    public Optional<Customer> findByEmail(String email) {
        return repo.findByEmail(email);
    }

    @Override
    public List<Customer> findByCustomerStatus(CustomerStatus status) {
        return repo.findByCustomerStatus(status);
    }

    @Override
    public List<Customer> findAll() {
        return repo.findAll();
    }

    @Override
    public void deleteById(Long id) {
        repo.deleteById(id);
    }
}
