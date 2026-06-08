package com.session21_ktdg;

import com.session21_ktdg.model.*;
import com.session21_ktdg.repository.*;
import com.session21_ktdg.exception.BadRequestException;
import com.session21_ktdg.service.PatientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PatientServiceTest {

    @InjectMocks
    private PatientService patientService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGetProfile() {
        String username = "patient1";
        User user = User.builder().id(4L).username(username).role(Role.PATIENT).build();
        Patient patient = Patient.builder().id(1L).userId(4L).fullName("Benh nhan C").build();

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(patientRepository.findByUserId(4L)).thenReturn(Optional.of(patient));

        Patient profile = patientService.getProfile(username);

        assertNotNull(profile);
        assertEquals("Benh nhan C", profile.getFullName());
    }

    @Test
    public void testCreateAppointment_Success() {
        String username = "patient1";
        User user = User.builder().id(4L).username(username).role(Role.PATIENT).build();
        Patient patient = Patient.builder().id(1L).userId(4L).fullName("Benh nhan C").build();
        Doctor doctor = Doctor.builder().id(2L).fullName("Bac si B").build();

        Appointment appointment = Appointment.builder()
                .doctorId(2L)
                .appointmentDate(LocalDate.now().plusDays(1))
                .timeSlot("10:00 - 11:00")
                .notes("Kham nhi")
                .build();

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(patientRepository.findByUserId(4L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findAll()).thenReturn(new ArrayList<>());
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Appointment result = patientService.createAppointment(username, appointment);

        assertNotNull(result);
        assertEquals(1L, result.getPatientId());
        assertEquals("PENDING", result.getStatus());
    }

    @Test
    public void testCreateAppointment_Fail_DuplicateTime() {
        String username = "patient1";
        User user = User.builder().id(4L).username(username).role(Role.PATIENT).build();
        Patient patient = Patient.builder().id(1L).userId(4L).fullName("Benh nhan C").build();
        Doctor doctor = Doctor.builder().id(2L).fullName("Bac si B").build();

        Appointment appointment = Appointment.builder()
                .doctorId(2L)
                .appointmentDate(LocalDate.now().plusDays(1))
                .timeSlot("10:00 - 11:00")
                .notes("Kham nhi")
                .build();

        Appointment existingApp = Appointment.builder()
                .id(99L)
                .doctorId(2L)
                .appointmentDate(LocalDate.now().plusDays(1))
                .timeSlot("10:00 - 11:00")
                .status("PENDING")
                .build();

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(patientRepository.findByUserId(4L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findAll()).thenReturn(Collections.singletonList(existingApp));

        assertThrows(BadRequestException.class, () -> patientService.createAppointment(username, appointment));
    }
}
