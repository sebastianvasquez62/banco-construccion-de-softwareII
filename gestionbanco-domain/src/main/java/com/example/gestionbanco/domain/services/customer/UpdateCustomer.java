package com.example.gestionbanco.domain.services.customer;

import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.person.Customer;
import com.example.gestionbanco.domain.ports.in.customer.UpdateCustomerUseCase;
import com.example.gestionbanco.domain.ports.out.CustomerPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de actualización de datos del Cliente.
 *
 * Permite modificar campos de contacto: email, teléfono, dirección y nombre.
 * RN-01: el identificationNumber es INMUTABLE (no se permite cambiar).
 * Mantiene las validaciones de formato.
 */
@Service
@RequiredArgsConstructor
public class UpdateCustomer implements UpdateCustomerUseCase {

    private final CustomerPort customerPort;

    @Override
    public Customer updateCustomer(Customer customer) {

        if (customer == null || customer.getId() == null) {
            throw new BusinessException("Se requiere el id del cliente a actualizar");
        }

        // RN: el cliente debe existir.
        Customer existing = customerPort.findById(customer.getId())
                .orElseThrow(() ->
                    new BusinessException("No existe un cliente con id " + customer.getId()));

        // RN-01: la identificación es inmutable.
        if (customer.getIdentificationNumber() != null
                && !customer.getIdentificationNumber().equals(existing.getIdentificationNumber())) {
            throw new BusinessException(
                "El número de identificación del cliente no puede ser modificado");
        }

        // Solo se permite modificar email/phone/address/name (y dateOfBirth queda fuera,
        // se asume inmutable salvo correcciones de DBA).
        if (customer.getName() != null && !customer.getName().trim().isEmpty()) {
            existing.setName(customer.getName().trim());
        }

        if (customer.getEmail() != null) {
            String normalized = customer.getEmail().trim();
            if (!normalized.contains("@") || normalized.lastIndexOf('.') < normalized.indexOf('@')) {
                throw new BusinessException("El correo electrónico no tiene un formato válido");
            }
            existing.setEmail(normalized.toLowerCase());
        }

        if (customer.getPhone() != null) {
            String normalized = customer.getPhone().trim();
            if (normalized.length() < 7 || normalized.length() > 15
                    || !normalized.matches("\\d+")) {
                throw new BusinessException(
                    "El número de teléfono debe contener entre 7 y 15 dígitos");
            }
            existing.setPhone(normalized);
        }

        if (customer.getAddress() != null && !customer.getAddress().trim().isEmpty()) {
            existing.setAddress(customer.getAddress().trim());
        }

        if (customer.getCustomerStatus() != null) {
            existing.setCustomerStatus(customer.getCustomerStatus());
        }

        return customerPort.update(existing);
    }
}
