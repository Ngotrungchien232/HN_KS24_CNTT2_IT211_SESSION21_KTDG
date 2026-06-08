package com.session21_ktdg.service;

import com.session21_ktdg.model.*;
import com.session21_ktdg.repository.*;
import com.session21_ktdg.exception.BadRequestException;
import com.session21_ktdg.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PatientService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    public Patient getProfile(String username) {
        return getPatientByUsername(username);
    }

    public List<Prescription> getMyPrescriptions(String username) {
        Patient patient = getPatientByUsername(username);
        return prescriptionRepository.findByPatientId(patient.getId());
    }

    public Appointment createAppointment(String username, Appointment appointmentDetails) {
        Patient patient = getPatientByUsername(username);

        doctorRepository.findById(appointmentDetails.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bác sĩ yêu cầu đặt lịch"));

        if (appointmentDetails.getAppointmentDate() == null || 
            appointmentDetails.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Ngày hẹn khám phải là ngày hôm nay hoặc trong tương lai");
        }

        if (appointmentDetails.getTimeSlot() == null || appointmentDetails.getTimeSlot().trim().isEmpty()) {
            throw new BadRequestException("Khung giờ đặt lịch không được để trống");
        }

        boolean isDuplicate = appointmentRepository.findAll().stream()
                .anyMatch(app -> app.getDoctorId().equals(appointmentDetails.getDoctorId()) &&
                                 app.getAppointmentDate().equals(appointmentDetails.getAppointmentDate()) &&
                                 app.getTimeSlot().equalsIgnoreCase(appointmentDetails.getTimeSlot()) &&
                                 !app.getStatus().equals("CANCELLED"));
        
        if (isDuplicate) {
            throw new BadRequestException("Khung giờ này của bác sĩ đã có bệnh nhân đặt, vui lòng chọn khung giờ hoặc ngày khác");
        }

        appointmentDetails.setPatientId(patient.getId());
        appointmentDetails.setStatus("PENDING");

        return appointmentRepository.save(appointmentDetails);
    }

    private Patient getPatientByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản bệnh nhân"));
        return patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin chi tiết bệnh nhân"));
    }
}
