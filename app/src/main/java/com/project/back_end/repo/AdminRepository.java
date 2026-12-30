package com.project.back_end.repo;

import com.project.back_end.models.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for the Admin entity.
 * Extends JpaRepository to inherit CRUD, pagination and sorting operations.
 */
@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {

    /**
     * Finds an Admin by their username.
     *
     * @param username the admin's username
     * @return the matching Admin, or null if none is found
     */
    Admin findByUsername(String username);
}
