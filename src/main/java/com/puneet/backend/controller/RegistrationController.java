package com.puneet.backend.controller;


import com.puneet.backend.dto.request.RegistrationRequest;
import com.puneet.backend.dto.response.RegistrationResponse;
import com.puneet.backend.service.registration.RegistrationService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class RegistrationController {

    @Autowired
    private RegistrationService registrationService;

    @PostMapping("/register")
    public RegistrationResponse register(
            @Valid @RequestBody RegistrationRequest request) {

        return registrationService.register(request);
    }
}
