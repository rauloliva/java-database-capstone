package com.project.back_end.services;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Business logic for doctors: availability, CRUD, login validation and filtering.
 * Time slots are stored as "HH:mm-HH:mm" strings (e.g. "09:00-10:00").
 */
@Service
public class DoctorService {

    private static final DateTimeFormatter SLOT_TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    public DoctorService(DoctorRepository doctorRepository,
                         AppointmentRepository appointmentRepository,
                         TokenService tokenService) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    /**
     * Returns the doctor's time slots on the given date that are not already booked.
     */
    @Transactional(readOnly = true)
    public List<String> getDoctorAvailability(Long doctorId, LocalDate date) {
        Optional<Doctor> doctorOpt = doctorRepository.findById(doctorId);
        if (doctorOpt.isEmpty()) {
            return new ArrayList<>();
        }
        List<String> allSlots = doctorOpt.get().getAvailableTimes();
        if (allSlots == null) {
            return new ArrayList<>();
        }

        List<Appointment> appointments = appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(
                doctorId, date.atStartOfDay(), date.atTime(LocalTime.MAX));

        Set<String> bookedStartTimes = appointments.stream()
                .map(a -> a.getAppointmentTime().toLocalTime().format(SLOT_TIME_FORMAT))
                .collect(Collectors.toSet());

        return allSlots.stream()
                .filter(slot -> !bookedStartTimes.contains(slotStart(slot)))
                .collect(Collectors.toList());
    }

    /**
     * Saves a new doctor.
     *
     * @return 1 on success, -1 if a doctor with the same email exists, 0 on internal error
     */
    @Transactional
    public int saveDoctor(Doctor doctor) {
        try {
            if (doctorRepository.findByEmail(doctor.getEmail()) != null) {
                return -1;
            }
            doctorRepository.save(doctor);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Updates an existing doctor. Keeps the stored password if none is provided.
     *
     * @return 1 on success, -1 if the doctor does not exist, 0 on internal error
     */
    @Transactional
    public int updateDoctor(Doctor doctor) {
        try {
            if (doctor.getId() == null) {
                return -1;
            }
            Optional<Doctor> existingOpt = doctorRepository.findById(doctor.getId());
            if (existingOpt.isEmpty()) {
                return -1;
            }
            if (doctor.getPassword() == null || doctor.getPassword().isBlank()) {
                doctor.setPassword(existingOpt.get().getPassword());
            }
            doctorRepository.save(doctor);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Returns all doctors, with their available times loaded.
     */
    @Transactional(readOnly = true)
    public List<Doctor> getDoctors() {
        return loadAvailableTimes(doctorRepository.findAll());
    }

    /**
     * Deletes a doctor and all of their appointments.
     *
     * @return 1 on success, -1 if the doctor does not exist, 0 on internal error
     */
    @Transactional
    public int deleteDoctor(long id) {
        try {
            if (!doctorRepository.existsById(id)) {
                return -1;
            }
            appointmentRepository.deleteAllByDoctorId(id);
            doctorRepository.deleteById(id);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Validates a doctor's login credentials and returns a JWT on success.
     */
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, String>> validateDoctor(Login login) {
        Map<String, String> response = new HashMap<>();
        try {
            Doctor doctor = doctorRepository.findByEmail(login.getIdentifier());
            if (doctor == null) {
                response.put("error", "Doctor not found");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            if (!doctor.getPassword().equals(login.getPassword())) {
                response.put("error", "Incorrect password");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            response.put("token", tokenService.generateToken(doctor.getEmail()));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", "Internal server error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Finds doctors by partial name match.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> findDoctorByName(String name) {
        return doctorsResponse(doctorRepository.findByNameLike(name));
    }

    /**
     * Filters doctors by partial name, specialty and AM/PM availability.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorsByNameSpecilityandTime(String name, String specialty, String amOrPm) {
        List<Doctor> doctors = doctorRepository.findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name, specialty);
        return doctorsResponse(filterDoctorByTime(doctors, amOrPm));
    }

    /**
     * Filters doctors by partial name and AM/PM availability.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorByNameAndTime(String name, String amOrPm) {
        List<Doctor> doctors = doctorRepository.findByNameLike(name);
        return doctorsResponse(filterDoctorByTime(doctors, amOrPm));
    }

    /**
     * Filters doctors by partial name and specialty.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorByNameAndSpecility(String name, String specilty) {
        return doctorsResponse(doctorRepository.findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name, specilty));
    }

    /**
     * Filters doctors by specialty and AM/PM availability.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorByTimeAndSpecility(String specilty, String amOrPm) {
        List<Doctor> doctors = doctorRepository.findBySpecialtyIgnoreCase(specilty);
        return doctorsResponse(filterDoctorByTime(doctors, amOrPm));
    }

    /**
     * Filters doctors by specialty.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorBySpecility(String specilty) {
        return doctorsResponse(doctorRepository.findBySpecialtyIgnoreCase(specilty));
    }

    /**
     * Filters all doctors by AM/PM availability.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorsByTime(String amOrPm) {
        return doctorsResponse(filterDoctorByTime(doctorRepository.findAll(), amOrPm));
    }

    /**
     * Keeps only doctors with at least one slot in the requested period.
     * A slot is AM if it starts before 12:00, PM otherwise. Returns the list
     * unchanged if amOrPm is not "AM" or "PM".
     */
    private List<Doctor> filterDoctorByTime(List<Doctor> doctors, String amOrPm) {
        if (amOrPm == null) {
            return doctors;
        }
        boolean wantAm;
        if (amOrPm.equalsIgnoreCase("AM")) {
            wantAm = true;
        } else if (amOrPm.equalsIgnoreCase("PM")) {
            wantAm = false;
        } else {
            return doctors;
        }

        return doctors.stream()
                .filter(doctor -> doctor.getAvailableTimes() != null && doctor.getAvailableTimes().stream()
                        .map(this::slotStartTime)
                        .anyMatch(start -> start != null && (start.getHour() < 12) == wantAm))
                .collect(Collectors.toList());
    }

    // ---------- helpers ----------

    /** Returns the start part of a slot, e.g. "09:00" from "09:00-10:00". */
    private String slotStart(String slot) {
        return slot.split("-")[0].trim();
    }

    /** Parses the start time of a slot, or null if it cannot be parsed. */
    private LocalTime slotStartTime(String slot) {
        try {
            return LocalTime.parse(slotStart(slot), SLOT_TIME_FORMAT);
        } catch (Exception e) {
            return null;
        }
    }

    /** Forces the lazy availableTimes collection to load inside the transaction. */
    private List<Doctor> loadAvailableTimes(List<Doctor> doctors) {
        doctors.forEach(d -> {
            if (d.getAvailableTimes() != null) {
                d.getAvailableTimes().size();
            }
        });
        return doctors;
    }

    private Map<String, Object> doctorsResponse(List<Doctor> doctors) {
        Map<String, Object> result = new HashMap<>();
        result.put("doctors", loadAvailableTimes(doctors));
        return result;
    }
}
