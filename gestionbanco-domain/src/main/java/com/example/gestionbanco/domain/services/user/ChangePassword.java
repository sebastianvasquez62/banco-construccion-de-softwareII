package com.example.gestionbanco.domain.services.user;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.models.enums.UserStatus;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;
import com.example.gestionbanco.domain.ports.in.user.ChangePasswordUseCase;
import com.example.gestionbanco.domain.ports.out.UserPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de cambio de contraseña.
 *
 * Reglas:
 *  - Usuario debe existir y estar ACTIVE.
 *  - Contraseña actual debe verificarse contra el hash almacenado.
 *  - Nueva contraseña: mínimo 8 caracteres y distinta a la anterior.
 *
 * Registra en Bitácora la operación USER_UPDATE (sin guardar las contraseñas).
 */
@Service
@RequiredArgsConstructor
public class ChangePassword implements ChangePasswordUseCase {

    private final UserPort userPort;
    private final RegisterAuditUseCase registerAudit;

    @Override
    public void changePassword(Long idUser, String oldPassword, String newPassword) {

        if (idUser == null) {
            throw new BusinessException("El id del usuario es obligatorio");
        }
        if (oldPassword == null || oldPassword.isEmpty()) {
            throw new BusinessException("La contraseña actual es obligatoria");
        }
        if (newPassword == null || newPassword.length() < 8) {
            throw new BusinessException("La nueva contraseña debe tener al menos 8 caracteres");
        }
        if (oldPassword.equals(newPassword)) {
            throw new BusinessException("La nueva contraseña debe ser distinta a la actual");
        }

        User user = userPort.findById(idUser)
                .orElseThrow(() ->
                    new BusinessException("No existe un usuario con id " + idUser));

        if (user.getUserStatus() != UserStatus.ACTIVE) {
            throw new BusinessException(
                "El usuario no está activo (estado actual: " + user.getUserStatus() + ")");
        }

        if (!BCrypt.checkpw(oldPassword, user.getPasswordHash())) {
            throw new BusinessException("La contraseña actual es incorrecta");
        }

        user.setPasswordHash(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        userPort.update(user);

        // Bitácora: cambio de contraseña (sin guardar las contraseñas).
        Map<String, Object> detail = new HashMap<>();
        detail.put("action", "PASSWORD_CHANGED");
        registerAudit.register(
                OperationType.USER_UPDATE,
                user.getIdUser(),
                user.getSystemRole(),
                String.valueOf(user.getIdUser()),
                detail);
    }
}
