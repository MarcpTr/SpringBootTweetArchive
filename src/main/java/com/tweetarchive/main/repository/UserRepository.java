package com.tweetarchive.main.repository;

import com.tweetarchive.main.model.User;
import com.tweetarchive.main.model.enums.Role;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    java.util.List<User> findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String username, String email);
                boolean existsByRole(Role roleAdmin);


}