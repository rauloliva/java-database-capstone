package com.project.back_end.controllers;

import com.project.back_end.models.Admin;
import com.project.back_end.services.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// 1. Set Up the Controller Class:
//    - @RestController marks this as a REST controller returning JSON responses.
//    - @RequestMapping("${api.path}admin") sets the base path using the external `api.path` property.
@RestController
@RequestMapping("${api.path}" + "admin")
public class AdminController {

    // 2. Autowire Service Dependency:
    //    - Constructor injection of the shared `Service`, which handles admin validation and token logic.
    private final Service service;

    @Autowired
    public AdminController(Service service) {
        this.service = service;
    }

    // 3. Define the `adminLogin` Method:
    //    - Handles POST requests for admin login.
    //    - Accepts an `Admin` object (username/password) in the request body.
    //    - Delegates to `Service.validateAdmin`, which returns a token on success
    //      or an error message on failure.
    @PostMapping
    public ResponseEntity<Map<String, String>> adminLogin(@RequestBody Admin admin) {
        return service.validateAdmin(admin);
    }
}
