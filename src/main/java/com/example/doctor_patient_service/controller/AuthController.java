package com.example.doctor_patient_service.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.doctor_patient_service.dto.AuthRequest;
import com.example.doctor_patient_service.dto.AuthResponse;
import com.example.doctor_patient_service.dto.DoctorOnboardRequest;
import com.example.doctor_patient_service.model.Role;
import com.example.doctor_patient_service.model.User;
import com.example.doctor_patient_service.repository.UserRepository;
import com.example.doctor_patient_service.service.JwtService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

	private final UserRepository userRepository;
	private final JwtService jwtService;

	private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

	@PostMapping("/register")
	public AuthResponse register(@RequestBody AuthRequest request) {

		if (userRepository.existsByEmail(request.getEmail())) {
			throw new RuntimeException("User already exists");
		}

		User user = User.builder().email(request.getEmail()).password(encoder.encode(request.getPassword()))
				.role(Role.PATIENT).build();

		userRepository.save(user);

		String token = jwtService.generateToken(user);

		return new AuthResponse(token);
	}

	@PostMapping("/login")
	public AuthResponse login(@RequestBody AuthRequest request) {

		User user = userRepository.findByEmail(request.getEmail()).orElseThrow();

		if (!encoder.matches(request.getPassword(), user.getPassword())) {
			throw new RuntimeException("Invalid credentials");
		}

		String token = jwtService.generateToken(user);
		return new AuthResponse(token);
	}

	@PostMapping("/onboard/doctor")
	public String onboardDoctor(@RequestBody DoctorOnboardRequest request, Authentication authentication) {

		String email = authentication.getName();
		User user = userRepository.findByEmail(email).orElseThrow();

		user.setRole(Role.DOCTOR);
		user.setSpecialization(request.getSpecialization());
		user.setLinkedin(request.getLinkedin());
		user.setTwitter(request.getTwitter());
		user.setWebsite(request.getWebsite());

		userRepository.save(user);

		return "Doctor onboarded successfully";
	}
}