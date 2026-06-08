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
public class DoctorService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    public List<Appointment> getAppointmentsForToday(String doctorUsername) {
        Doctor doctor = getDoctorByUsername(doctorUsername);
        return appointmentRepository.findByDoctorIdAndDate(doctor.getId(), LocalDate.now());
    }

    public Prescription createPrescription(String doctorUsername, Prescription prescriptionDetails) {
        Doctor doctor = getDoctorByUsername(doctorUsername);

        Appointment appointment = appointmentRepository.findById(prescriptionDetails.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch hẹn khám"));

        // Bảo mật cấp dữ liệu: Bác sĩ không được can thiệp vào lịch khám của bác sĩ khác
        if (!appointment.getDoctorId().equals(doctor.getId())) {
            throw new BadRequestException("Bạn không được phép kê đơn cho lịch hẹn của bác sĩ khác");
        }

        if (prescriptionDetails.getItems() == null || prescriptionDetails.getItems().isEmpty()) {
            throw new BadRequestException("Đơn thuốc phải có ít nhất một loại thuốc");
        }

        prescriptionDetails.getItems().forEach(item -> {
            medicineRepository.findById(item.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thuốc với id: " + item.getMedicineId()));
        });

        prescriptionDetails.setDoctorId(doctor.getId());
        prescriptionDetails.setPatientId(appointment.getPatientId());
        prescriptionDetails.setPrescriptionDate(LocalDate.now());

        Prescription savedPrescription = prescriptionRepository.save(prescriptionDetails);

        appointment.setStatus("COMPLETED");
        appointmentRepository.save(appointment);

        return savedPrescription;
    }

    private Doctor getDoctorByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản bác sĩ"));
        return doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin chi tiết bác sĩ"));
    }
}
