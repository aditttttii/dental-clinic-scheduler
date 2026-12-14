package com.dental.scheduler.controller;

import com.dental.scheduler.model.AppointmentStatus;
import com.dental.scheduler.service.AppointmentService;
import com.dental.scheduler.service.ClinicService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ClinicService clinicService;
    private final AppointmentService appointmentService;

    // Constructor Injection
    public AdminController(ClinicService clinicService, AppointmentService appointmentService) {
        this.clinicService = clinicService;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public String adminDashboard(Model model) {
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        model.addAttribute("dentists", clinicService.getAllDentists());
        model.addAttribute("services", clinicService.getAllServices());
        model.addAttribute("statuses", AppointmentStatus.values());
        return "admin";
    }

    @PostMapping("/dentists")
    public String addDentist(@RequestParam String fullName,
                             @RequestParam String specialization,
                             @RequestParam String roomNumber,
                             RedirectAttributes redirectAttributes) {
        clinicService.addDentist(fullName, specialization, roomNumber);
        redirectAttributes.addFlashAttribute("successMessage", "Врач успешно добавлен!");
        return "redirect:/admin";
    }

    @PostMapping("/services")
    public String addService(@RequestParam String name,
                             @RequestParam BigDecimal price,
                             @RequestParam int durationMinutes,
                             RedirectAttributes redirectAttributes) {
        clinicService.addService(name, price, durationMinutes);
        redirectAttributes.addFlashAttribute("successMessage", "Новая стоматологическая услуга добавлена!");
        return "redirect:/admin";
    }

    @PostMapping("/appointments/{id}/status")
    public String changeStatus(@PathVariable Long id,
                               @RequestParam AppointmentStatus status,
                               RedirectAttributes redirectAttributes) {
        appointmentService.updateAppointmentStatus(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Статус записи №" + id + " обновлён.");
        return "redirect:/admin";
    }

    @PostMapping("/appointments/{id}/delete")
    public String deleteAppointment(@PathVariable Long id,
                                    RedirectAttributes redirectAttributes) {
        appointmentService.deleteAppointment(id);
        redirectAttributes.addFlashAttribute("successMessage", "Запись №" + id + " удалена.");
        return "redirect:/admin";
    }
}
