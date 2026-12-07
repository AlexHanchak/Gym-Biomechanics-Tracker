package com.bro.gym.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final GymUserRepository gymUserRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GymUser createUser(@Valid @RequestBody GymUser user) {
        return gymUserRepository.save(user);
    }

    @GetMapping
    public List<GymUser> listUsers() {
        return gymUserRepository.findAll();
    }

    @GetMapping("/{userId}")
    public GymUser getUser(@PathVariable Long userId) {
        return gymUserRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("GymUser not found: " + userId));
    }
}