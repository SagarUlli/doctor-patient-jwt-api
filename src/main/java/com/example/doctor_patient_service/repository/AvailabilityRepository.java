package com.example.doctor_patient_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.doctor_patient_service.model.Availability;

@Repository
public interface AvailabilityRepository extends JpaRepository<Availability, Long> {
}