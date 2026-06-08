package com.session21_ktdg.repository;

import com.session21_ktdg.model.Patient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class PatientRepository {

    @Autowired
    private DataStore dataStore;

    public List<Patient> findAll() {
        return dataStore.patients.stream().toList();
    }

    public Optional<Patient> findById(Long id) {
        return dataStore.patients.stream()
                .filter(patient -> patient.getId().equals(id))
                .findFirst();
    }

    public Optional<Patient> findByUserId(Long userId) {
        return dataStore.patients.stream()
                .filter(patient -> patient.getUserId().equals(userId))
                .findFirst();
    }

    public Patient save(Patient patient) {
        if (patient.getId() == null) {
            long nextId = dataStore.patients.stream()
                    .mapToLong(Patient::getId)
                    .max()
                    .orElse(0L) + 1;
            patient.setId(nextId);
            dataStore.patients.add(patient);
        } else {
            deleteById(patient.getId());
            dataStore.patients.add(patient);
        }
        return patient;
    }

    public void deleteById(Long id) {
        dataStore.patients.removeIf(patient -> patient.getId().equals(id));
    }
}
