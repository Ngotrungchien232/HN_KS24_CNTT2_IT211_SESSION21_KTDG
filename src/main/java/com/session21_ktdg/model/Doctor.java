package com.session21_ktdg.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doctor {
    private Long id;
    private Long userId;
    private String fullName;
    private String specialty;
    private String email;
    private String phone;
}
