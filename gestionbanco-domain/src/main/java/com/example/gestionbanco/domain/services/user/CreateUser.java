package com.example.gestionbanco.domain.services.user;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.models.enums.UserStatus;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;
import com.example.gestionbanco.domain.ports.in.user.CreateUserUseCase;
import com.example.gestionbanco.domain.ports.out.UserPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de creación de Usuario del Sistema.
 *
 * Reglas de negocio:
 *  - RN-UR01: Estado inicial = ACTIVE.
 *  - RN-UR02: identificationNumber único globalmente.
 *  - RN-UR03: userName único globalmente.
 *  - RN-UR04: email obligatorio y con formato válido.
 *  - RN-UR05: contraseña en texto plano debe tener mínimo 8 caracteres.
 *             Se almacena hasheada con BCrypt; NUNCA en texto plano.
 *  - RN-UR06: rol obligatorio. Si es de cliente o empresa, relatedEntityId
 *             debe estar presente.
 *  - Reglas generales: nombre, teléfono (7-15 dígitos), dirección obligatorios.
 *
 * Registra en la Bitácora con operación USER_REGISTRATION.
 */
@Service
@RequiredArgsConstructor
public class CreateUser implements CreateUserUseCase {

    private final UserPort userPort;
    private final RegisterAuditUseCase registerAudit;

    @Override
    public User createUser(User user, String plainPassword) {

        // Validación de entrada
        if (user == null) {
            throw new BusinessException("El usuario no puede ser null");
        }

        validateFullName(user);
        validateIdentification(user.getIdentificationNumber());
        validateUserName(user.getUserName());
        validateEmail(user.getEmail());
        validatePhone(user.getPhone());
        validateAddress(user);
        validateRole(user);
        validatePassword(plainPassword);

        // Unicidad por identificación.
        if (userPort.findByIdentificationNumber(user.getIdentificationNumber().trim()).isPresent()) {
            throw new BusinessException(
                "Ya existe un usuario con ese número de identificación");
        }

        // Unicidad por userName.
        if (userPort.findByUserName(user.getUserName().trim()).isPresent()) {
            throw new BusinessException("Ya existe un usuario con ese userName");
        }

        // Unicidad por email.
        if (userPort.findByEmail(user.getEmail().trim().toLowerCase()).isPresent()) {
            throw new BusinessException("Ya existe un usuario con ese correo electrónico");
        }

        // Normalización
        user.setFullName(user.getFullName().trim());
        user.setIdentificationNumber(user.getIdentificationNumber().trim());
        user.setUserName(user.getUserName().trim());
        user.setEmail(user.getEmail().trim().toLowerCase());
        user.setPhone(user.getPhone().trim());
        user.setAddress(user.getAddress().trim());

        // Hash de contraseña con BCrypt (factor por defecto = 10).
        user.setPasswordHash(BCrypt.hashpw(plainPassword, BCrypt.gensalt()));

        // Estado por defecto: ACTIVE.
        if (user.getUserStatus() == null) {
            user.setUserStatus(UserStatus.ACTIVE);
        }

        User saved = userPort.save(user);

        // Bitácora: USER_REGISTRATION.
        Map<String, Object> detail = new HashMap<>();
        detail.put("userName", saved.getUserName());
        detail.put("role", saved.getSystemRole().name());
        detail.put("status", saved.getUserStatus().name());
        registerAudit.register(
                OperationType.USER_REGISTRATION,
                saved.getIdUser(),
                saved.getSystemRole(),
                String.valueOf(saved.getIdUser()),
                detail);

        return saved;
    }

    // -------------------------------------------------------------------------
    // Validaciones privadas
    // -------------------------------------------------------------------------

    private void validateFullName(User user) {
        if (user.getFullName() == null || user.getFullName().trim().isEmpty()) {
            throw new BusinessException("El nombre completo es obligatorio");
        }
    }

    private void validateIdentification(String identificationNumber) {
        if (identificationNumber == null || identificationNumber.trim().isEmpty()) {
            throw new BusinessException("El número de identificación es obligatorio");
        }
        if (identificationNumber.trim().length() > 20) {
            throw new BusinessException("El número de identificación supera los 20 caracteres");
        }
    }

    private void validateUserName(String userName) {
        if (userName == null || userName.trim().isEmpty()) {
            throw new BusinessException("El userName es obligatorio");
        }
    }

    private void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new BusinessException("El correo electrónico es obligatorio");
        }
        String normalized = email.trim();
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
            throw new BusinessException("El teléfono debe tener entre 7 y 15 caracteres");
        }
        if (!normalized.matches("\\d+")) {
            throw new BusinessException("El teléfono solo debe contener dígitos");
        }
    }

    private void validateAddress(User user) {
        if (user.getAddress() == null || user.getAddress().trim().isEmpty()) {
            throw new BusinessException("La dirección es obligatoria");
        }
    }

    private void validateRole(User user) {
        if (user.getSystemRole() == null) {
            throw new BusinessException("El rol del sistema es obligatorio");
        }
        // Para clientes y empleados de empresa, se requiere relatedEntityId.
        SystemRole role = user.getSystemRole();
        boolean requiresRelated =
                role == SystemRole.INDIVIDUAL_CUSTOMER
                || role == SystemRole.BUSINESS_CUSTOMER
                || role == SystemRole.BUSINESS_EMPLOYEE
                || role == SystemRole.BUSINESS_SUPERVISOR;
        if (requiresRelated && (user.getRelatedEntityId() == null
                || user.getRelatedEntityId().trim().isEmpty())) {
            throw new BusinessException(
                "El usuario con rol " + role + " requiere relatedEntityId");
        }
    }

    private void validatePassword(String plainPassword) {
        if (plainPassword == null || plainPassword.length() < 8) {
            throw new BusinessException("La contraseña debe tener al menos 8 caracteres");
        }
    }
}
