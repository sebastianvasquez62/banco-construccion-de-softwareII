package com.example.gestionbanco.domain.models.user;

import java.time.LocalDate;

import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.models.enums.UserStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Usuario del sistema.
 *
 * Toda persona que se autentica en el aplicativo es un User, sin importar su rol:
 *   - Cliente Persona Natural / Cliente Empresa (también son clientes en la entidad Customer)
 *   - Empleado de Ventanilla / Comercial
 *   - Empleado de Empresa / Supervisor de Empresa
 *   - Analista Interno del Banco
 *
 * El campo relatedEntityId enlaza al User con la entidad Customer correspondiente
 * (mediante el identificationNumber del Customer). Es obligatorio para los roles
 * de cliente y empleado de empresa; opcional para Analista Interno o empleados de banco.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_user")
    private Long idUser;

    /**
     * Identificador de la entidad Cliente (Persona Natural o Empresa) asociada.
     * Obligatorio para roles de cliente y de empresa; opcional para roles internos.
     */
    @Column(name = "related_entity_id", length = 20)
    private String relatedEntityId;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    /**
     * RN-UR02: Único globalmente entre usuarios.
     */
    @Column(name = "identification_number", nullable = false, unique = true, length = 20)
    private String identificationNumber;

    @Column(nullable = false, length = 100)
    private String email;

    @Column(nullable = false, length = 15)
    private String phone;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(nullable = false, length = 200)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(name = "system_role", nullable = false, length = 50)
    private SystemRole systemRole;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_status", nullable = false, length = 15)
    private UserStatus userStatus;

    /**
     * Nombre de usuario para login. Único.
     */
    @Column(name = "user_name", nullable = false, unique = true, length = 50)
    private String userName;

    /**
     * Contraseña hasheada (NUNCA almacenar en texto plano).
     */
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;
}
