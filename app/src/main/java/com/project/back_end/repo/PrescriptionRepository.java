package com.project.back_end.repo;

import com.project.back_end.models.Prescription;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for the Prescription document stored in MongoDB.
 * Extends MongoRepository to inherit CRUD, pagination and sorting operations.
 */
@Repository
public interface PrescriptionRepository extends MongoRepository<Prescription, String> {

    /**
     * Retrieves all prescriptions associated with a specific appointment.
     */
    List<Prescription> findByAppointmentId(Long appointmentId);
}
