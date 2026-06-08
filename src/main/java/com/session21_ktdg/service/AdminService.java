package com.session21_ktdg.service;

import com.session21_ktdg.model.*;
import com.session21_ktdg.repository.*;
import com.session21_ktdg.exception.BadRequestException;
import com.session21_ktdg.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    // --- Quản lý Tài khoản (User) ---
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User createUser(User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new BadRequestException("Tên đăng nhập đã tồn tại");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    // --- Quản lý Bác sĩ (Doctor) ---
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public Doctor createDoctor(Doctor doctor, String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new BadRequestException("Tên đăng nhập bác sĩ đã tồn tại");
        }
        
        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .fullName(doctor.getFullName())
                .role(Role.DOCTOR)
                .build();
        User savedUser = userRepository.save(user);
        
        doctor.setUserId(savedUser.getId());
        return doctorRepository.save(doctor);
    }

    public Doctor updateDoctor(Long id, Doctor doctorDetails) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bác sĩ với id: " + id));
        
        doctor.setFullName(doctorDetails.getFullName());
        doctor.setSpecialty(doctorDetails.getSpecialty());
        doctor.setEmail(doctorDetails.getEmail());
        doctor.setPhone(doctorDetails.getPhone());
        
        userRepository.findById(doctor.getUserId()).ifPresent(user -> {
            user.setFullName(doctorDetails.getFullName());
            userRepository.save(user);
        });

        return doctorRepository.save(doctor);
    }

    public void deleteDoctor(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bác sĩ với id: " + id));
        
        doctorRepository.deleteById(id);
        userRepository.deleteById(doctor.getUserId());
    }

    // --- Quản lý Bệnh nhân (Patient) ---
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public Patient createPatient(Patient patient, String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new BadRequestException("Tên đăng nhập bệnh nhân đã tồn tại");
        }
        
        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .fullName(patient.getFullName())
                .role(Role.PATIENT)
                .build();
        User savedUser = userRepository.save(user);
        
        patient.setUserId(savedUser.getId());
        return patientRepository.save(patient);
    }

    public Patient updatePatient(Long id, Patient patientDetails) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bệnh nhân với id: " + id));
        
        patient.setFullName(patientDetails.getFullName());
        patient.setEmail(patientDetails.getEmail());
        patient.setPhone(patientDetails.getPhone());
        patient.setMedicalHistory(patientDetails.getMedicalHistory());
        
        userRepository.findById(patient.getUserId()).ifPresent(user -> {
            user.setFullName(patientDetails.getFullName());
            userRepository.save(user);
        });

        return patientRepository.save(patient);
    }

    public void deletePatient(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bệnh nhân với id: " + id));
        
        patientRepository.deleteById(id);
        userRepository.deleteById(patient.getUserId());
    }

    // --- Quản lý Thuốc (Medicine) ---
    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAll();
    }

    public Medicine createMedicine(Medicine medicine) {
        if (medicineRepository.findByCode(medicine.getCode()).isPresent()) {
            throw new BadRequestException("Mã thuốc đã tồn tại");
        }
        return medicineRepository.save(medicine);
    }

    public Medicine updateMedicine(Long id, Medicine medicineDetails) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thuốc với id: " + id));
        
        medicine.setName(medicineDetails.getName());
        medicine.setDescription(medicineDetails.getDescription());
        medicine.setPrice(medicineDetails.getPrice());
        
        return medicineRepository.save(medicine);
    }

    public void deleteMedicine(Long id) {
        if (medicineRepository.findById(id).isEmpty()) {
            throw new ResourceNotFoundException("Không tìm thấy thuốc với id: " + id);
        }
        medicineRepository.deleteById(id);
    }
}
