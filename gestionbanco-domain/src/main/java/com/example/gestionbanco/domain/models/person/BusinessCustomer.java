package com.example.gestionbanco.domain.models.person;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cliente Empresa.
 *
 * Hereda de Customer y agrega los datos corporativos:
 *  - legalName        : Razón Social.
 *  - tradeName        : Nombre comercial (opcional).
 *  - legalRepresentative : número de identificación (DNI) del representante legal,
 *                          que debe ser una persona natural ya registrada en el sistema.
 *
 * Nota: el campo identificationNumber heredado de Customer corresponde al NIT.
 */
@Entity
@DiscriminatorValue("BUSINESS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BusinessCustomer extends Customer {

    /**
     * Razón Social. Obligatorio.
     */
    @Column(name = "legal_name", length = 150)
    private String legalName;

    /**
     * Nombre comercial. Opcional.
     */
    @Column(name = "trade_name", length = 150)
    private String tradeName;

    /**
     * Identificación (DNI/Cédula) del representante legal.
     * Validación: debe existir como IndividualCustomer ACTIVE.
     */
    @Column(name = "legal_representative", length = 20)
    private String legalRepresentative;
}
