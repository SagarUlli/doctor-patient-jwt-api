package com.example.doctor_patient_service.dto;

import lombok.Data;

@Data
public class DoctorOnboardRequest {
	private String specialization;
	private String linkedin;
	private String twitter;
	private String website;
}