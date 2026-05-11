package com.piyush.hospitalManagement.service;

import com.piyush.hospitalManagement.dto.AppointmentResponseDto;
import com.piyush.hospitalManagement.dto.CreateAppointmentRequestDto;
import com.piyush.hospitalManagement.model.Appointment;
import com.piyush.hospitalManagement.model.Doctor;
import com.piyush.hospitalManagement.model.Patient;
import com.piyush.hospitalManagement.repo.AppointmentRepo;
import com.piyush.hospitalManagement.repo.DoctorRepo;
import com.piyush.hospitalManagement.repo.PatientRepo;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {
    private final AppointmentRepo appointmentRepo;
    private final DoctorRepo doctorRepo;
    private final PatientRepo patientRepo;
    private final ModelMapper modelMapper;


    @PreAuthorize("hasRole('ADMIN') OR (hasRole('DOCTOR') AND #doctorId == authentication.principal.id)")
    public List<AppointmentResponseDto> getAllAppointmentsOfDoctor(Long doctorId) {
        Doctor doctor = doctorRepo.findById(doctorId).orElseThrow();

        return doctor.getAppointments()
                .stream()
                .map(appointment -> modelMapper.map(appointment, AppointmentResponseDto.class))
                .collect(Collectors.toList());
    }

    public Appointment addOrUpdate(Appointment appointment) {
        return appointmentRepo.save(appointment);
    }
    @Transactional
    @Secured("ROLE_PATIENT")
    public AppointmentResponseDto createNewAppointment(CreateAppointmentRequestDto createAppointmentRequestDto) {
        Long doctorId = createAppointmentRequestDto.getDoctorId();
        Long patientId = createAppointmentRequestDto.getPatientId();

        Patient patient = patientRepo.findById(patientId)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found with Id : " + patientId));
        Doctor doctor = doctorRepo.findById(doctorId)
                .orElseThrow(() -> new EntityNotFoundException("Doctor not found with Id : " + doctorId));
        Appointment appointment = Appointment.builder()
                .symptoms(createAppointmentRequestDto.getReason())
                .appointmentTime(createAppointmentRequestDto.getAppointmentTime())
                .build();

        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        patient.getAppointments().add(appointment);

        appointment = appointmentRepo.save(appointment);
        return modelMapper.map(appointment, AppointmentResponseDto.class);

    }
}
