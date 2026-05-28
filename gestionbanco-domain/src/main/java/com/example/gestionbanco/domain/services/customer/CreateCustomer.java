package com.example.gestionbanco.domain.services.customer;

import java.time.LocalDate;
import java.time.Period;

import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.enums.CustomerStatus;
import com.example.gestionbanco.domain.models.person.BusinessCustomer;
import com.example.gestionbanco.domain.models.person.Customer;
import com.example.gestionbanco.domain.models.person.IndividualCustomer;
import com.example.gestionbanco.domain.ports.in.customer.CreateCustomerUseCase;
import com.example.gestionbanco.domain.ports.out.CustomerPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de creación de Cliente (Customer).
 *
 * Aplica todas las reglas de negocio derivadas del documento:
 *  - RN-01:    DNI/Cédula/NIT único.
 *  - RN-AD01:  email obligatorio y con formato válido (contiene "@" y dominio).
 *  - RN-AD02:  teléfono obligatorio, 7-15 dígitos numéricos.
 *  - RN-AD03:  persona natural debe ser mayor de edad (>= 18 años).
 *  - RN-AD04:  empresa debe tener representante legal asociado.
 *  - Reglas generales: nombre y dirección obligatorios.
 *
 * Al final normaliza (trim) y deja el cliente en estado ACTIVE con
 * la fecha de registro actual si no fueron provistos.
 */
@Service
@RequiredArgsConstructor
public class CreateCustomer implements CreateCustomerUseCase {

    private final CustomerPort customerPort;

    @Override
    public Customer createCustomer(Customer customer) {

        // Validación general de entrada.
        if (customer == null) {
            throw new BusinessException("El cliente no puede ser null");
        }

        // Regla general del cliente: el nombre es obligatorio.
        validateName(customer);

        // RN-01: identificación obligatoria.
        validateIdentification(customer.getIdentificationNumber());

        // RN-01: no debe existir previamente otro cliente con la misma identificación.
        validateUniqueIdentification(customer.getIdentificationNumber().trim());

        // RN-AD01: correo electrónico obligatorio y con formato válido.
        validateEmail(customer.getEmail());

        // RN-AD02: teléfono obligatorio, 7-15 dígitos.
        validatePhone(customer.getPhone());

        // Regla general: dirección obligatoria.
        validateAddress(customer);

        // RN-AD03: si es persona natural, debe ser mayor de edad.
        validateAdultCustomer(customer);

        // RN-AD04: si es empresa, debe tener representante legal.
        validateBusinessCustomer(customer);

        // Normalización de datos antes de guardar.
        customer.setName(customer.getName().trim());
        customer.setIdentificationNumber(customer.getIdentificationNumber().trim());
        customer.setEmail(customer.getEmail().trim().toLowerCase());
        customer.setPhone(customer.getPhone().trim());
        customer.setAddress(customer.getAddress().trim());

        // Fecha de registro por defecto: hoy.
        if (customer.getRegistrationDate() == null) {
            customer.setRegistrationDate(LocalDate.now());
        }

        // Estado por defecto: ACTIVE.
        if (customer.getCustomerStatus() == null) {
            customer.setCustomerStatus(CustomerStatus.ACTIVE);
        }

        return customerPort.save(customer);
    }

    // -------------------------------------------------------------------------
    // Validaciones privadas
    // -------------------------------------------------------------------------

    private void validateName(Customer customer) {
        if (customer.getName() == null || customer.getName().trim().isEmpty()) {
            throw new BusinessException("El nombre del cliente es obligatorio");
        }
    }

    private void validateIdentification(String identificationNumber) {
        if (identificationNumber == null || identificationNumber.trim().isEmpty()) {
            throw new BusinessException("El número de identificación es obligatorio");
        }
    }

    private void validateUniqueIdentification(String identificationNumber) {
        Customer existingCustomer = customerPort.findByIdentificationNumber(identificationNumber);
        if (existingCustomer != null) {
            throw new BusinessException("Ya existe un cliente con ese número de identificación");
        }
    }

    private void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new BusinessException("El correo electrónico es obligatorio");
        }
        String normalized = email.trim();
        // Debe contener "@" y un punto en el dominio (después del "@").
        if (!normalized.contains("@") || normalized.lastIndexOf('.') < normalized.indexOf('@')) {
            throw new BusinessException("El correo electrónico no tiene un formato válido");
        }
    }

    private void validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new BusinessException("El número de teléfono es obligatorio");
        }
        String normalized = phone.trim();
        if (normalized.length() < 7 || normalized.length() > 15) {
            throw new BusinessException("El número de teléfono debe tener entre 7 y 15 caracteres");
        }
        if (!normalized.matches("\\d+")) {
            throw new BusinessException("El número de teléfono solo debe contener dígitos");
        }
    }

    private void validateAddress(Customer customer) {
        if (customer.getAddress() == null || customer.getAddress().trim().isEmpty()) {
            throw new BusinessException("La dirección del cliente es obligatoria");
        }
    }

    private void validateAdultCustomer(Customer customer) {
        if (customer instanceof IndividualCustomer individualCustomer) {
            LocalDate birthDate = individualCustomer.getDateOfBirth();
            if (birthDate == null) {
                throw new BusinessException(
                    "La fecha de nacimiento es obligatoria para cliente persona natural");
            }
            int age = Period.between(birthDate, LocalDate.now()).getYears();
            if (age < 18) {
                throw new BusinessException(
                    "El cliente persona natural debe ser mayor de edad");
            }
        }
    }

    private void validateBusinessCustomer(Customer customer) {
        if (customer instanceof BusinessCustomer businessCustomer) {
            if (businessCustomer.getLegalRepresentative() == null
                    || businessCustomer.getLegalRepresentative().trim().isEmpty()) {
                throw new BusinessException(
                    "El cliente empresa debe tener un representante legal asociado");
            }
            if (businessCustomer.getLegalName() == null
                    || businessCustomer.getLegalName().trim().isEmpty()) {
                throw new BusinessException(
                    "La razón social es obligatoria para cliente empresa");
            }
        }
    }
}
