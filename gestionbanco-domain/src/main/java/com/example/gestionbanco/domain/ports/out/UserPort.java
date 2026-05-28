package com.example.gestionbanco.domain.ports.out;

import java.util.List;
import java.util.Optional;

import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.models.enums.UserStatus;
import com.example.gestionbanco.domain.models.user.User;

/**
 * Puerto de salida para persistencia de User (Usuario del Sistema).
 */
public interface UserPort {

    User save(User user);

    User update(User user);

    Optional<User> findById(Long idUser);

    Optional<User> findByUserName(String userName);

    Optional<User> findByEmail(String email);

    /**
     * Para validar unicidad global (RN-UR02).
     */
    Optional<User> findByIdentificationNumber(String identificationNumber);

    List<User> findBySystemRole(SystemRole role);

    List<User> findByUserStatus(UserStatus status);

    /**
     * Devuelve todos los usuarios asociados a un Customer dado
     * (mediante el campo relatedEntityId).
     */
    List<User> findByRelatedEntityId(String relatedEntityId);

    List<User> findAll();

    void deleteById(Long idUser);
}
