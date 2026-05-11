package com.piyush.hospitalManagement.service;

import com.piyush.hospitalManagement.dto.DoctorResponseDto;
import com.piyush.hospitalManagement.dto.OnboardDoctorRequestDto;
import com.piyush.hospitalManagement.model.Doctor;
import com.piyush.hospitalManagement.model.User;
import com.piyush.hospitalManagement.model.type.RoleType;
import com.piyush.hospitalManagement.repo.DoctorRepo;
import com.piyush.hospitalManagement.repo.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import javax.print.Doc;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorService {
    private final DoctorRepo doctorRepo;
    private final ModelMapper modelMapper;
    private final UserRepo userRepo;

    @Transactional
    public DoctorResponseDto onBoardNewDoctor(OnboardDoctorRequestDto onboardDoctorRequestDto) {
        User user = userRepo.findById(onboardDoctorRequestDto.getUserId()).orElseThrow();

        if(doctorRepo.existsById(onboardDoctorRequestDto.getUserId())){
            throw new IllegalArgumentException("Already a Doctor");
        }

        Doctor doctor = Doctor.builder()
                .name(onboardDoctorRequestDto.getName())
                .specialization(onboardDoctorRequestDto.getSpecialization())
                .user(user)
                .build();

        user.getRoles().add(RoleType.DOCTOR);

        return modelMapper.map(doctorRepo.save(doctor) , DoctorResponseDto.class);
    }

    public List<DoctorResponseDto> getAllDoctors() {
        return doctorRepo.findAll()
                .stream()
                .map(doctor -> modelMapper.map(doctor, DoctorResponseDto.class))
                .collect(Collectors.toList());
    }
}
