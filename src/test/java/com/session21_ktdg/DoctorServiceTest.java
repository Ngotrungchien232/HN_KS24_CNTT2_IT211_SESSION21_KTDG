package com.session21_ktdg;

import com.session21_ktdg.model.*;
import com.session21_ktdg.repository.*;
import com.session21_ktdg.exception.BadRequestException;
import com.session21_ktdg.service.DoctorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DoctorServiceTest {

    @InjectMocks
    private DoctorService doctorService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @Mock
    private MedicineRepository medicineRepository;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGetAppointmentsForToday() {
        String username = "doctor1";
        User user = User.builder().id(2L).username(username).role(Role.DOCTOR).build();
        Doctor doctor = Doctor.builder().id(1L).userId(2L).fullName("Bac si A").build();
        Appointment app = Appointment.builder().id(1L).doctorId(1L).appointmentDate(LocalDate.now()).build();

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(doctorRepository.findByUserId(2L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findByDoctorIdAndDate(1L, LocalDate.now())).thenReturn(Collections.singletonList(app));

        List<Appointment> list = doctorService.getAppointmentsForToday(username);

        assertNotNull(list);
        assertEquals(1, list.size());
        assertEquals(1L, list.get(0).getId());
    }

    @Test
    public void testCreatePrescription_Success() {
        String username = "doctor1";
        User user = User.builder().id(2L).username(username).role(Role.DOCTOR).build();
        Doctor doctor = Doctor.builder().id(1L).userId(2L).fullName("Bac si A").build();
        
        Appointment appointment = Appointment.builder()
                .id(10L)
                .doctorId(1L)
                .patientId(5L)
                .status("PENDING")
                .build();

        PrescriptionItem item = PrescriptionItem.builder().medicineId(1L).quantity(5).instruction("Uong").build();
        Prescription prescription = Prescription.builder()
                .appointmentId(10L)
                .items(Collections.singletonList(item))
                .notes("Notes")
                .build();

        Medicine medicine = Medicine.builder().id(1L).name("Paracetamol").build();

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(doctorRepository.findByUserId(2L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));
        when(medicineRepository.findById(1L)).thenReturn(Optional.of(medicine));
        when(prescriptionRepository.save(any(Prescription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Prescription result = doctorService.createPrescription(username, prescription);

        assertNotNull(result);
        assertEquals(1L, result.getDoctorId());
        assertEquals(5L, result.getPatientId());
        assertEquals("COMPLETED", appointment.getStatus());
        verify(appointmentRepository, times(1)).save(appointment);
    }

    @Test
    public void testCreatePrescription_Fail_WrongDoctor() {
        String username = "doctor1";
        User user = User.builder().id(2L).username(username).role(Role.DOCTOR).build();
        Doctor doctor = Doctor.builder().id(1L).userId(2L).fullName("Bac si A").build();
        
        Appointment appointment = Appointment.builder()
                .id(10L)
                .doctorId(2L)
                .patientId(5L)
                .status("PENDING")
                .build();

        Prescription prescription = Prescription.builder()
                .appointmentId(10L)
                .build();

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(doctorRepository.findByUserId(2L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));

        assertThrows(BadRequestException.class, () -> doctorService.createPrescription(username, prescription));
    }
}
