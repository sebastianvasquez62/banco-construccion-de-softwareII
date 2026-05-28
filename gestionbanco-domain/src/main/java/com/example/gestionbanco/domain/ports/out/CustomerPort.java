package com.example.gestionbanco.domain.ports.out;

import java.util.List;
import java.util.Optional;

import com.example.gestionbanco.domain.models.enums.CustomerStatus;
import com.example.gestionbanco.domain.models.person.Customer;

/**
 * Puerto de salida para persistencia de Customer (Cliente).
 *
 * El dominio depende de esta interfaz; la implementación (Adapter) vive en
 * la capa de application/adapters/persistence y conoce JPA / MySQL.
 */
public interface CustomerPort {

    /**
     * Guarda un nuevo Customer (Individual o Business).
     */
    Customer save(Customer customer);

    /**
     * Actualiza un Customer existente.
     */
    Customer update(Customer customer);

    /**
     * Busca por ID interno.
     */
    Optional<Customer> findById(Long id);

    /**
     * Busca por número de identificación (DNI/Cédula/NIT).
     * Usado para validar la regla RN-01 (unicidad).
     */
    Customer findByIdentificationNumber(String identificationNumber);

    /**
     * Busca por correo electrónico.
     */
    Optional<Customer> findByEmail(String email);

    /**
     * Lista todos los clientes con un estado dado.
     */
    List<Customer> findByCustomerStatus(CustomerStatus status);

    /**
     * Lista todos los clientes.
     */
    List<Customer> findAll();

    /**
     * Elimina un Customer por ID interno.
     */
    void deleteById(Long id);
}
