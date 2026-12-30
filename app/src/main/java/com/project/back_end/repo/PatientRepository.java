package com.project.back_end.repo;

import com.project.back_end.models.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for the Patient entity.
 * Extends JpaRepository to inherit CRUD, pagination and sorting operations.
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    /**
     * Finds a Patient by their email address.
     *
     * @return the matching Patient, or null if none is found
     */
    Patient findByEmail(String email);

    /**
     * Finds a Patient by either their email address or phone number.
     *
     * @return the matching Patient, or null if none is found
     */
    Patient findByEmailOrPhone(String email, String phone);
}
