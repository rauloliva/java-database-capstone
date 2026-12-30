package com.project.back_end.controllers;

import com.project.back_end.models.Prescription;
import com.project.back_end.services.AppointmentService;
import com.project.back_end.services.PrescriptionService;
import com.project.back_end.services.Service;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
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
//    - @RestController for prescription REST endpoints.
//    - @RequestMapping("${api.path}prescription") sets the base path.
@RestController
@RequestMapping("${api.path}" + "prescription")
public class PrescriptionController {

    /** Appointment status meaning "completed" (a prescription has been issued). */
    private static final int STATUS_COMPLETED = 1;

    // 2. Autowire Dependencies:
    //    - PrescriptionService: saving and fetching prescriptions.
    //    - Service: token validation.
    //    - AppointmentService: marks the appointment completed once a prescription is saved.
    private final PrescriptionService prescriptionService;
    private final Service service;
    private final AppointmentService appointmentService;

    @Autowired
    public PrescriptionController(PrescriptionService prescriptionService,
                                  Service service,
                                  AppointmentService appointmentService) {
        this.prescriptionService = prescriptionService;
        this.service = service;
        this.appointmentService = appointmentService;
    }

    // 3. Define the `savePrescription` Method:
    //    - POST /prescription/{token}
    //    - Doctor only. Saves the prescription, then marks the appointment as completed.
    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> savePrescription(
            @PathVariable String token,
            @RequestBody @Valid Prescription prescription) {

        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "doctor");
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {
            return tokenCheck;
        }

        ResponseEntity<Map<String, String>> result = prescriptionService.savePrescription(prescription);
        // Only update the appointment status if the prescription was actually saved.
        if (result.getStatusCode().is2xxSuccessful()) {
            appointmentService.changeStatus(prescription.getAppointmentId(), STATUS_COMPLETED);
        }
        return result;
    }

    // 4. Define the `getPrescription` Method:
    //    - GET /prescription/{appointmentId}/{token}
    //    - Doctor only. Returns the prescription, or a "No prescription found" message if none exists.
    @GetMapping("/{appointmentId}/{token}")
    public ResponseEntity<Map<String, Object>> getPrescription(
            @PathVariable Long appointmentId,
            @PathVariable String token) {

        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "doctor");
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(tokenCheck.getStatusCode())
                    .body(new HashMap<>(tokenCheck.getBody()));
        }

        return prescriptionService.getPrescription(appointmentId);
    }
}
