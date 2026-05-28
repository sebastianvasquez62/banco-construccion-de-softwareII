package com.example.gestionbanco.domain.services.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.HashMap;

import org.junit.jupiter.api.Test;

import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.ports.out.UserPort;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;

public class CreateUserTest {

    @Test
    void createUser_success() {
        UserPort userPort = mock(UserPort.class);
        RegisterAuditUseCase audit = mock(RegisterAuditUseCase.class);

        CreateUser service = new CreateUser(userPort, audit);

        User u = new User();
        u.setFullName("Test User");
        u.setIdentificationNumber("ID12345");
        u.setUserName("testuser");
        u.setEmail("test@example.com");
        u.setPhone("1234567");
        u.setAddress("Somewhere");
        u.setSystemRole(SystemRole.INDIVIDUAL_CUSTOMER);
        u.setRelatedEntityId("ID12345");

        when(userPort.findByIdentificationNumber("ID12345")).thenReturn(Optional.empty());
        when(userPort.findByUserName("testuser")).thenReturn(Optional.empty());
        when(userPort.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(userPort.save(any(User.class))).thenAnswer(inv -> {
            User arg = inv.getArgument(0);
            arg.setIdUser(1L);
            return arg;
        });

        User saved = service.createUser(u, "password123");

        assertNotNull(saved);
        assertEquals(1L, saved.getIdUser());
        verify(audit, times(1)).register(any(), any(), any(), any(), any());
    }
}
