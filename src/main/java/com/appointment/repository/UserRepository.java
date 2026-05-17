package com.appointment.repository;

import com.appointment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Checks if email is already registered
    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);
}
