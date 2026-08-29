package com.adityaraj.distributed_lovable.account_service.repository;

import com.adityaraj.distributed_lovable.account_service.entity.AppUser;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.nio.channels.FileChannel;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);
    boolean existsByUsername(@Email @NotBlank String username);
    Optional<AppUser> findByUsernameIgnoreCase(String username);
}