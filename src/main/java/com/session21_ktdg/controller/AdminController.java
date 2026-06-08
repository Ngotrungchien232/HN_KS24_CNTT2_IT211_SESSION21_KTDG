package com.session21_ktdg.controller;

import com.session21_ktdg.dto.CreateDoctorRequest;
import com.session21_ktdg.dto.CreatePatientRequest;
import com.session21_ktdg.model.*;
import com.session21_ktdg.service.AdminService;
import com.session21_ktdg.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private AuthService authService;

    // --- Quản lý Tài khoản (User) ---
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @PostMapping("/users/{userId}/revoke")
    public ResponseEntity<Map<String, String>> revokeUserAccess(@PathVariable Long userId) {
        authService.revokeUserAccess(userId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Đã thu hồi toàn bộ quyền truy cập và ép đăng xuất thành công tài khoản ID: " + userId);
        return ResponseEntity.ok(response);
    }

    // --- Quản lý Bác sĩ (Doctor) ---
    @GetMapping("/doctors")
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        return ResponseEntity.ok(adminService.getAllDoctors());
    }

    @PostMapping("/doctors")
    public ResponseEntity<Doctor> createDoctor(@RequestBody CreateDoctorRequest request) {
        Doctor doctor = Doctor.builder()
                .fullName(request.getFullName())
                .specialty(request.getSpecialty())
                .email(request.getEmail())
                .phone(request.getPhone())
                .build();
        return ResponseEntity.ok(adminService.createDoctor(doctor, request.getUsername(), request.getPassword()));
    }

    @PutMapping("/doctors/{id}")
    public ResponseEntity<Doctor> updateDoctor(@PathVariable Long id, @RequestBody Doctor doctorDetails) {
        return ResponseEntity.ok(adminService.updateDoctor(id, doctorDetails));
    }

    @DeleteMapping("/doctors/{id}")
    public ResponseEntity<Map<String, String>> deleteDoctor(@PathVariable Long id) {
        adminService.deleteDoctor(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Đã xóa bác sĩ và tài khoản liên quan thành công");
        return ResponseEntity.ok(response);
    }

    // --- Quản lý Bệnh nhân (Patient) ---
    @GetMapping("/patients")
    public ResponseEntity<List<Patient>> getAllPatients() {
        return ResponseEntity.ok(adminService.getAllPatients());
    }

    @PostMapping("/patients")
    public ResponseEntity<Patient> createPatient(@RequestBody CreatePatientRequest request) {
        Patient patient = Patient.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .medicalHistory(request.getMedicalHistory())
                .build();
        return ResponseEntity.ok(adminService.createPatient(patient, request.getUsername(), request.getPassword()));
    }

    @PutMapping("/patients/{id}")
    public ResponseEntity<Patient> updatePatient(@PathVariable Long id, @RequestBody Patient patientDetails) {
        return ResponseEntity.ok(adminService.updatePatient(id, patientDetails));
    }

    @DeleteMapping("/patients/{id}")
    public ResponseEntity<Map<String, String>> deletePatient(@PathVariable Long id) {
        adminService.deletePatient(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Đã xóa bệnh nhân và tài khoản liên quan thành công");
        return ResponseEntity.ok(response);
    }

    // --- Quản lý Thuốc (Medicine) ---
    @PostMapping("/medicines")
    public ResponseEntity<Medicine> createMedicine(@RequestBody Medicine medicine) {
        return ResponseEntity.ok(adminService.createMedicine(medicine));
    }

    @PutMapping("/medicines/{id}")
    public ResponseEntity<Medicine> updateMedicine(@PathVariable Long id, @RequestBody Medicine medicineDetails) {
        return ResponseEntity.ok(adminService.updateMedicine(id, medicineDetails));
    }

    @DeleteMapping("/medicines/{id}")
    public ResponseEntity<Map<String, String>> deleteMedicine(@PathVariable Long id) {
        adminService.deleteMedicine(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Đã xóa thuốc khỏi danh mục thành công");
        return ResponseEntity.ok(response);
    }
}
