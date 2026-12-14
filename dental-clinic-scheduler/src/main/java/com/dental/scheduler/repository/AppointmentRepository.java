package com.dental.scheduler.repository;

import com.dental.scheduler.model.Appointment;
import com.dental.scheduler.model.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientPhoneOrderByAppointmentTimeDesc(String phone);
    List<Appointment> findAllByOrderByAppointmentTimeAsc();
    boolean existsByDentistIdAndAppointmentTimeAndStatusNot(Long dentistId, LocalDateTime appointmentTime, AppointmentStatus status);
}
