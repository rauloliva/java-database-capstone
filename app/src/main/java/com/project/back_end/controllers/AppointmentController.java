package com.project.back_end.controllers;

import com.project.back_end.models.Appointment;
import com.project.back_end.services.AppointmentService;
import com.project.back_end.services.Service;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

// 1. Set Up the Controller Class:
//    - @RestController marks this as a REST API controller.
//    - @RequestMapping("/appointments") is the base path for all appointment endpoints.
@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    // 2. Autowire Dependencies:
    //    - AppointmentService: appointment business logic (book, get, update, cancel).
    //    - Service: shared validation (token validation, appointment checks).
    private final AppointmentService appointmentService;
    private final Service service;

    @Autowired
    public AppointmentController(AppointmentService appointmentService, Service service) {
        this.appointmentService = appointmentService;
        this.service = service;
    }

    // 3. Define the `getAppointments` Method:
    //    - GET /appointments/{date}/{patientName}/{token}
    //    - Only doctors may access appointment data.
    //    - Returns the doctor's appointments for the date, filtered by patient name.
    @GetMapping("/{date}/{patientName}/{token}")
    public ResponseEntity<Map<String, Object>> getAppointments(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @PathVariable String patientName,
            @PathVariable String token) {

        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "doctor");
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(tokenCheck.getStatusCode())
                    .body(new HashMap<>(tokenCheck.getBody()));
        }

        return ResponseEntity.ok(appointmentService.getAppointment(patientName, date, token));
    }

    // 4. Define the `bookAppointment` Method:
    //    - POST /appointments/{token}
    //    - Only patients may book.
    //    - Validates the doctor exists and the requested slot is available before saving.
    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> bookAppointment(
            @PathVariable String token,
            @RequestBody @Valid Appointment appointment) {

        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "patient");
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {
            return tokenCheck;
        }

        Map<String, String> response = new HashMap<>();
        int validation = service.validateAppointment(appointment);
        if (validation == -1) {
            response.put("message", "Invalid doctor ID");
            return ResponseEntity.badRequest().body(response);
        }
        if (validation == 0) {
            response.put("message", "Appointment time is unavailable");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        if (appointmentService.bookAppointment(appointment) == 1) {
            response.put("message", "Appointment booked successfully");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        response.put("message", "Error booking appointment");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    // 5. Define the `updateAppointment` Method:
    //    - PUT /appointments/{token}
    //    - Only patients may update; AppointmentService checks ownership and availability.
    @PutMapping("/{token}")
    public ResponseEntity<Map<String, String>> updateAppointment(
            @PathVariable String token,
            @RequestBody @Valid Appointment appointment) {

        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "patient");
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {
            return tokenCheck;
        }

        return appointmentService.updateAppointment(appointment);
    }

    // 6. Define the `cancelAppointment` Method:
    //    - DELETE /appointments/{id}/{token}
    //    - Only patients may cancel; AppointmentService ensures it's their own appointment.
    @DeleteMapping("/{id}/{token}")
    public ResponseEntity<Map<String, String>> cancelAppointment(
            @PathVariable long id,
            @PathVariable String token) {

        ResponseEntity<Map<String, String>> tokenCheck = service.validateToken(token, "patient");
        if (!tokenCheck.getStatusCode().is2xxSuccessful()) {
            return tokenCheck;
        }

        return appointmentService.cancelAppointment(id, token);
    }
}
