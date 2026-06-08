package com.session21_ktdg.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrescriptionItem {
    private Long medicineId;
    private Integer quantity;
    private String instruction;
}
