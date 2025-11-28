package com.team26.project.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.team26.project.domain.User;
import com.team26.project.enums.UserRoles;

/**
 * Repository interface for managing {@link User} entities.
 * 
 * extends {@link JpaRepository} to provide standard CRUD operations
 * and custom query methods for users
 * 
 */

public interface UserRepository extends JpaRepository <User, Long>{
    /**
     * Finds all users with the specified role.
     * 
     * @param role the user role to filter by
     * @return a list of users with the given role
     */
    List<User> findByRole(UserRoles role);

    /**
     * Finds a user by their email address
     * 
     * @param email the email of the user
     * @return
     */
    Optional<User> findByEmail(String email);
}
