package com.neighborhood.dynamic_safety_platform.repository;

import com.neighborhood.dynamic_safety_platform.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
}