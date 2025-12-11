package com.team26.project.repository;

import com.team26.project.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository interface for managing {@link User} entities.
 * 
 * extends {@link JpaRepository} to provide standard CRUD operations
 * and custom query methods for users
 * 
 */

public interface UserRepository extends JpaRepository <User, Long>{


    /**
     * Finds a user by their email address
     * 
     * @param email the email of the user
     * @return
     */
    Optional<User> findByEmail(String email);

}
