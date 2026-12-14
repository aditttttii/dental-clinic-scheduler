package com.dental.scheduler.controller;

import com.dental.scheduler.exception.BookingException;
import com.dental.scheduler.model.Appointment;
import com.dental.scheduler.service.AppointmentService;
import com.dental.scheduler.service.ClinicService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class CustomerController {

    private final ClinicService clinicService;
    private final AppointmentService appointmentService;

    // Constructor Injection
    public CustomerController(ClinicService clinicService, AppointmentService appointmentService) {
        this.clinicService = clinicService;
        this.appointmentService = appointmentService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("dentists", clinicService.getAllDentists());
        model.addAttribute("services", clinicService.getAllServices());
        return "customer";
    }

    @PostMapping("/appointments/book")
    public String bookAppointment(@RequestParam String patientName,
                                  @RequestParam String phone,
                                  @RequestParam(required = false) String medicalNotes,
                                  @RequestParam Long dentistId,
                                  @RequestParam(required = false) List<Long> serviceIds,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime appointmentTime,
                                  RedirectAttributes redirectAttributes) {
        try {
            Appointment created = appointmentService.bookAppointment(
                    patientName, phone, medicalNotes, dentistId, serviceIds, appointmentTime
            );
            redirectAttributes.addFlashAttribute("successMessage",
                    "Вы успешно записаны на приём! Итоговая стоимость: " + created.getTotalPrice() + " сом.");
        } catch (BookingException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/";
    }

    @GetMapping("/my-appointments")
    public String myAppointments(@RequestParam String phone, Model model) {
        model.addAttribute("dentists", clinicService.getAllDentists());
        model.addAttribute("services", clinicService.getAllServices());
        model.addAttribute("searchedPhone", phone);
        model.addAttribute("myAppointments", appointmentService.getAppointmentsByPhone(phone));
        return "customer";
    }

    @PostMapping("/appointments/{id}/cancel")
    public String cancelAppointment(@PathVariable Long id,
                                    @RequestParam String phone,
                                    RedirectAttributes redirectAttributes) {
        try {
            appointmentService.cancelAppointmentByCustomer(id);
            redirectAttributes.addFlashAttribute("successMessage", "Запись №" + id + " отменена.");
        } catch (BookingException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/my-appointments?phone=" + phone;
    }
}
