package com.example.gestionbanco.domain.ports.in.customer;

import com.example.gestionbanco.domain.models.person.Customer;

/**
 * Caso de uso: actualizar datos de contacto de un Customer existente.
 * RN-01 (identificationNumber inmutable) se valida en el servicio.
 */
public interface UpdateCustomerUseCase {

    Customer updateCustomer(Customer customer);
}
