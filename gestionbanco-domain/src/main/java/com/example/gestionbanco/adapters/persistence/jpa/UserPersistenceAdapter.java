package com.example.gestionbanco.adapters.persistence.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.models.enums.UserStatus;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.out.UserPort;

@Component
public class UserPersistenceAdapter implements UserPort {

    private final UserJpaRepository repo;

    public UserPersistenceAdapter(UserJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public User save(User user) {
        return repo.save(user);
    }

    @Override
    public User update(User user) {
        return repo.save(user);
    }

    @Override
    public Optional<User> findById(Long idUser) {
        return repo.findById(idUser);
    }

    @Override
    public Optional<User> findByUserName(String userName) {
        return repo.findByUserName(userName);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repo.findByEmail(email);
    }

    @Override
    public Optional<User> findByIdentificationNumber(String identificationNumber) {
        return repo.findByIdentificationNumber(identificationNumber);
    }

    @Override
    public List<User> findBySystemRole(SystemRole role) {
        return repo.findAll().stream().filter(u -> u.getSystemRole() == role).toList();
    }

    @Override
    public List<User> findByUserStatus(UserStatus status) {
        return repo.findAll().stream().filter(u -> u.getUserStatus() == status).toList();
    }

    @Override
    public List<User> findByRelatedEntityId(String relatedEntityId) {
        return repo.findAll().stream().filter(u -> relatedEntityId.equals(u.getRelatedEntityId())).toList();
    }

    @Override
    public List<User> findAll() {
        return repo.findAll();
    }

    @Override
    public void deleteById(Long idUser) {
        repo.deleteById(idUser);
    }
}
