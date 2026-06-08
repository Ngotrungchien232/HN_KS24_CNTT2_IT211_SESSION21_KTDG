package com.session21_ktdg.repository;

import com.session21_ktdg.model.Appointment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class AppointmentRepository {

    @Autowired
    private DataStore dataStore;

    public List<Appointment> findAll() {
        return dataStore.appointments.stream().toList();
    }

    public Optional<Appointment> findById(Long id) {
        return dataStore.appointments.stream()
                .filter(app -> app.getId().equals(id))
                .findFirst();
    }

    public List<Appointment> findByPatientId(Long patientId) {
        return dataStore.appointments.stream()
                .filter(app -> app.getPatientId().equals(patientId))
                .toList();
    }

    public List<Appointment> findByDoctorId(Long doctorId) {
        return dataStore.appointments.stream()
                .filter(app -> app.getDoctorId().equals(doctorId))
                .toList();
    }

    public List<Appointment> findByDoctorIdAndDate(Long doctorId, LocalDate date) {
        return dataStore.appointments.stream()
                .filter(app -> app.getDoctorId().equals(doctorId) && app.getAppointmentDate().equals(date))
                .toList();
    }

    public Appointment save(Appointment appointment) {
        if (appointment.getId() == null) {
            long nextId = dataStore.appointments.stream()
                    .mapToLong(Appointment::getId)
                    .max()
                    .orElse(0L) + 1;
            appointment.setId(nextId);
            dataStore.appointments.add(appointment);
        } else {
            deleteById(appointment.getId());
            dataStore.appointments.add(appointment);
        }
        return appointment;
    }

    public void deleteById(Long id) {
        dataStore.appointments.removeIf(app -> app.getId().equals(id));
    }
}
