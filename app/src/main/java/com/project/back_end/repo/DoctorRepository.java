package com.project.back_end.repo;

import com.project.back_end.models.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for the Doctor entity.
 * Extends JpaRepository to inherit CRUD, pagination and sorting operations.
 */
@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    /**
     * Finds a Doctor by their email address.
     *
     * @return the matching Doctor, or null if none is found
     */
    Doctor findByEmail(String email);

    /**
     * Finds Doctors whose name contains the given string (case-sensitive).
     */
    @Query("SELECT d FROM Doctor d WHERE d.name LIKE CONCAT('%', :name, '%')")
    List<Doctor> findByNameLike(@Param("name") String name);

    /**
     * Finds Doctors whose name contains the given string and whose specialty
     * matches exactly, both case-insensitive.
     */
    @Query("SELECT d FROM Doctor d " +
            "WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
            "AND LOWER(d.specialty) = LOWER(:specialty)")
    List<Doctor> findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(@Param("name") String name,
                                                                      @Param("specialty") String specialty);

    /**
     * Finds Doctors with the given specialty, ignoring case.
     */
    List<Doctor> findBySpecialtyIgnoreCase(String specialty);
}
