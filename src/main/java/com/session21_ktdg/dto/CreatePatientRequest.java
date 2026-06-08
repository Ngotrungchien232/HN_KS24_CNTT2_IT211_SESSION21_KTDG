package com.session21_ktdg.dto;

import lombok.Data;

@Data
public class CreatePatientRequest {
    private String fullName;
    private String email;
    private String phone;
    private String medicalHistory;
    private String username;
    private String password;
}
