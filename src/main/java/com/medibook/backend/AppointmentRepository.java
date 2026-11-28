package com.medibook.backend;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctorIdAndDate(Long doctorId, LocalDate date);
    List<Appointment> findByPatientName(String patientName);
    List<Appointment> findByDoctorIdAndDateAndStatusOrderByTokenAsc(
            Long doctorId, LocalDate date, String status);
            List<Appointment> findByUserId(Long userId);
}