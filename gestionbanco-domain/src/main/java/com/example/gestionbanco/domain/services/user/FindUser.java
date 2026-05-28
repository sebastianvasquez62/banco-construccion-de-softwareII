package com.example.gestionbanco.domain.services.user;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.in.user.FindUserUseCase;
import com.example.gestionbanco.domain.ports.out.UserPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de consulta de usuarios del sistema.
 */
@Service
@RequiredArgsConstructor
public class FindUser implements FindUserUseCase {

    private final UserPort userPort;

    @Override
    public User findById(Long idUser) {
        if (idUser == null) {
            throw new BusinessException("El id del usuario es obligatorio");
        }
        return userPort.findById(idUser)
                .orElseThrow(() ->
                    new BusinessException("No existe un usuario con id " + idUser));
    }

    @Override
    public User findByUserName(String userName) {
        if (userName == null || userName.trim().isEmpty()) {
            throw new BusinessException("El userName es obligatorio");
        }
        return userPort.findByUserName(userName.trim())
                .orElseThrow(() ->
                    new BusinessException("No existe un usuario con userName " + userName));
    }

    @Override
    public List<User> findBySystemRole(SystemRole role) {
        if (role == null) {
            throw new BusinessException("El rol es obligatorio");
        }
        return userPort.findBySystemRole(role);
    }

    @Override
    public List<User> findAll() {
        return userPort.findAll();
    }
}
