package com.session21_ktdg.repository;

import com.session21_ktdg.model.Medicine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class MedicineRepository {

    @Autowired
    private DataStore dataStore;

    public List<Medicine> findAll() {
        return dataStore.medicines.stream().toList();
    }

    public Optional<Medicine> findById(Long id) {
        return dataStore.medicines.stream()
                .filter(medicine -> medicine.getId().equals(id))
                .findFirst();
    }

    public Optional<Medicine> findByCode(String code) {
        return dataStore.medicines.stream()
                .filter(medicine -> medicine.getCode().equalsIgnoreCase(code))
                .findFirst();
    }

    public Medicine save(Medicine medicine) {
        if (medicine.getId() == null) {
            long nextId = dataStore.medicines.stream()
                    .mapToLong(Medicine::getId)
                    .max()
                    .orElse(0L) + 1;
            medicine.setId(nextId);
            dataStore.medicines.add(medicine);
        } else {
            deleteById(medicine.getId());
            dataStore.medicines.add(medicine);
        }
        return medicine;
    }

    public void deleteById(Long id) {
        dataStore.medicines.removeIf(medicine -> medicine.getId().equals(id));
    }
}
