package com.dental.scheduler.service;

import com.dental.scheduler.exception.ResourceNotFoundException;
import com.dental.scheduler.model.DentalService;
import com.dental.scheduler.model.Dentist;
import com.dental.scheduler.repository.DentalServiceRepository;
import com.dental.scheduler.repository.DentistRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ClinicService {

    private final DentistRepository dentistRepository;
    private final DentalServiceRepository dentalServiceRepository;

    // Constructor Injection (Spring IoC)
    public ClinicService(DentistRepository dentistRepository, DentalServiceRepository dentalServiceRepository) {
        this.dentistRepository = dentistRepository;
        this.dentalServiceRepository = dentalServiceRepository;
    }

    public List<Dentist> getAllDentists() {
        return dentistRepository.findAll();
    }

    public Dentist getDentistById(Long id) {
        return dentistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Врач с ID " + id + " не найден"));
    }

    public Dentist addDentist(String fullName, String specialization, String roomNumber) {
        Dentist dentist = new Dentist(fullName, specialization, roomNumber);
        return dentistRepository.save(dentist);
    }

    public List<DentalService> getAllServices() {
        return dentalServiceRepository.findAll();
    }

    public List<DentalService> getServicesByIds(List<Long> ids) {
        return dentalServiceRepository.findAllById(ids);
    }

    public DentalService addService(String name, BigDecimal price, int durationMinutes) {
        DentalService service = new DentalService(name, price, durationMinutes);
        return dentalServiceRepository.save(service);
    }
}
