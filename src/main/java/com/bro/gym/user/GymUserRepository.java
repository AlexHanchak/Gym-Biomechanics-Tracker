package com.bro.gym.user;

import org.springframework.data.jpa.repository.JpaRepository;

public interface GymUserRepository extends JpaRepository<GymUser, Long> {
}