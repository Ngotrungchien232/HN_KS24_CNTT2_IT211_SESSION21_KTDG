package com.session21_ktdg.repository;

import com.session21_ktdg.model.Prescription;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class PrescriptionRepository {

    @Autowired
    private DataStore dataStore;

    public List<Prescription> findAll() {
        return dataStore.prescriptions.stream().toList();
    }

    public Optional<Prescription> findById(Long id) {
        return dataStore.prescriptions.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst();
    }

    public Optional<Prescription> findByAppointmentId(Long appointmentId) {
        return dataStore.prescriptions.stream()
                .filter(p -> p.getAppointmentId().equals(appointmentId))
                .findFirst();
    }

    public List<Prescription> findByPatientId(Long patientId) {
        return dataStore.prescriptions.stream()
                .filter(p -> p.getPatientId().equals(patientId))
                .toList();
    }

    public Prescription save(Prescription prescription) {
        if (prescription.getId() == null) {
            long nextId = dataStore.prescriptions.stream()
                    .mapToLong(Prescription::getId)
                    .max()
                    .orElse(0L) + 1;
            prescription.setId(nextId);
            dataStore.prescriptions.add(prescription);
        } else {
            deleteById(prescription.getId());
            dataStore.prescriptions.add(prescription);
        }
        return prescription;
    }

    public void deleteById(Long id) {
        dataStore.prescriptions.removeIf(p -> p.getId().equals(id));
    }
}
