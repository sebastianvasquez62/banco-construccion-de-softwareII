package com.example.gestionbanco.domain.ports.in.customer;

import com.example.gestionbanco.domain.models.person.Customer;

/**
 * Caso de uso: registrar un nuevo cliente (Individual o Business)
 * aplicando todas las reglas de negocio del documento.
 */
public interface CreateCustomerUseCase {

    Customer createCustomer(Customer customer);
}
