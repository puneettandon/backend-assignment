package com.puneet.backend.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.Getter;

@Data
public class RegistrationRequest {

    @NotBlank
    private String aadhar;

    @NotBlank
    private String name;

    @NotBlank
    private String mobile;

    @Email
    private String email;

}