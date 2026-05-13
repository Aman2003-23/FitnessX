package com.fitness.UserService.repository;

import com.fitness.UserService.model.User;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    boolean existsByEmail(@NotBlank(message="Email is required") @NotBlank(message="Invalid email format") String email);

    Boolean existsByKeycloakId(String keycloakId);

  //  Boolean existsByUserId(String userId);

    User findByEmail(@NotBlank(message="Email is required") @NotBlank(message="Invalid email format") String email);
}
