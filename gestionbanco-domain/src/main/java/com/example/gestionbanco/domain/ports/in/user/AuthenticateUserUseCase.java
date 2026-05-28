package com.example.gestionbanco.domain.ports.in.user;

import com.example.gestionbanco.domain.models.user.User;

/**
 * Caso de uso: autenticar (login) un User.
 * RN-UR01: solo permite usuarios ACTIVE.
 */
public interface AuthenticateUserUseCase {

    User authenticate(String userName, String plainPassword);
}
