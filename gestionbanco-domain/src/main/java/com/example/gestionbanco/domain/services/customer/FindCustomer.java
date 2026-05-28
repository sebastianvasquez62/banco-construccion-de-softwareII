package com.example.gestionbanco.domain.services.customer;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.person.Customer;
import com.example.gestionbanco.domain.ports.in.customer.FindCustomerUseCase;
import com.example.gestionbanco.domain.ports.out.CustomerPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de consulta de Cliente (Customer).
 *
 * No tiene reglas de negocio destructivas, pero valida la existencia
 * y lanza BusinessException si no se encuentra el cliente solicitado.
 */
@Service
@RequiredArgsConstructor
public class FindCustomer implements FindCustomerUseCase {

    private final CustomerPort customerPort;

    @Override
    public Customer findById(Long id) {
        if (id == null) {
            throw new BusinessException("El id del cliente es obligatorio");
        }
        return customerPort.findById(id)
                .orElseThrow(() ->
                    new BusinessException("No existe un cliente con id " + id));
    }

    @Override
    public Customer findByIdentificationNumber(String identificationNumber) {
        if (identificationNumber == null || identificationNumber.trim().isEmpty()) {
            throw new BusinessException("El número de identificación es obligatorio");
        }
        Customer customer = customerPort.findByIdentificationNumber(identificationNumber.trim());
        if (customer == null) {
            throw new BusinessException(
                "No existe un cliente con la identificación " + identificationNumber);
        }
        return customer;
    }

    @Override
    public List<Customer> findAll() {
        return customerPort.findAll();
    }
}
