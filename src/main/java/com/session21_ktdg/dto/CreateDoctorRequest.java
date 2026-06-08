package com.session21_ktdg.dto;

import lombok.Data;

@Data
public class CreateDoctorRequest {
    private String fullName;
    private String specialty;
    private String email;
    private String phone;
    private String username;
    private String password;
}
