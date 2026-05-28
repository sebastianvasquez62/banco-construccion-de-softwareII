package com.example.gestionbanco.domain.models.person;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cliente Persona Natural.
 *
 * Hereda de Customer e incluye la fecha de nacimiento.
 * RN-AD03: Debe ser mayor de edad (al menos 18 años) al momento del registro.
 */
@Entity
@DiscriminatorValue("INDIVIDUAL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IndividualCustomer extends Customer {

    /**
     * Fecha de nacimiento. Obligatorio para persona natural.
     * RN-AD03: La diferencia con la fecha actual debe ser >= 18 años.
     */
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;
}
