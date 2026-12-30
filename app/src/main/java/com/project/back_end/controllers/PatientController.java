package com.project.back_end.controllers;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Patient;
import com.project.back_end.services.PatientService;
import com.project.back_end.services.Service;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

// 1. Set Up the Controller Class:
//    - @RestController for patient-related REST endpoints.
//    - @RequestMapping("/patient") groups all patient routes under /patient.
@RestController
@RequestMapping("/patient")
public class PatientController {

    // 2. Autowire Dependencies:
    //    - PatientService: patient creation, details and appointments.
    //    - Service: token validation, login and appointment filtering.
    private final PatientService patientService;
    private final Service service;

    @Autowired
    public PatientController(PatientService patientService, Service service) {
        this.patientService = patientService;
        this.service = service;
    }

    // 3. Define the `getPatient` Method:
    //    - GET /patient/{token}
    //    - Returns the logged-in patient's details.
    @GetMapping("/{token}")
    public ResponseEntity<Map<String, Object>> getPatient(@PathVariable String token) {
        ResponseEntity<Map<String, Object>> error = checkPatientToken(token);
        if (error != null) {
            return error;
        }
        return patientService.getPatientDetails(token);
    }

    // 4. Define the `createPatient` Method:
    //    - POST /patient
    //    - Rejects with 409 if a patient with the same email or phone already exists.
    @PostMapping
    public ResponseEntity<Map<String, String>> createPatient(@RequestBody @Valid Patient patient) {
        Map<String, String> response = new HashMap<>();

        if (!service.validatePatient(patient)) {
            response.put("message", "Patient with email id or phone no already exist");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        if (patientService.createPatient(patient) == 1) {
            response.put("message", "Signup successful");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        response.put("message", "Internal server error");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    // 5. Define the `login` Method:
    //    - POST /patient/login
    //    - Returns a token on success or an error message on failure.
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody @Valid Login login) {
        return service.validatePatientLogin(login);
    }

    // 6. Define the `getPatientAppointment` Method:
    //    - GET /patient/{id}/{token}
    //    - PatientService also checks that {id} belongs to the patient in the token.
    @GetMapping("/{id}/{token}")
    public ResponseEntity<Map<String, Object>> getPatientAppointment(
            @PathVariable Long id,
            @PathVariable String token) {

        ResponseEntity<Map<String, Object>> error = checkPatientToken(token);
        if (error != null) {
            return error;
        }
        return patientService.getPatientAppointment(id, token);
    }

    // 7. Define the `filterPatientAppointment` Method:
    //    - GET /patient/filter/{condition}/{name}/{token}
    //    - condition: "past" or "future"; name: doctor name. Pass "null" to skip either.
    @GetMapping("/filter/{condition}/{name}/{token}")
    public ResponseEntity<Map<String, Object>> filterPatientAppointment(
            @PathVariable String condition,
            @PathVariable String name,
            @PathVariable String token) {

        ResponseEntity<Map<String, Object>> error = checkPatientToken(token);
        if (error != null) {
            return error;
        }
        return service.filterPatient(condition, name, token);
    }

    /**
     * Validates the token for the "patient" role.
     *
     * @return null if the token is valid, otherwise the error response to return
     */
    private ResponseEntity<Map<String, Object>> checkPatientToken(String token) {
        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "patient");
        if (tokenCheck.getStatusCode().is2xxSuccessful()) {
            return null;
        }
        return ResponseEntity.status(tokenCheck.getStatusCode())
                .body(new HashMap<>(tokenCheck.getBody()));
    }
}
