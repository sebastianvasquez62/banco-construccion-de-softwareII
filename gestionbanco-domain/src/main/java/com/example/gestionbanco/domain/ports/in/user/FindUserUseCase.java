package com.example.gestionbanco.domain.ports.in.user;

import java.util.List;
import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.models.user.User;

/**
 * Caso de uso: consultas de User.
 */
public interface FindUserUseCase {

    User findById(Long idUser);

    User findByUserName(String userName);

    List<User> findBySystemRole(SystemRole role);

    List<User> findAll();
}
