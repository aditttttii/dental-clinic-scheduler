package com.dental.scheduler.service;

import com.dental.scheduler.exception.BookingException;
import com.dental.scheduler.exception.ResourceNotFoundException;
import com.dental.scheduler.model.*;
import com.dental.scheduler.repository.AppointmentRepository;
import com.dental.scheduler.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final ClinicService clinicService;

    // Constructor Injection (Spring IoC)
    public AppointmentService(AppointmentRepository appointmentRepository,
                              PatientRepository patientRepository,
                              ClinicService clinicService) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.clinicService = clinicService;
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAllByOrderByAppointmentTimeAsc();
    }

    public List<Appointment> getAppointmentsByPhone(String phone) {
        return appointmentRepository.findByPatientPhoneOrderByAppointmentTimeDesc(phone.trim());
    }

    @Transactional
    public Appointment bookAppointment(String patientName,
                                       String phone,
                                       String medicalNotes,
                                       Long dentistId,
                                       List<Long> serviceIds,
                                       LocalDateTime appointmentTime) {
        // Business Rule 1: At least one dental service must be chosen
        if (serviceIds == null || serviceIds.isEmpty()) {
            throw new BookingException("Выберите хотя бы одну стоматологическую услугу.");
        }

        // Business Rule 2: Cannot book in the past
        if (appointmentTime.isBefore(LocalDateTime.now())) {
            throw new BookingException("Нельзя записаться на прошедшее время.");
        }

        // Business Rule 3: Clinic working hours (09:00 to 19:00)
        int hour = appointmentTime.getHour();
        if (hour < 9 || hour >= 19) {
            throw new BookingException("Клиника работает с 09:00 до 19:00. Выберите другое время.");
        }

        // Business Rule 4: Prevent double booking for the same dentist at the same time
        boolean isSlotTaken = appointmentRepository.existsByDentistIdAndAppointmentTimeAndStatusNot(
                dentistId, appointmentTime, AppointmentStatus.CANCELLED
        );
        if (isSlotTaken) {
            throw new BookingException("Выбранное время у этого врача уже занято.");
        }

        Dentist dentist = clinicService.getDentistById(dentistId);
        List<DentalService> selectedServices = clinicService.getServicesByIds(serviceIds);

        // Find existing patient by phone or register a new one
        Patient patient = patientRepository.findByPhone(phone.trim())
                .map(existing -> {
                    existing.setFullName(patientName);
                    if (medicalNotes != null && !medicalNotes.isBlank()) {
                        existing.setMedicalNotes(medicalNotes);
                    }
                    return patientRepository.save(existing);
                })
                .orElseGet(() -> patientRepository.save(new Patient(patientName, phone.trim(), medicalNotes)));

        // Business Rule 5: Automatic calculation of total price
        BigDecimal totalPrice = calculateTotalPrice(selectedServices);

        Appointment appointment = new Appointment();
        appointment.setDentist(dentist);
        appointment.setPatient(patient);
        appointment.setAppointmentTime(appointmentTime);
        appointment.setStatus(AppointmentStatus.BOOKED);
        appointment.setServices(selectedServices);
        appointment.setTotalPrice(totalPrice);

        return appointmentRepository.save(appointment);
    }

    public BigDecimal calculateTotalPrice(List<DentalService> services) {
        return services.stream()
                .map(DentalService::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public void cancelAppointmentByCustomer(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Запись не найдена"));

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BookingException("Нельзя отменить уже завершённый приём.");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
    }

    @Transactional
    public void updateAppointmentStatus(Long appointmentId, AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Запись не найдена"));
        appointment.setStatus(status);
        appointmentRepository.save(appointment);
    }

    @Transactional
    public void deleteAppointment(Long appointmentId) {
        appointmentRepository.deleteById(appointmentId);
    }
}
