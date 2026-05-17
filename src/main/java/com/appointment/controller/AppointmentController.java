package com.appointment.controller;

import com.appointment.dto.AppointmentResponse;
import com.appointment.dto.BookingRequest;
import com.appointment.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    private final com.appointment.repository.UserRepository userRepository;

    public AppointmentController(AppointmentService appointmentService, com.appointment.repository.UserRepository userRepository) {
        this.appointmentService = appointmentService;
        this.userRepository = userRepository;
    }

    // POST /appointments — Book an appointment (concurrency-safe)
    @PostMapping
    public ResponseEntity<AppointmentResponse> bookAppointment(
            @Valid @RequestBody BookingRequest request, java.security.Principal principal) {
        var user = userRepository.findByEmail(principal.getName()).orElseThrow();
        request.setUserId(user.getId());
        AppointmentResponse response = appointmentService.bookAppointment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /appointments/user?page=0&size=10
    @GetMapping("/user")
    public ResponseEntity<org.springframework.data.domain.Page<AppointmentResponse>> getUserAppointments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            java.security.Principal principal) {
        var user = userRepository.findByEmail(principal.getName()).orElseThrow();
        return ResponseEntity.ok(appointmentService.getUserAppointments(user.getId(), page, size));
    }

    // DELETE /appointments/{id} — Cancel an appointment
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> cancelAppointment(@PathVariable Long id) {
        appointmentService.cancelAppointment(id);
        return ResponseEntity.ok(Map.of(
                "message", "Appointment " + id + " cancelled successfully"
        ));
    }
}
