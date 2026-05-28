package com.example.gestionbanco.domain.ports.in.user;

import com.example.gestionbanco.domain.models.user.User;

/**
 * Caso de uso: registrar un nuevo User del sistema.
 */
public interface CreateUserUseCase {

    User createUser(User user, String plainPassword);
}
