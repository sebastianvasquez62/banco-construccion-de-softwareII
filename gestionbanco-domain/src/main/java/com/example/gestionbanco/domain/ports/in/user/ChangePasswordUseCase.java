package com.example.gestionbanco.domain.ports.in.user;


/**
 * Caso de uso: cambio de contraseña de un User.
 */
public interface ChangePasswordUseCase {

    void changePassword(Long idUser, String oldPassword, String newPassword);
}
