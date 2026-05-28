package com.example.gestionbanco.domain.models.person;

import java.time.LocalDate;

import com.example.gestionbanco.domain.models.enums.CustomerStatus;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cliente del banco (entidad que posee productos como cuentas y préstamos).
 *
 * No confundir con User: User es quien se autentica en el sistema,
 * Customer es la entidad bancaria. Un User puede estar asociado a un Customer
 * mediante el campo relatedEntityId del User.
 *
 * Esta clase es abstracta. Las subclases concretas son:
 *  - IndividualCustomer (Cliente Persona Natural)
 *  - BusinessCustomer   (Cliente Empresa)
 *
 * Estrategia de herencia: SINGLE_TABLE con discriminador customer_type.
 */
@Entity
@Table(name = "customers")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "customer_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public abstract class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre del cliente (para persona natural: nombres y apellidos;
     * para empresa: nombre comercial o razón social).
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * Número de identificación (DNI/Cédula/NIT).
     * RN-01: Debe ser único en todo el aplicativo.
     */
    @Column(name = "identification_number", nullable = false, unique = true, length = 20)
    private String identificationNumber;

    /**
     * Correo de contacto. RN-AD01: obligatorio y con formato válido.
     */
    @Column(nullable = false, length = 100)
    private String email;

    /**
     * Teléfono de contacto. RN-AD02: obligatorio, entre 7 y 15 dígitos.
     */
    @Column(nullable = false, length = 15)
    private String phone;

    /**
     * Dirección de contacto/fiscal. Obligatorio.
     */
    @Column(nullable = false, length = 200)
    private String address;

    /**
     * Fecha en que se registró el cliente en el sistema.
     */
    @Column(name = "registration_date", nullable = false)
    private LocalDate registrationDate;

    /**
     * Estado del cliente. Por defecto ACTIVE al crear.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "customer_status", nullable = false, length = 15)
    private CustomerStatus customerStatus;
}
