package com.example.gestionbanco.domain.services.user;

import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.enums.UserStatus;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.in.user.AuthenticateUserUseCase;
import com.example.gestionbanco.domain.ports.out.UserPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de autenticación de Usuario (login).
 *
 * Reglas de negocio:
 *  - RN-UR07: solo permite autenticar usuarios en estado ACTIVE.
 *  - RN-UR08: la contraseña en texto plano se compara contra el hash almacenado
 *             usando BCrypt.checkpw (constant-time).
 *  - Mensaje genérico si falla: no se distingue "usuario no existe" vs
 *             "contraseña incorrecta", para no filtrar información.
 *
 * Devuelve el User si las credenciales son válidas. La generación del token JWT
 * o de la sesión se hace en la capa de application/security (fuera del dominio).
 */
@Service
@RequiredArgsConstructor
public class AuthenticateUser implements AuthenticateUserUseCase {

    private final UserPort userPort;

    @Override
    public User authenticate(String userName, String plainPassword) {

        if (userName == null || userName.trim().isEmpty()) {
            throw new BusinessException("El userName es obligatorio");
        }
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new BusinessException("La contraseña es obligatoria");
        }

        User user = userPort.findByUserName(userName.trim())
                .orElseThrow(() ->
                    new BusinessException("Usuario o contraseña incorrectos"));

        // RN-UR07: solo ACTIVE puede operar.
        if (user.getUserStatus() != UserStatus.ACTIVE) {
            throw new BusinessException(
                "El usuario no está activo (estado actual: " + user.getUserStatus() + ")");
        }

        // RN-UR08: comparación segura del hash.
        if (!BCrypt.checkpw(plainPassword, user.getPasswordHash())) {
            throw new BusinessException("Usuario o contraseña incorrectos");
        }

        return user;
    }
}
