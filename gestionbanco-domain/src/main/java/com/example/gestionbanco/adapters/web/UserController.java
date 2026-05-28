package com.example.gestionbanco.adapters.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.in.user.CreateUserUseCase;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final CreateUserUseCase createUser;

    public UserController(CreateUserUseCase createUser) {
        this.createUser = createUser;
    }

    @PostMapping
    public ResponseEntity<User> create(@RequestBody User user, @RequestParam String password) {
        User saved = createUser.createUser(user, password);
        return ResponseEntity.ok(saved);
    }
}
