package com.session21_ktdg.repository;

import com.session21_ktdg.model.Doctor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class DoctorRepository {

    @Autowired
    private DataStore dataStore;

    public List<Doctor> findAll() {
        return dataStore.doctors.stream().toList();
    }

    public Optional<Doctor> findById(Long id) {
        return dataStore.doctors.stream()
                .filter(doctor -> doctor.getId().equals(id))
                .findFirst();
    }

    public Optional<Doctor> findByUserId(Long userId) {
        return dataStore.doctors.stream()
                .filter(doctor -> doctor.getUserId().equals(userId))
                .findFirst();
    }

    public Doctor save(Doctor doctor) {
        if (doctor.getId() == null) {
            long nextId = dataStore.doctors.stream()
                    .mapToLong(Doctor::getId)
                    .max()
                    .orElse(0L) + 1;
            doctor.setId(nextId);
            dataStore.doctors.add(doctor);
        } else {
            deleteById(doctor.getId());
            dataStore.doctors.add(doctor);
        }
        return doctor;
    }

    public void deleteById(Long id) {
        dataStore.doctors.removeIf(doctor -> doctor.getId().equals(id));
    }
}
