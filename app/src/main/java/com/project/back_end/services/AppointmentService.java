package com.project.back_end.services;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Business logic for booking, updating, cancelling and retrieving appointments.
 */
@org.springframework.stereotype.Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final TokenService tokenService;
    private final Service service;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              PatientRepository patientRepository,
                              DoctorRepository doctorRepository,
                              TokenService tokenService,
                              Service service) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.tokenService = tokenService;
        this.service = service;
    }

    /**
     * Books a new appointment.
     *
     * @return 1 if the appointment was saved, 0 if an error occurred
     */
    @Transactional
    public int bookAppointment(Appointment appointment) {
        try {
            appointmentRepository.save(appointment);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Updates an existing appointment after checking that it exists, that it
     * belongs to the same patient, and that the doctor is available at the new time.
     */
    @Transactional
    public ResponseEntity<Map<String, String>> updateAppointment(Appointment appointment) {
        Map<String, String> response = new HashMap<>();

        if (appointment.getId() == null) {
            response.put("message", "Appointment ID is required");
            return ResponseEntity.badRequest().body(response);
        }

        Optional<Appointment> existingOpt = appointmentRepository.findById(appointment.getId());
        if (existingOpt.isEmpty()) {
            response.put("message", "Appointment not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Appointment existing = existingOpt.get();
        Long existingPatientId = existing.getPatient() != null ? existing.getPatient().getId() : null;
        Long requestPatientId = appointment.getPatient() != null ? appointment.getPatient().getId() : null;
        if (existingPatientId == null || !existingPatientId.equals(requestPatientId)) {
            response.put("message", "Patient ID does not match the original appointment");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        int validation = service.validateAppointment(appointment);
        if (validation == -1) {
            response.put("message", "Invalid doctor ID");
            return ResponseEntity.badRequest().body(response);
        }
        if (validation == 0) {
            response.put("message", "Appointment already booked for the given time or doctor not available");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        try {
            appointmentRepository.save(appointment);
            response.put("message", "Appointment updated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Error updating appointment: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Cancels (deletes) an appointment. Only the patient who booked it may cancel it.
     */
    @Transactional
    public ResponseEntity<Map<String, String>> cancelAppointment(long id, String token) {
        Map<String, String> response = new HashMap<>();

        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (appointmentOpt.isEmpty()) {
            response.put("message", "Appointment not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        Appointment appointment = appointmentOpt.get();

        String email = tokenService.extractEmail(token);
        Patient patient = patientRepository.findByEmail(email);
        if (patient == null
                || appointment.getPatient() == null
                || !patient.getId().equals(appointment.getPatient().getId())) {
            response.put("message", "You are not authorized to cancel this appointment");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        try {
            appointmentRepository.delete(appointment);
            response.put("message", "Appointment cancelled successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Error cancelling appointment: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Retrieves the logged-in doctor's appointments for a given date,
     * optionally filtered by a partial patient name.
     *
     * @param pname patient name filter; ignored if null, blank or the string "null"
     * @param date  the day to fetch appointments for
     * @param token the doctor's JWT, used to identify the doctor
     * @return a map with key "appointments" holding a list of AppointmentDTO
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getAppointment(String pname, LocalDate date, String token) {
        Map<String, Object> result = new HashMap<>();

        String email = tokenService.extractEmail(token);
        Doctor doctor = doctorRepository.findByEmail(email);
        if (doctor == null) {
            result.put("appointments", List.of());
            result.put("message", "Doctor not found");
            return result;
        }

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);

        List<Appointment> appointments;
        if (pname != null && !pname.isBlank() && !"null".equalsIgnoreCase(pname)) {
            appointments = appointmentRepository
                    .findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween(
                            doctor.getId(), pname, start, end);
        } else {
            appointments = appointmentRepository
                    .findByDoctorIdAndAppointmentTimeBetween(doctor.getId(), start, end);
        }

        List<AppointmentDTO> dtos = appointments.stream()
                .map(this::toDTO)
                .toList();

        result.put("appointments", dtos);
        return result;
    }

    /**
     * Changes the status of an appointment (e.g. 0 = Scheduled, 1 = Completed).
     */
    @Transactional
    public void changeStatus(long id, int status) {
        appointmentRepository.updateStatus(status, id);
    }

    private AppointmentDTO toDTO(Appointment a) {
        Doctor d = a.getDoctor();
        Patient p = a.getPatient();
        return new AppointmentDTO(
                a.getId(),
                d != null ? d.getId() : null,
                d != null ? d.getName() : null,
                p != null ? p.getId() : null,
                p != null ? p.getName() : null,
                p != null ? p.getEmail() : null,
                p != null ? p.getPhone() : null,
                p != null ? p.getAddress() : null,
                a.getAppointmentTime(),
                a.getStatus()
        );
    }
}
