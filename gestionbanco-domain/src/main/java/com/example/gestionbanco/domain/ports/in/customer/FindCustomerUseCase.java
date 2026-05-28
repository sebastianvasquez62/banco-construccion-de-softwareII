package com.example.gestionbanco.domain.ports.in.customer;

import java.util.List;
import com.example.gestionbanco.domain.models.person.Customer;

/**
 * Caso de uso: consultas de Customer.
 */
public interface FindCustomerUseCase {

    Customer findById(Long id);

    Customer findByIdentificationNumber(String identificationNumber);

    List<Customer> findAll();
}
