package com.example.doctor_patient_service.controller;

import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.doctor_patient_service.model.Availability;
import com.example.doctor_patient_service.model.User;
import com.example.doctor_patient_service.repository.AvailabilityRepository;
import com.example.doctor_patient_service.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorController {

	private final AvailabilityRepository availabilityRepository;
	private final UserRepository userRepository;

	@PostMapping("/availability")
	@PreAuthorize("hasAuthority('DOCTOR')")
	public String createAvailability(@RequestBody Availability availability, Authentication authentication) {

		String email = authentication.name();
		User doctor = userRepository.findByEmail(email).orElseThrow();

		availability.setDoctor(doctor);
		availabilityRepository.save(availability);

		return "Availability created";
	}
}