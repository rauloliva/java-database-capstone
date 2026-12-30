package com.project.back_end.mvc;

import com.project.back_end.services.Service;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// 1. Set Up the MVC Controller Class:
//    - @Controller marks this class as an MVC controller that returns view names (not JSON).
//    - It routes to the admin and doctor dashboard pages based on token validation.
@Controller
public class DashboardController {

    private static final String LOGIN_REDIRECT = "redirect:http://localhost:8080";

    // 2. Autowire the Shared Service:
    //    - The common Service class provides the token validation logic used to authorize dashboard access.
    private Service service;
    public DashboardController (Service service) {
        this.service = service;
    }


    // 3. Define the adminDashboard Method:
    //    - Handles GET /adminDashboard/{token} and validates the token for the "admin" role.
    //    - Valid token (no errors returned) -> "admin/adminDashboard" view.
    //    - Invalid token -> redirect to the login page.
    @GetMapping("/adminDashboard/{token}")
    public String adminDashboard(@PathVariable String token) {
        return isTokenValid(token, "admin") ? "admin/adminDashboard" : LOGIN_REDIRECT;
    }

    // 4. Define the doctorDashboard Method:
    //    - Handles GET /doctorDashboard/{token} and validates the token for the "doctor" role.
    //    - Valid token -> "doctor/doctorDashboard" view.
    //    - Invalid token -> redirect to the login page.
    @GetMapping("/doctorDashboard/{token}")
    public String doctorDashboard(@PathVariable String token) {
        return isTokenValid(token, "doctor") ? "doctor/doctorDashboard" : LOGIN_REDIRECT;
    }

    // An empty map from validateToken means the token is valid; any entry is an error message.
    private boolean isTokenValid(String token, String role) {
        ResponseEntity<Map<String, String>> response = service.validateToken(token, role);
        Map<String, String> errors = response.getBody();
        return errors != null && errors.isEmpty();
    }
}
