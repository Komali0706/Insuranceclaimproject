
package com.klu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.klu.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    // Find a user by email
    User findByEmail(String email);

    // Check whether an email already exists
    boolean existsByEmail(String email);
}
