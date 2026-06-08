package com.session21_ktdg.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prescription {
    private Long id;
    private Long appointmentId;
    private Long patientId;
    private Long doctorId;
    private LocalDate prescriptionDate;
    private String notes;
    private List<PrescriptionItem> items;
}
