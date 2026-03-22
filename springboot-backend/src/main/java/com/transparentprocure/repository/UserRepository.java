package com.transparentprocure.repository;

import com.transparentprocure.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    Optional<User> findByPreferredUsername(String preferredUsername);
    
    long countByIsActiveTrue();
    
    long countByIsVerifiedTrue();
}
