package com.example.ewallet.controller;

import com.example.ewallet.model.User;
import com.example.ewallet.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody User u) {
        if (u.getUsername() == null || u.getUsername().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", "username required"
            ));
        }
        u.setBalance(u.getBalance() == null ? java.math.BigDecimal.ZERO : u.getBalance());
        User saved = userRepository.save(u);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<?> getBalance(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(user -> ResponseEntity.ok(Map.of(
                        "status", "success",
                        "userId", user.getId(),
                        "balance", user.getBalance()
                )))
                .orElse(ResponseEntity.badRequest().body(Map.of(
                        "status", "error",
                        "message", "User not found"
                )));
    }
}
