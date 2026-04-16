package com.puneet.backend.service.registration;


import com.puneet.backend.dto.request.RegistrationRequest;
import com.puneet.backend.dto.response.RegistrationResponse;

public interface RegistrationService {
    RegistrationResponse register(RegistrationRequest request);
}